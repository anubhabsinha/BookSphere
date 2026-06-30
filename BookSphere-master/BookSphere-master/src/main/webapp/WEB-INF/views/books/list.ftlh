<#import "/common/layout.ftlh" as layout/>
<@layout.page title="Books" activePage="books">

<div class="d-flex justify-content-between align-items-center mb-3">
    <h2 class="mb-0"><i class="bi bi-journals text-primary me-2"></i>Books
        <span class="badge bg-secondary fs-6 ms-2">${totalCount}</span>
    </h2>
    <a href="${ctx}/books/new" class="btn btn-primary"><i class="bi bi-plus-lg me-1"></i>Add Book</a>
</div>

<form method="GET" action="${ctx}/books" class="mb-3">
    <div class="input-group" style="max-width:440px;">
        <input type="text" name="keyword" value="${keyword!''}" class="form-control" placeholder="Search by title or ISBN…">
        <button class="btn btn-outline-secondary" type="submit"><i class="bi bi-search"></i></button>
        <#if keyword?has_content>
        <a href="${ctx}/books" class="btn btn-outline-danger"><i class="bi bi-x"></i></a>
        </#if>
    </div>
</form>

<div class="card border-0 shadow-sm">
    <div class="card-body p-0">
        <table class="table table-hover align-middle mb-0">
            <thead class="table-dark">
                <tr><th>#</th><th>Title</th><th>Author</th><th>ISBN</th><th>Year</th><th>Available</th><th>Actions</th></tr>
            </thead>
            <tbody>
            <#if books?has_content>
                <#list books as b>
                <tr>
                    <td class="text-muted small">${b.id}</td>
                    <td><strong>${b.title?html}</strong></td>
                    <td class="small">${(b.author.name)!'—'}</td>
                    <td class="small text-muted">${b.isbn!'—'}</td>
                    <td class="small">${b.publishYear!'—'}</td>
                    <td>
                        <#if b.available>
                            <span class="badge bg-success">${b.availableCopies}/${b.totalCopies}</span>
                        <#else>
                            <span class="badge bg-danger">Out of stock</span>
                        </#if>
                    </td>
                    <td>
                        <a href="${ctx}/borrows/new?bookId=${b.id}" class="btn btn-sm btn-outline-warning me-1" title="Borrow">
                            <i class="bi bi-arrow-left-right"></i>
                        </a>
                        <a href="${ctx}/books/edit/${b.id}" class="btn btn-sm btn-outline-primary me-1">
                            <i class="bi bi-pencil"></i>
                        </a>
                        <form method="POST" action="${ctx}/books/delete/${b.id}" class="d-inline">
                            <button type="button" class="btn btn-sm btn-outline-danger"
                                    onclick="confirmDelete(this.form, '${b.title?js_string}')">
                                <i class="bi bi-trash"></i>
                            </button>
                        </form>
                    </td>
                </tr>
                </#list>
            <#else>
                <tr><td colspan="7" class="text-center text-muted py-4">No books found.</td></tr>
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
            <a class="page-link" href="${ctx}/books?keyword=${keyword!''}&page=${p}&pageSize=${pageSize}">${p}</a>
        </li>
        </#list>
    </ul>
</nav>
</#if>

</@layout.page>
