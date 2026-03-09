<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!doctype html>
<html lang="en">
<head>
  <meta charset="utf-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1" />
  <title>Login</title>

  <!-- Bootstrap 5 -->
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet" />

    <link rel="stylesheet" href="<%= request.getContextPath() %>/resources/Css/pages/login.css" />
  <link rel="stylesheet" href="<%= request.getContextPath() %>/resources/Css/layout.css" />
</head>

<body>
  <%@ include file="includes/header.jsp" %>
  <main class="container">
    <div class="row justify-content-center">
      <div class="col-12 col-sm-10 col-md-7 col-lg-5">
        <div class="card login-card shadow-lg rounded-4">
          <div class="card-body p-4 p-md-5">
            <div class="mb-4">
              <h1 class="h3 mb-1">Welcome back</h1>
              <p class="text-muted mb-0">Sign in to continue.</p>
            </div>

            <c:if test="${not empty successMessage}">
              <div class="alert alert-success py-2 mb-3" role="alert">
                ${successMessage}
              </div>
            </c:if>

            <c:if test="${not empty errorMessage}">
              <div class="alert alert-danger py-2 mb-3" role="alert">
                ${errorMessage}
              </div>
            </c:if>

            <form:form method="post" modelAttribute="loginForm" action="${pageContext.request.contextPath}/auth/login" novalidate="novalidate">
              <div class="mb-3">
                <label for="email" class="form-label">Email</label>
                <form:input id="email" path="email" type="email"
                            cssClass="form-control form-control-lg"
                            placeholder="name@company.com"
                            required="required"
                            aria-describedby="emailHelp" />
                <div id="emailHelp" class="form-text">We'll never share your email.</div>
                <div class="field-error"><form:errors path="email" /></div>
              </div>

              <div class="mb-3">
                <label for="password" class="form-label">Password</label>
                <form:password id="password" path="password"
                               cssClass="form-control form-control-lg"
                               placeholder="********"
                               required="required" />
                <div class="field-error"><form:errors path="password" /></div>
              </div>

              <div class="d-grid mt-4">
                <button type="submit" class="btn btn-primary btn-lg">
                  Login
                </button>
              </div>
            </form:form>

            <hr class="my-4" />

            <p class="mb-0 text-muted">
              New here?
              <a class="muted-link text-decoration-none fw-semibold"
                 href="${pageContext.request.contextPath}/auth/signup">
                Create an account
              </a>
            </p>
          </div>
        </div>

        <p class="text-center text-muted mt-3 mb-0 small">
          &copy; ${pageContext.request.serverName}
        </p>
      </div>
    </div>
  </main>

  <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
  <%@ include file="includes/footer.jsp" %>
</body>
</html>



