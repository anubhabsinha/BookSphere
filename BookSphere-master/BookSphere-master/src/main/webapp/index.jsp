<%@ page contentType="text/html;charset=UTF-8" %>
<%
    String ctx         = request.getContextPath();
    String loginError  = request.getParameter("loginError");
    String registered  = request.getParameter("registered");
    String regError    = request.getParameter("regError");

    String regErrorMsg = null;
    if ("PASSWORD_MISMATCH".equals(regError)) regErrorMsg = "Passwords do not match.";
    else if ("USERNAME_TAKEN".equals(regError)) regErrorMsg = "That username is already taken.";
    else if ("SAVE_FAILED".equals(regError))   regErrorMsg = "Registration failed. Please try again.";

    boolean showRegTab = (regErrorMsg != null);
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>BookSphere — University Library Portal</title>

    <!-- Bootstrap 5.3 CSS -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <!-- Bootstrap Icons -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">

    <style>
        /* The entire background is now your specific blue */
        body {
            background-color: #4E73DF;
            min-height: 100vh;
            display: flex;
            align-items: center;
        }
        /* Keeping the card look clean and white for contrast */
        .auth-card {
            background: white;
            border-radius: 1rem;
            box-shadow: 0 1rem 3rem rgba(0,0,0,0.175);
        }
        .nav-tabs .nav-link { color: #4e73df; }
        .nav-tabs .nav-link.active { font-weight: bold; }
    </style>
</head>

<body>

<div class="container">
    <div class="row justify-content-center">
        <div class="col-12 col-md-8 col-lg-5">

            <!-- Brand Header above the card -->
            <div class="text-center text-white mb-4">
                <i class="bi bi-book-half display-4"></i>
                <h1 class="h2 fw-bold">BookSphere</h1>
                <p class="opacity-75">University Library Management System</p>
            </div>

            <div class="card auth-card border-0">
                <div class="card-body p-4 p-sm-5">

                    <!-- Tabs -->
                    <ul class="nav nav-tabs nav-fill mb-4" id="authTabs" role="tablist">
                        <li class="nav-item">
                            <button class="nav-link <%= showRegTab ? "" : "active" %>" id="login-tab" data-bs-toggle="tab" data-bs-target="#login-panel" type="button">Sign In</button>
                        </li>
                        <li class="nav-item">
                            <button class="nav-link <%= showRegTab ? "active" : "" %>" id="reg-tab" data-bs-toggle="tab" data-bs-target="#reg-panel" type="button">Register</button>
                        </li>
                    </ul>

                    <div class="tab-content">

                        <!-- ── Login Panel ── -->
                        <div class="tab-pane fade <%= showRegTab ? "" : "show active" %>" id="login-panel">

                            <% if (loginError != null) { %>
                            <div class="alert alert-danger small py-2">Invalid username or password.</div>
                            <% } %>

                            <% if ("true".equals(registered)) { %>
                            <div class="alert alert-success small py-2">Account created! Please sign in.</div>
                            <% } %>

                            <form action="<%= ctx %>/login" method="POST">
                                <input type="hidden" name="from" value="home">
                                <div class="mb-3">
                                    <label class="form-label small fw-bold">Username</label>
                                    <input type="text" name="username" class="form-control" placeholder="username" required autofocus>
                                </div>
                                <div class="mb-4">
                                    <label class="form-label small fw-bold">Password</label>
                                    <input type="password" name="password" class="form-control" placeholder="••••••••" required>
                                </div>
                                <button type="submit" class="btn btn-primary w-100 fw-bold py-2" style="background-color: #4E73DF; border: none;">
                                    Sign In
                                </button>
                            </form>
                            <div class="mt-3 text-center">
                                <small class="text-muted">Default: <code>admin / admin123</code></small>
                            </div>
                        </div>

                        <!-- ── Register Panel ── -->
                        <div class="tab-pane fade <%= showRegTab ? "show active" : "" %>" id="reg-panel">

                            <% if (regErrorMsg != null) { %>
                            <div class="alert alert-danger small py-2"><%= regErrorMsg %></div>
                            <% } %>

                            <form action="<%= ctx %>/register" method="POST" onsubmit="return validateRegister(this)">
                                <div class="mb-3">
                                    <label class="form-label small fw-bold">Full Name</label>
                                    <input type="text" name="fullName" class="form-control" required>
                                </div>
                                <div class="mb-3">
                                    <label class="form-label small fw-bold">Username</label>
                                    <input type="text" name="username" class="form-control" required>
                                </div>
                                <div class="mb-3">
                                    <label class="form-label small fw-bold">Password</label>
                                    <input type="password" name="password" class="form-control" required minlength="6">
                                </div>
                                <div class="mb-4">
                                    <label class="form-label small fw-bold">Confirm Password</label>
                                    <input type="password" name="confirmPassword" class="form-control" required>
                                </div>
                                <button type="submit" class="btn btn-dark w-100 fw-bold py-2">
                                    Create Account
                                </button>
                            </form>
                        </div>

                    </div>
                </div>
            </div>

            <div class="text-center text-white-50 mt-4">
                <small>&copy; 2026 University Library Portal</small>
            </div>

        </div>
    </div>
</div>

<!-- Bootstrap 5 Bundle (JS + Popper) -->
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>

<script>
    function validateRegister(form) {
        if (form.password.value !== form.confirmPassword.value) {
            alert('Passwords do not match!');
            return false;
        }
        return true;
    }
</script>

</body>
</html>