<#import "/common/layout.ftlh" as layout/>
<@layout.page title="New Borrow" activePage="borrows">

<div class="d-flex align-items-center mb-4">
    <a href="${ctx}/borrows" class="btn btn-sm btn-outline-secondary me-3"><i class="bi bi-arrow-left"></i></a>
    <h2 class="mb-0"><i class="bi bi-arrow-left-right text-primary me-2"></i>Issue Book to Student</h2>
</div>

<div class="card border-0 shadow-sm" style="max-width:560px;">
    <div class="card-body p-4">
        <form method="POST" action="${ctx}/borrows/borrow">

            <div class="mb-3">
                <label class="form-label fw-semibold">Student *</label>
                <select name="studentId" class="form-select" required>
                    <option value="">— Select Student —</option>
                    <#list students as s>
                    <option value="${s.id}">${s.fullName?html} (${s.department?html})</option>
                    </#list>
                </select>
            </div>

            <div class="mb-4">
                <label class="form-label fw-semibold">Book *</label>
                <select name="bookId" class="form-select" required>
                    <option value="">— Select Book —</option>
                    <#list books as b>
                    <option value="${b.id}" ${(bookId?? && bookId == b.id)?then('selected','')}
                            <#if !b.available>disabled</#if>>
                        ${b.title?html}
                        <#if b.author??>(${b.author.name?html})</#if>
                        — ${b.availableCopies}/${b.totalCopies} available
                        <#if !b.available>[OUT OF STOCK]</#if>
                    </option>
                    </#list>
                </select>
            </div>

            <div class="d-flex gap-2">
                <button type="submit" class="btn btn-warning px-4 fw-semibold">
                    <i class="bi bi-arrow-left-right me-1"></i>Issue Book
                </button>
                <a href="${ctx}/borrows" class="btn btn-outline-secondary">Cancel</a>
            </div>
        </form>
    </div>
</div>
</@layout.page>
