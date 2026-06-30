<#import "/common/layout.ftlh" as layout/>
<#import "/spring.ftl" as spring/>
<@layout.page title="${(book.id??)?then('Edit Book','New Book')}" activePage="books">

<div class="d-flex align-items-center mb-4">
    <a href="${ctx}/books" class="btn btn-sm btn-outline-secondary me-3"><i class="bi bi-arrow-left"></i></a>
    <h2 class="mb-0"><i class="bi bi-journals text-primary me-2"></i>${(book.id??)?then('Edit','Add')} Book</h2>
</div>

<div class="card border-0 shadow-sm" style="max-width:700px;">
    <div class="card-body p-4">
        <form method="POST" action="${ctx}/books/save" novalidate>
            <#if book.id??><input type="hidden" name="id" value="${book.id}"></#if>

            <div class="row g-3">
                <div class="col-12">
                    <label class="form-label fw-semibold">Title *</label>
                    <@spring.bind "book.title"/>
                    <input type="text" name="title" value="${spring.status.value!''}"
                           class="form-control ${spring.status.errorMessages?has_content?then('is-invalid','')}">
                    <#list spring.status.errorMessages as err><div class="invalid-feedback">${err}</div></#list>
                </div>

                <div class="col-md-6">
                    <label class="form-label fw-semibold">ISBN</label>
                    <@spring.bind "book.isbn"/>
                    <input type="text" name="isbn" value="${spring.status.value!''}" class="form-control">
                </div>

                <div class="col-md-6">
                    <label class="form-label fw-semibold">Publish Year</label>
                    <@spring.bind "book.publishYear"/>
                    <input type="number" name="publishYear" value="${spring.status.value!''}"
                           class="form-control ${spring.status.errorMessages?has_content?then('is-invalid','')}">
                    <#list spring.status.errorMessages as err><div class="invalid-feedback">${err}</div></#list>
                </div>

                <div class="col-md-6">
                    <label class="form-label fw-semibold">Author</label>
                    <select name="authorId" class="form-select">
                        <option value="">— No author —</option>
                        <#list authors as a>
                        <option value="${a.id}" ${(book.author?? && book.author.id == a.id)?then('selected','')}>
                            ${a.name?html}
                        </option>
                        </#list>
                    </select>
                </div>

                <div class="col-md-3">
                    <label class="form-label fw-semibold">Total Copies</label>
                    <@spring.bind "book.totalCopies"/>
                    <input type="number" name="totalCopies" min="1" value="${spring.status.value!'1'}" class="form-control">
                </div>

                <div class="col-md-3">
                    <label class="form-label fw-semibold">Available</label>
                    <@spring.bind "book.availableCopies"/>
                    <input type="number" name="availableCopies" min="0" value="${spring.status.value!'1'}" class="form-control">
                </div>

                <div class="col-12">
                    <label class="form-label fw-semibold">Categories</label>
                    <div class="d-flex flex-wrap gap-2">
                        <#list categories as c>
                        <div class="form-check">
                            <input class="form-check-input" type="checkbox" name="categoryIds"
                                   value="${c.id}" id="cat_${c.id}"
                                   <#if book.categories?? && book.categories?seq_contains(c)>checked</#if>>
                            <label class="form-check-label" for="cat_${c.id}">${c.name?html}</label>
                        </div>
                        </#list>
                    </div>
                </div>
            </div>

            <div class="mt-4 d-flex gap-2">
                <button type="submit" class="btn btn-primary px-4"><i class="bi bi-floppy me-1"></i>Save Book</button>
                <a href="${ctx}/books" class="btn btn-outline-secondary">Cancel</a>
            </div>
        </form>
    </div>
</div>
</@layout.page>
