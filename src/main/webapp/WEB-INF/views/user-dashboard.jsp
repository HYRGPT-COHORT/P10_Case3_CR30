<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!doctype html>
<html lang="en">
<head>
  <meta charset="utf-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1" />
  <title>My Dashboard</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet" />
    <link rel="stylesheet" href="<%= request.getContextPath() %>/resources/Css/pages/user-dashboard.css" />
  <link rel="stylesheet" href="<%= request.getContextPath() %>/resources/Css/layout.css" />
</head>
<body>
  <%@ include file="includes/header.jsp" %>
  <main class="container py-4 py-md-5">
    <div class="d-flex justify-content-between align-items-center mb-4">
      <h1 class="h3 mb-0">My Dashboard</h1>
      <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/auth/login">Logout</a>
    </div>

    <p class="text-muted mb-4">Welcome to your flight dashboard.</p>

    <div class="row g-4">
      <div class="col-12 col-lg-6">
        <section class="card panel shadow-sm h-100">
          <div class="card-body p-4">
            <h2 class="h5">My Bookings</h2>
            <p class="text-muted mb-3">View your booked flights and status.</p>
            <a class="btn btn-primary" href="${pageContext.request.contextPath}/user/bookings">View My Bookings</a>
          </div>
        </section>
      </div>
      <div class="col-12 col-lg-6">
        <section class="card panel shadow-sm h-100">
          <div class="card-body p-4">
            <h2 class="h5">Search Flights</h2>
            <p class="text-muted mb-3">Find available flights by source and destination.</p>
            <a class="btn btn-success" href="${pageContext.request.contextPath}/user/search-flights">Find Flights</a>
          </div>
        </section>
      </div>
    </div>
  </main>
  <%@ include file="includes/footer.jsp" %>
</body>
</html>


