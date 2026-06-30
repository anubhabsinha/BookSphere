<#import "/common/layout.ftlh" as layout/>
<#import "/spring.ftl" as spring/>
<@layout.page title="${(category.id??)?then('Edit Category','New Category')}" activePage="categories">

<div class="d-flex align-items-center mb-4">
    <a href="${ctx}/categories" class="btn btn-sm btn-outline-secondary me-3"><i class="bi bi-arrow-left"></i></a>
    <h2 class="mb-0"><i class="bi bi-tags text-primary me-2"></i>${(category.id??)?then('Edit','Add')} Category</h2>
</div>

<div class="card border-0 shadow-sm" style="max-width:500px;">
    <div class="card-body p-4">
        <form method="POST" action="${ctx}/categories/save" novalidate>
            <#if category.id??><input type="hidden" name="id" value="${category.id}"></#if>

            <div class="mb-3">
                <label class="form-label fw-semibold">Name *</label>
                <@spring.bind "category.name"/>
                <input type="text" name="name" value="${spring.status.value!''}"
                       class="form-control ${spring.status.errorMessages?has_content?then('is-invalid','')}">
                <#list spring.status.errorMessages as err><div class="invalid-feedback">${err}</div></#list>
            </div>

            <div class="mb-3">
                <label class="form-label fw-semibold">Description</label>
                <@spring.bind "category.description"/>
                <input type="text" name="description" value="${spring.status.value!''}" class="form-control">
            </div>

            <div class="d-flex gap-2">
                <button type="submit" class="btn btn-primary px-4"><i class="bi bi-floppy me-1"></i>Save</button>
                <a href="${ctx}/categories" class="btn btn-outline-secondary">Cancel</a>
            </div>
        </form>
    </div>
</div>
</@layout.page>
