<#import "/common/layout.ftlh" as layout/>
<@layout.page title="Dashboard" activePage="dashboard">

<div class="d-flex justify-content-between align-items-center mb-4">
    <div>
        <h2 class="mb-1"><i class="bi bi-speedometer2 text-primary me-2"></i>Dashboard</h2>
        <p class="text-muted mb-0">Welcome back, <strong>${(loggedInUser.fullName)!'User'}</strong></p>
    </div>
</div>

<#-- ── Stat Cards ──────────────────────────────────────────────────────── -->
<div class="row g-4 mb-4">

    <div class="col-md-3">
        <div class="card stat-card h-100">
            <div class="card-body d-flex align-items-center gap-3">
                <div class="stat-icon bg-primary bg-opacity-10">
                    <i class="bi bi-people-fill text-primary"></i>
                </div>
                <div>
                    <div class="fs-2 fw-bold">${totalStudents}</div>
                    <div class="text-muted small">Total Students</div>
                </div>
            </div>
            <div class="card-footer bg-transparent border-0 pt-0">
                <a href="${ctx}/students" class="btn btn-sm btn-outline-primary w-100">
                    Manage <i class="bi bi-arrow-right ms-1"></i>
                </a>
            </div>
        </div>
    </div>

    <div class="col-md-3">
        <div class="card stat-card h-100">
            <div class="card-body d-flex align-items-center gap-3">
                <div class="stat-icon bg-success bg-opacity-10">
                    <i class="bi bi-journals text-success"></i>
                </div>
                <div>
                    <div class="fs-2 fw-bold">${totalBooks}</div>
                    <div class="text-muted small">Books in Catalog</div>
                </div>
            </div>
            <div class="card-footer bg-transparent border-0 pt-0">
                <a href="${ctx}/books" class="btn btn-sm btn-outline-success w-100">
                    Manage <i class="bi bi-arrow-right ms-1"></i>
                </a>
            </div>
        </div>
    </div>

    <div class="col-md-3">
        <div class="card stat-card h-100">
            <div class="card-body d-flex align-items-center gap-3">
                <div class="stat-icon bg-warning bg-opacity-10">
                    <i class="bi bi-arrow-left-right text-warning"></i>
                </div>
                <div>
                    <div class="fs-2 fw-bold">${activeBorrows}</div>
                    <div class="text-muted small">Active Borrows</div>
                </div>
            </div>
            <div class="card-footer bg-transparent border-0 pt-0">
                <a href="${ctx}/borrows" class="btn btn-sm btn-outline-warning w-100">
                    View <i class="bi bi-arrow-right ms-1"></i>
                </a>
            </div>
        </div>
    </div>

    <div class="col-md-3">
        <div class="card stat-card h-100">
            <div class="card-body d-flex align-items-center gap-3">
                <div class="stat-icon bg-info bg-opacity-10">
                    <i class="bi bi-pen-fill text-info"></i>
                </div>
                <div>
                    <div class="fs-2 fw-bold">${totalAuthors}</div>
                    <div class="text-muted small">Authors</div>
                </div>
            </div>
            <div class="card-footer bg-transparent border-0 pt-0">
                <a href="${ctx}/authors" class="btn btn-sm btn-outline-info w-100">
                    Manage <i class="bi bi-arrow-right ms-1"></i>
                </a>
            </div>
        </div>
    </div>

</div>

<#-- ── Recent Borrows ──────────────────────────────────────────────────── -->
<div class="card border-0 shadow-sm">
    <div class="card-header bg-white border-bottom d-flex justify-content-between align-items-center">
        <h6 class="mb-0"><i class="bi bi-clock-history me-2 text-secondary"></i>Recent Borrow Activity</h6>
        <a href="${ctx}/borrows/new" class="btn btn-sm btn-primary">
            <i class="bi bi-plus me-1"></i>New Borrow
        </a>
    </div>
    <div class="card-body p-0">
        <#if recentBorrows?has_content>
        <table class="table table-hover mb-0">
            <thead class="table-light">
                <tr>
                    <th>Student</th><th>Book</th><th>Borrowed</th><th>Status</th><th></th>
                </tr>
            </thead>
            <tbody>
            <#list recentBorrows as br>
            <tr>
                <td>${br.student.fullName?html}</td>
                <td>${br.book.title?html}</td>
                <td>${br.borrowDate}</td>
                <td>
                    <#if br.status == "BORROWED">
                        <span class="badge bg-warning text-dark">Borrowed</span>
                    <#elseif br.status == "RETURNED">
                        <span class="badge bg-success">Returned</span>
                    <#else>
                        <span class="badge bg-danger">Overdue</span>
                    </#if>
                </td>
                <td>
                    <#if br.status == "BORROWED">
                    <form method="POST" action="${ctx}/borrows/return/${br.id}" class="d-inline">
                        <button class="btn btn-sm btn-outline-success">Return</button>
                    </form>
                    </#if>
                </td>
            </tr>
            </#list>
            </tbody>
        </table>
        <#else>
        <p class="text-muted text-center py-4">No borrow records yet.</p>
        </#if>
    </div>
</div>

</@layout.page>
