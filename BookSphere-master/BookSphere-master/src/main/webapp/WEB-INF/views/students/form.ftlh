<#import "/common/layout.ftlh" as layout/>
<#import "/spring.ftl" as spring/>
<@layout.page title="${(student.id??)?then('Edit Student','New Student')}" activePage="${activePage!'students'}">

    <div class="d-flex align-items-center mb-4">
        <a href="${ctx}/students" class="btn btn-sm btn-outline-secondary me-3">
            <i class="bi bi-arrow-left"></i>
        </a>
        <h2 class="mb-0">
            <i class="bi bi-person-${(student.id??)?then('gear','plus')} text-primary me-2"></i>
            ${(student.id??)?then('Edit','Add')} Student
        </h2>
    </div>

    <div class="card border-0 shadow-sm" style="max-width:700px;">
        <div class="card-body p-4">
            <form method="POST" action="${ctx}/students/save" novalidate>
                <#-- Hidden id for updates -->
                <#if student.id??>
                    <input type="hidden" name="id" value="${student.id}">
                </#if>

                <div class="row g-3">

                    <div class="col-md-6">
                        <label class="form-label fw-semibold">First Name *</label>
                        <@spring.bind "student.firstName"/>
                        <input type="text" name="firstName"
                               value="${spring.status.value!''}"
                               class="form-control ${spring.status.errorMessages?has_content?then('is-invalid','')}">
                        <#list spring.status.errorMessages as err>
                            <div class="invalid-feedback">${err}</div>
                        </#list>
                    </div>

                    <div class="col-md-6">
                        <label class="form-label fw-semibold">Last Name *</label>
                        <@spring.bind "student.lastName"/>
                        <input type="text" name="lastName"
                               value="${spring.status.value!''}"
                               class="form-control ${spring.status.errorMessages?has_content?then('is-invalid','')}">
                        <#list spring.status.errorMessages as err>
                            <div class="invalid-feedback">${err}</div>
                        </#list>
                    </div>

                    <div class="col-md-8">
                        <label class="form-label fw-semibold">Email *</label>
                        <@spring.bind "student.email"/>
                        <input type="email" name="email"
                               value="${spring.status.value!''}"
                               class="form-control ${spring.status.errorMessages?has_content?then('is-invalid','')}">
                        <#list spring.status.errorMessages as err>
                            <div class="invalid-feedback">${err}</div>
                        </#list>
                    </div>

                    <div class="col-md-4">
                        <label class="form-label fw-semibold">Phone <span class="text-muted fw-normal">(optional)</span></label>
                        <@spring.bind "student.phone"/>
                        <input type="tel" name="phone"
                               value="${spring.status.value!''}"
                               class="form-control ${spring.status.errorMessages?has_content?then('is-invalid','')}"
                               placeholder="e.g. 9810001001">
                        <#list spring.status.errorMessages as err>
                            <div class="invalid-feedback">${err}</div>
                        </#list>
                    </div>

                    <div class="col-md-6">
                        <label class="form-label fw-semibold">Department *</label>
                        <@spring.bind "student.department"/>
                        <select name="department"
                                class="form-select ${spring.status.errorMessages?has_content?then('is-invalid','')}">
                            <option value="">— Select Department —</option>
                            <#list departments as dept>
                                <option value="${dept}" ${( (spring.status.value!"") == dept)?then('selected','')}>
                                    ${dept}
                                </option>
                            </#list>
                        </select>
                        <#list spring.status.errorMessages as err>
                            <div class="invalid-feedback">${err}</div>
                        </#list>
                    </div>

                    <div class="col-md-3">
                        <label class="form-label fw-semibold">Enrollment Date *</label>
                        <@spring.bind "student.enrollmentDate"/>
                        <input type="date" name="enrollmentDate"
                               value="${spring.status.value!''}"
                               class="form-control ${spring.status.errorMessages?has_content?then('is-invalid','')}">
                        <#list spring.status.errorMessages as err>
                            <div class="invalid-feedback">${err}</div>
                        </#list>
                    </div>

                    <div class="col-md-3">
                        <label class="form-label fw-semibold">GPA *</label>
                        <@spring.bind "student.gpa"/>
                        <input type="number" name="gpa" step="0.01" min="0" max="4"
                               value="${spring.status.value!''}"
                               class="form-control ${spring.status.errorMessages?has_content?then('is-invalid','')}">
                        <#list spring.status.errorMessages as err>
                            <div class="invalid-feedback">${err}</div>
                        </#list>
                    </div>

                </div>

                <div class="mt-4 d-flex gap-2">
                    <button type="submit" class="btn btn-primary px-4">
                        <i class="bi bi-floppy me-1"></i>Save Student
                    </button>
                    <a href="${ctx}/students" class="btn btn-outline-secondary">Cancel</a>
                </div>

            </form>
        </div>
    </div>

</@layout.page>
