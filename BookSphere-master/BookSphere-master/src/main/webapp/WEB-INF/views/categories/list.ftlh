<#import "/common/layout.ftlh" as layout/>
<@layout.page title="Categories" activePage="categories">

<div class="d-flex justify-content-between align-items-center mb-3">
    <h2 class="mb-0"><i class="bi bi-tags text-primary me-2"></i>Categories</h2>
    <a href="${ctx}/categories/new" class="btn btn-primary"><i class="bi bi-plus-lg me-1"></i>Add Category</a>
</div>

<div class="card border-0 shadow-sm">
    <div class="card-body p-0">
        <table class="table table-hover align-middle mb-0">
            <thead class="table-dark">
                <tr><th>#</th><th>Name</th><th>Description</th><th>Actions</th></tr>
            </thead>
            <tbody>
            <#if categories?has_content>
                <#list categories as c>
                <tr>
                    <td class="text-muted small">${c.id}</td>
                    <td><span class="badge bg-primary">${c.name?html}</span></td>
                    <td class="small text-muted">${c.description!''}</td>
                    <td>
                        <a href="${ctx}/categories/edit/${c.id}" class="btn btn-sm btn-outline-primary me-1">
                            <i class="bi bi-pencil"></i>
                        </a>
                        <form method="POST" action="${ctx}/categories/delete/${c.id}" class="d-inline">
                            <button type="button" class="btn btn-sm btn-outline-danger"
                                    onclick="confirmDelete(this.form, '${c.name?js_string}')">
                                <i class="bi bi-trash"></i>
                            </button>
                        </form>
                    </td>
                </tr>
                </#list>
            <#else>
                <tr><td colspan="4" class="text-center text-muted py-4">No categories yet.</td></tr>
            </#if>
            </tbody>
        </table>
    </div>
</div>
</@layout.page>
