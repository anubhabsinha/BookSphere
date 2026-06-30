<#-- Standalone error page — no sidebar/navbar since the auth interceptor may not have run -->
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Error — BookSphere</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
</head>
<body class="bg-light d-flex align-items-center justify-content-center" style="min-height:100vh;">
<div class="text-center" style="max-width:500px;">
    <div class="display-1 text-danger"><i class="bi bi-exclamation-octagon"></i></div>
    <h1 class="fw-bold mt-3">${statusCode!''}</h1>
    <p class="lead text-muted">${errorMessage!'An unexpected error occurred.'}</p>
    <p class="small text-muted">Path: <code>${path!''}</code></p>
    <a href="${springMacroRequestContext.contextPath}/dashboard" class="btn btn-primary mt-3">
        <i class="bi bi-house me-1"></i>Back to Dashboard
    </a>
</div>
</body>
</html>
