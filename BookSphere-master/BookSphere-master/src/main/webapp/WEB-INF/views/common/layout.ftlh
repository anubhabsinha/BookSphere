<#--
    layout.ftlh — BookSphere Master Layout Macro
    ─────────────────────────────────────────────────────────────────────────
    This file defines a FreeMarker macro called "page".  Every internal view
    imports this file and wraps its content with the macro:

        <#import "/common/layout.ftlh" as layout/>
        <@layout.page title="Students" activePage="students">
            ... page-specific HTML here ...
        </@layout.page>

    FreeMarker executes the <#nested/> directive inside the macro body to
    splice in whatever is between <@layout.page> and </@layout.page>.
    This achieves the same layout composition that Apache Tiles provides,
    but transparently — students can read exactly what happens.
-->
<#macro page title="BookSphere" activePage="">
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${title?html} — BookSphere</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet"
          integrity="sha384-QWTKZyjpPEjISv5WaRU9OFeRpok6YctnYmDr5pNlyT2bRjXh0JMhjY6hW+ALEwIH" crossorigin="anonymous">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <style>
        body { background-color: #f8f9fa; }
        .bs-sidebar { min-height: calc(100vh - 56px); background: #1a1d20; }
        .bs-sidebar .nav-link { color: rgba(255,255,255,.65); border-left: 3px solid transparent; border-radius: 0 4px 4px 0; font-size: .9rem; }
        .bs-sidebar .nav-link:hover { color: #fff; background: rgba(255,255,255,.08); }
        .bs-sidebar .nav-link.active { color: #fff; background: rgba(13,110,253,.15); border-left-color: #0d6efd; }
        .bs-sidebar .nav-section { color: rgba(255,255,255,.35); font-size: .7rem; font-weight: 700; letter-spacing: .1em; text-transform: uppercase; padding: .9rem 1rem .25rem; }
        .bs-main { padding: 1.75rem 2rem; }
        .stat-card { border: none; border-radius: 12px; box-shadow: 0 1px 4px rgba(0,0,0,.08); }
        .stat-icon { width: 52px; height: 52px; border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 1.4rem; }
        footer.bs-footer { background: #1a1d20; color: rgba(255,255,255,.45); font-size: .82rem; padding: .65rem 1.5rem; }
    </style>
</head>
<body>

<#-- ═══ TOP NAV ══════════════════════════════════════════════════════════ -->
<nav class="navbar navbar-expand-lg navbar-dark" style="background:#1a1d20;">
    <div class="container-fluid">
        <a class="navbar-brand fw-bold" href="${ctx}/dashboard">
            <i class="bi bi-book-half me-2 text-primary"></i>BookSphere
        </a>
        <div class="d-flex align-items-center gap-3">
            <#if loggedInUser??>
            <span class="text-light small">
                <i class="bi bi-person-circle me-1 text-primary"></i>${loggedInUser.fullName?html}
                <span class="badge bg-secondary ms-1">${loggedInUser.role?html}</span>
            </span>
            <a href="${ctx}/logout" class="btn btn-sm btn-outline-danger">
                <i class="bi bi-box-arrow-right me-1"></i>Logout
            </a>
            </#if>
        </div>
    </div>
</nav>

<#-- ═══ BODY ════════════════════════════════════════════════════════════ -->
<div class="container-fluid p-0">
<div class="row g-0">

    <#-- ── SIDEBAR ─────────────────────────────────────────────────── -->
    <nav class="col-md-2 bs-sidebar py-3 d-flex flex-column">

        <span class="bs-nav-section nav-section">Main</span>
        <ul class="nav flex-column">
            <li class="nav-item">
                <a class="nav-link ${(activePage=='dashboard')?then('active','')}" href="${ctx}/dashboard">
                    <i class="bi bi-speedometer2 me-2"></i>Dashboard
                </a>
            </li>
        </ul>

        <span class="bs-nav-section nav-section mt-2">Students</span>
        <ul class="nav flex-column">
            <li class="nav-item">
                <a class="nav-link ${(activePage=='students')?then('active','')}" href="${ctx}/students">
                    <i class="bi bi-people me-2"></i>All Students
                </a>
            </li>
            <li class="nav-item">
                <a class="nav-link ${(activePage=='student-add')?then('active','')}" href="${ctx}/students/new">
                    <i class="bi bi-person-plus me-2"></i>Add Student
                </a>
            </li>
        </ul>

        <span class="bs-nav-section nav-section mt-2">Library</span>
        <ul class="nav flex-column">
            <li class="nav-item">
                <a class="nav-link ${(activePage=='books')?then('active','')}" href="${ctx}/books">
                    <i class="bi bi-journals me-2"></i>Books
                </a>
            </li>
            <li class="nav-item">
                <a class="nav-link ${(activePage=='authors')?then('active','')}" href="${ctx}/authors">
                    <i class="bi bi-pen me-2"></i>Authors
                </a>
            </li>
            <li class="nav-item">
                <a class="nav-link ${(activePage=='categories')?then('active','')}" href="${ctx}/categories">
                    <i class="bi bi-tags me-2"></i>Categories
                </a>
            </li>
            <li class="nav-item">
                <a class="nav-link ${(activePage=='borrows')?then('active','')}" href="${ctx}/borrows">
                    <i class="bi bi-arrow-left-right me-2"></i>Borrow Records
                </a>
            </li>
            <li class="nav-item">
                <a class="nav-link" href="${ctx}/borrows/new">
                    <i class="bi bi-plus-circle me-2"></i>New Borrow
                </a>
            </li>
        </ul>

    </nav>

    <#-- ── MAIN CONTENT ─────────────────────────────────────────────── -->
    <main class="col-md-10 bs-main">

        <#-- Flash messages (set via RedirectAttributes.addFlashAttribute) -->
        <#-- Success Browser Popup -->
        <#if successMessage??>
            <script>
                window.onload = function() {
                    alert("${successMessage?js_string}");
                };
            </script>
        </#if>

        <#-- Error Browser Popup -->
        <#if errorMessage??>
            <script>
                window.onload = function() {
                    alert("Error: ${errorMessage?js_string}");
                };
            </script>
        </#if>

        <#-- Page content injected here by each template -->
        <#nested/>

    </main>

</div>
</div>

<footer class="bs-footer d-flex justify-content-between">
    <span><i class="bi bi-book-half text-primary me-1"></i><strong>BookSphere</strong> — University Portal</span>
    <span>Spring MVC 6 · Hibernate 6 · FreeMarker · Bootstrap 5</span>
</footer>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"
        integrity="sha384-YvpcrYf0tY3lHB60NNkmXc4s9bIOgUxi8T/jzmkGujWVnAoNdntMYB2m2WTuFSMXz" crossorigin="anonymous"></script>

<#-- Confirm delete: called by delete buttons in list pages -->
<script>
function confirmDelete(form, name) {
    if (confirm('Delete "' + name + '"? This cannot be undone.')) form.submit();
}
</script>
</body>
</html>
</#macro>
