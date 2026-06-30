<#import "/common/layout.ftlh" as layout/>
<@layout.page title="Students" activePage="students">

    <div class="d-flex justify-content-between align-items-center mb-4">
        <div>
            <h4 class="fw-bold mb-0">
                <i class="bi bi-people text-primary me-2"></i>Students
            </h4>
            <p class="text-muted small mb-0">
                ${totalCount} student${(totalCount == 1)?then('','s')} registered
            </p>
        </div>
        <a href="${ctx}/students/new" class="btn btn-primary d-flex align-items-center gap-2">
            <i class="bi bi-person-plus-fill"></i>
            <span>Add Student</span>
        </a>
    </div>

    <!-- Search Section -->
    <div class="card border-0 shadow-sm mb-4 p-3">
        <form method="GET" action="${ctx}/students">
            <div class="d-flex gap-2 align-items-center flex-wrap">
                <div class="input-group" style="max-width: 380px;">
                    <span class="input-group-text bg-white border-end-0">
                        <i class="bi bi-search text-muted"></i>
                    </span>
                    <input type="text" name="keyword" value="${keyword!''}"
                           class="form-control border-start-0 ps-0"
                           placeholder="Search by name or department…"
                           autofocus>
                </div>
                <input type="hidden" name="page" value="1">
                <input type="hidden" name="pageSize" value="${pageSize}">
                <button class="btn btn-primary" type="submit">Search</button>
                <#if keyword?has_content>
                    <a href="${ctx}/students" class="btn btn-outline-secondary d-flex align-items-center gap-1">
                        <i class="bi bi-x"></i> Clear
                    </a>
                </#if>
            </div>
        </form>
    </div>

    <!-- Table Section -->
    <div class="card border-0 shadow-sm">
        <div class="card-body p-0">
            <div class="table-responsive">
                <table class="table table-hover align-middle mb-0" style="min-width:750px;">
                    <thead class="table-light">
                    <tr>
                        <th class="ps-4 py-3 text-secondary fw-semibold small" style="width:3rem;">#</th>
                        <th class="py-3 text-secondary fw-semibold small">Student</th>
                        <th class="py-3 text-secondary fw-semibold small">Contact</th>
                        <th class="py-3 text-secondary fw-semibold small">Department</th>
                        <th class="py-3 text-secondary fw-semibold small">Enrolled</th>
                        <th class="py-3 text-secondary fw-semibold small text-center">GPA</th>
                        <th class="py-3 pe-4 text-secondary fw-semibold small text-end">Actions</th>
                    </tr>
                    </thead>
                    <tbody>
                    <#if students?has_content>
                        <#list students as s>
                        <#-- SOLUTION 2: Restore dynamic colors using BS5 utility maps -->
                        <#-- Mapping original themes to BS5 subtle utilities (bg and text emphasis) -->
                            <#assign bgThemes = ["bg-primary-subtle", "bg-info-subtle", "bg-success-subtle", "bg-warning-subtle", "bg-danger-subtle"]>
                            <#assign textThemes = ["text-primary-emphasis", "text-info-emphasis", "text-success-emphasis", "text-warning-emphasis", "text-danger-emphasis", "text-indigo-emphasis", "text-purple-emphasis", "text-pink-emphasis"]>
                            <#assign colorIndex = s.id % 5>
                            <#assign avatarBg = bgThemes[colorIndex]>
                            <#assign avatarText = textThemes[colorIndex]>

                            <tr>
                                <td class="ps-4 text-muted small">${s.id}</td>
                                <td>
                                    <div class="d-flex align-items-center gap-2">
                                        <#-- Multicolored Avatar using Pure BS5 subtle themes -->
                                        <div class="rounded-circle ${avatarBg} ${avatarText} d-flex align-items-center justify-content-center fw-bold small"
                                             style="width: 38px; height: 38px;">
                                            ${s.firstName?substring(0,1)}${s.lastName?substring(0,1)}
                                        </div>
                                        <div>
                                            <div class="fw-semibold small">${s.fullName?html}</div>
                                            <div class="text-muted small">${s.email?html}</div>
                                        </div>
                                    </div>
                                </td>
                                <td class="text-muted small">${s.phone!'-'}</td>
                                <td>
                                    <span class="badge bg-light text-dark border fw-medium px-2 py-1">
                                        ${s.department?html}
                                    </span>
                                </td>
                                <td class="small text-muted">${s.enrollmentDate!'—'}</td>
                                <td class="text-center">
                                    <#if s.gpa??>
                                        <#if (s.gpa >= 3.5)>
                                            <span class="badge rounded-pill bg-success-subtle text-success border border-success-subtle">
                                                ${s.gpa?string["0.00"]}
                                            </span>
                                        <#elseif (s.gpa >= 2.5)>
                                            <span class="badge rounded-pill bg-warning-subtle text-warning border border-warning-subtle">
                                                ${s.gpa?string["0.00"]}
                                            </span>
                                        <#else>
                                            <span class="badge rounded-pill bg-danger-subtle text-danger border border-danger-subtle">
                                                ${s.gpa?string["0.00"]}
                                            </span>
                                        </#if>
                                    <#else>
                                        <span class="text-muted small">—</span>
                                    </#if>
                                </td>
                                <td class="pe-4 text-end">
                                    <div class="d-flex gap-2 justify-content-end">
                                        <a href="${ctx}/students/edit/${s.id}"
                                           class="btn btn-sm btn-light text-primary border border-primary-subtle rounded-2" title="Edit">
                                            <i class="bi bi-pencil"></i>
                                        </a>
                                        <form method="POST" action="${ctx}/students/delete/${s.id}" class="d-inline">
                                            <button type="button"
                                                    class="btn btn-sm btn-light text-danger border border-danger-subtle rounded-2"
                                                    title="Delete"
                                                    onclick="confirmDelete(this.form, '${s.fullName?js_string}')">
                                                <i class="bi bi-trash"></i>
                                            </button>
                                        </form>
                                    </div>
                                </td>
                            </tr>
                        </#list>
                    <#else>
                        <tr>
                            <td colspan="7" class="text-center py-5">
                                <i class="bi bi-people display-6 text-body-tertiary d-block mb-2"></i>
                                <span class="text-muted">
                                    No records found.
                                </span>
                            </td>
                        </tr>
                    </#if>
                    </tbody>
                </table>
            </div>
        </div>

        <!-- Pagination -->
        <#if (totalPages > 1)>
            <div class="card-footer bg-white border-top d-flex justify-content-between align-items-center px-4 py-3">
        <span class="text-secondary small">
            Showing page <strong>${currentPage}</strong> of ${totalPages}
        </span>
                <nav aria-label="Student table navigation">
                    <ul class="pagination pagination-sm mb-0 gap-1">

                        <!-- Left Button (Previous) -->
                        <li class="page-item ${(currentPage <= 1)?then('disabled','')}">
                            <a class="page-link rounded border-0 text-dark ${(currentPage <= 1)?then('bg-secondary-subtle opacity-50','bg-light')}"
                               href="${ctx}/students?keyword=${keyword!''}&page=${currentPage - 1}&pageSize=${pageSize}">
                                <i class="bi bi-chevron-left"></i>
                            </a>
                        </li>

                        <!-- Page Numbers -->
                        <#list 1..totalPages as p>
                            <li class="page-item ${(p == currentPage)?then('active','')}">
                                <a class="page-link rounded border-0 mx-1 ${(p == currentPage)?then('shadow-sm bg-primary text-white','bg-light text-dark')}"
                                   href="${ctx}/students?keyword=${keyword!''}&page=${p}&pageSize=${pageSize}">${p}</a>
                            </li>
                        </#list>

                        <!-- Right Button (Next) -->
                        <li class="page-item ${(currentPage >= totalPages)?then('disabled','')}">
                            <a class="page-link rounded border-0 text-dark ${(currentPage >= totalPages)?then('bg-secondary-subtle opacity-50','bg-light')}"
                               href="${ctx}/students?keyword=${keyword!''}&page=${currentPage + 1}&pageSize=${pageSize}">
                                <i class="bi bi-chevron-right"></i>
                            </a>
                        </li>

                    </ul>
                </nav>
            </div>
        </#if>
    </div>
</@layout.page>