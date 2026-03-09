<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!doctype html>
<html lang="en">
<head>
  <meta charset="utf-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1" />
  <title>Admin Dashboard</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet" />
    <link rel="stylesheet" href="<%= request.getContextPath() %>/resources/Css/pages/admin-dashboard.css" />
  <link rel="stylesheet" href="<%= request.getContextPath() %>/resources/Css/layout.css" />
</head>
<body>
  <%@ include file="includes/header.jsp" %>
  <main class="container py-4 py-md-5">
    <div class="d-flex justify-content-between align-items-center mb-2">
      <h1 class="h3 mb-0">Admin Dashboard</h1>
      <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/auth/login">Logout</a>
    </div>
    <p class="text-muted mb-4">Flight Management</p>

    <c:if test="${not empty successMessage}">
      <div class="alert alert-success" role="alert">${successMessage}</div>
    </c:if>
    <c:if test="${not empty errorMessage}">
      <div class="alert alert-danger" role="alert">${errorMessage}</div>
    </c:if>

    <div class="row g-4">
      <div class="col-12 col-lg-6">
        <section class="card panel shadow-sm h-100">
          <div class="card-body p-4 p-md-5 text-center">
            <div class="feature-icon add-icon">+</div>
            <h2 class="h5 mb-2">Add New Flight</h2>
            <p class="text-muted mb-3">Create new flight routes and schedules for your airline.</p>
            <a class="btn btn-primary" href="${pageContext.request.contextPath}/admin/flights/add">Add Flight</a>
          </div>
        </section>
      </div>
      <div class="col-12 col-lg-6">
        <section class="card panel shadow-sm h-100">
          <div class="card-body p-4 p-md-5 text-center">
            <div class="feature-icon view-icon">=</div>
            <h2 class="h5 mb-2">View Flights</h2>
            <p class="text-muted mb-3">View and manage all existing flight schedules and journeys.</p>
            <a class="btn btn-success" href="${pageContext.request.contextPath}/admin/flights/view">View Flights</a>
          </div>
        </section>
      </div>
    </div>
  </main>
  <%@ include file="includes/footer.jsp" %>
</body>
</html>



