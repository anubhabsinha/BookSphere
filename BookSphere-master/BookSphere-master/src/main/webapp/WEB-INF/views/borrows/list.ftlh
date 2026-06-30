<#import "/common/layout.ftlh" as layout/>
<@layout.page title="Borrow Records" activePage="borrows">

<div class="d-flex justify-content-between align-items-center mb-3">
    <h2 class="mb-0"><i class="bi bi-arrow-left-right text-primary me-2"></i>Borrow Records</h2>
    <a href="${ctx}/borrows/new" class="btn btn-primary"><i class="bi bi-plus-lg me-1"></i>New Borrow</a>
</div>

<div class="card border-0 shadow-sm">
    <div class="card-body p-0">
        <table class="table table-hover align-middle mb-0">
            <thead class="table-dark">
                <tr><th>#</th><th>Student</th><th>Book</th><th>Borrowed</th><th>Returned</th><th>Status</th><th>Actions</th></tr>
            </thead>
            <tbody>
            <#if records?has_content>
                <#list records as r>
                <tr>
                    <td class="text-muted small">${r.id}</td>
                    <td>${r.student.fullName?html}</td>
                    <td class="small">${r.book.title?html}</td>
                    <td class="small">${r.borrowDate}</td>
                    <td class="small">${r.returnDate!''}</td>
                    <td>
                        <#if r.status == "BORROWED">
                            <span class="badge bg-warning text-dark">Borrowed</span>
                        <#elseif r.status == "RETURNED">
                            <span class="badge bg-success">Returned</span>
                        <#else>
                            <span class="badge bg-danger">Overdue</span>
                        </#if>
                    </td>
                    <td>
                        <#if r.status == "BORROWED">
                        <form method="POST" action="${ctx}/borrows/return/${r.id}" class="d-inline">
                            <button class="btn btn-sm btn-outline-success">
                                <i class="bi bi-check2 me-1"></i>Return
                            </button>
                        </form>
                        </#if>
                    </td>
                </tr>
                </#list>
            <#else>
                <tr><td colspan="7" class="text-center text-muted py-4">No borrow records yet.</td></tr>
            </#if>
            </tbody>
        </table>
    </div>
</div>

<#if (totalPages > 1)>
<nav class="mt-3">
    <ul class="pagination pagination-sm">
        <#list 1..totalPages as p>
        <li class="page-item ${(p == currentPage)?then('active','')}">
            <a class="page-link" href="${ctx}/borrows?page=${p}">${p}</a>
        </li>
        </#list>
    </ul>
</nav>
</#if>
</@layout.page>
