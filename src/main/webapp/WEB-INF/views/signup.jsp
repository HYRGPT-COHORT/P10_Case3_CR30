<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!doctype html>
<html lang="en">
<head>
  <meta charset="utf-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1" />
  <title>Sign Up</title>

  <!-- Bootstrap 5 -->
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet" />

    <link rel="stylesheet" href="<%= request.getContextPath() %>/resources/Css/pages/signup.css" />
  <link rel="stylesheet" href="<%= request.getContextPath() %>/resources/Css/layout.css" />
</head>

<body>
  <%@ include file="includes/header.jsp" %>
  <main class="container">
    <div class="row justify-content-center">
      <div class="col-12 col-sm-10 col-md-7 col-lg-5">
        <div class="card signup-card shadow-lg rounded-4">
          <div class="card-body p-4 p-md-5">
            <div class="mb-4">
              <h1 class="h3 mb-1">Create your account</h1>
              <p class="text-muted mb-0">It only takes a minute.</p>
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

            <form:form method="post" modelAttribute="signupForm" action="${pageContext.request.contextPath}/auth/signup"
             novalidate="novalidate" id="signupFormElement">
              <div class="mb-3">
                <label for="email" class="form-label">Email</label>
                <form:input id="email" path="email" type="email"
                            cssClass="form-control form-control-lg"
                            placeholder="name@company.com"
                            required="required" />
                <div class="field-error"><form:errors path="email" /></div>
                <div id="emailClientError" class="field-error is-hidden"></div>
              </div>

              <div class="mb-3">
                <label for="password" class="form-label">Password</label>
                <form:password id="password" path="password"
                               cssClass="form-control form-control-lg"
                               placeholder="Create a strong password"
                               required="required" />
                <div class="field-error"><form:errors path="password" /></div>
                <div id="passwordClientError" class="field-error is-hidden"></div>
              </div>

              <div class="mb-3">
                <label for="role" class="form-label">Role</label>
                <form:select id="role" path="role" cssClass="form-select form-select-lg" required="required">
                  <form:option value="" label="-- Select Role --"/>
                  <form:option value="Admin" label="Admin"/>
                  <form:option value="User" label="User"/>
                </form:select>
                <div class="field-error"><form:errors path="role" /></div>
                <div id="roleClientError" class="field-error is-hidden"></div>
              </div>

              <div class="d-grid mt-4">
                <button type="submit" class="btn btn-success btn-lg">
                  Sign Up
                </button>
              </div>
            </form:form>
          </div>
        </div>
      </div>
    </div>
  </main>

  <script>
    (function () {
      var form = document.getElementById('signupFormElement');
      if (!form) {
        return;
      }

      var email = document.getElementById('email');
      var password = document.getElementById('password');
      var role = document.getElementById('role');

      var emailError = document.getElementById('emailClientError');
      var passwordError = document.getElementById('passwordClientError');
      var roleError = document.getElementById('roleClientError');

      var passwordRegex = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&#^()_+\-=])[A-Za-z\d@$!%*?&#^()_+\-=]{8,20}$/;

      function setError(inputEl, errorEl, message) {
        if (!inputEl || !errorEl) {
          return;
        }
        if (message) {
          errorEl.textContent = message;
          errorEl.classList.remove('is-hidden');
          inputEl.classList.add('is-invalid');
        } else {
          errorEl.textContent = '';
          errorEl.classList.add('is-hidden');
          inputEl.classList.remove('is-invalid');
        }
      }

      function validateEmail() {
        var value = (email.value || '').trim();
        if (!value) {
          setError(email, emailError, 'Email is required');
          return false;
        }
        var valid = /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(value);
        if (!valid) {
          setError(email, emailError, 'Enter a valid email format');
          return false;
        }
        setError(email, emailError, '');
        return true;
      }

      function validatePassword() {
        var value = password.value || '';
        if (!value) {
          setError(password, passwordError, 'Password is required');
          return false;
        }
        if (!passwordRegex.test(value)) {
          setError(password, passwordError, 'Password must be 8-20 chars with upper, lower, number and special character');
          return false;
        }
        setError(password, passwordError, '');
        return true;
      }

      function validateRole() {
        var value = role.value || '';
        if (value !== 'Admin' && value !== 'User') {
          setError(role, roleError, 'Role must be Admin or User');
          return false;
        }
        setError(role, roleError, '');
        return true;
      }

      email.addEventListener('blur', validateEmail);
      email.addEventListener('input', validateEmail);
      password.addEventListener('blur', validatePassword);
      password.addEventListener('input', validatePassword);
      role.addEventListener('change', validateRole);
      role.addEventListener('blur', validateRole);

      form.addEventListener('submit', function (event) {
        var emailValid = validateEmail();
        var passwordValid = validatePassword();
        var roleValid = validateRole();
        var valid = emailValid && passwordValid && roleValid;
        if (!valid) {
          event.preventDefault();
        }
      });
    })();
  </script>
  <%@ include file="includes/footer.jsp" %>
</body>
</html>


