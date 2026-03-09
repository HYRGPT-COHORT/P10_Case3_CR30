<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!doctype html>
<html lang="en">
<head>
  <meta charset="utf-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1" />
  <title>Add Flight</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet" />
  <link rel="stylesheet" href="<%= request.getContextPath() %>/resources/Css/layout.css" />
</head>
<body class="bg-light">
  <%@ include file="includes/header.jsp" %>
  <main class="container py-4 py-md-5">
    <div class="d-flex justify-content-between align-items-center mb-4">
      <h1 class="h3 mb-0">Add Flight</h1>
      <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/admin/dashboard">Back to Dashboard</a>
    </div>

    <c:if test="${not empty errorMessage}">
      <div class="alert alert-danger" role="alert">${errorMessage}</div>
    </c:if>

    <section class="card shadow-sm">
      <div class="card-body p-4">
        <form:form method="post" action="${pageContext.request.contextPath}/admin/flights/add" modelAttribute="flightForm">
          <div class="mb-3">
            <label class="form-label" for="flightNumber">Flight Number</label>
            <form:input path="flightNumber" id="flightNumber" cssClass="form-control" required="required" />
          </div>
          <div class="row g-3">
            <div class="col-md-6">
              <label class="form-label" for="source">Source</label>
              <form:input path="source" id="source" cssClass="form-control" required="required" />
            </div>
            <div class="col-md-6">
              <label class="form-label" for="destination">Destination</label>
              <form:input path="destination" id="destination" cssClass="form-control" required="required" />
            </div>
          </div>
          <div class="row g-3 mt-1">
            <div class="col-md-6">
              <label class="form-label" for="departureTime">Departure Time</label>
              <form:input path="departureTime" id="departureTime" cssClass="form-control" placeholder="HH:mm" required="required" />
            </div>
            <div class="col-md-6">
              <label class="form-label" for="arrivalTime">Arrival Time</label>
              <form:input path="arrivalTime" id="arrivalTime" cssClass="form-control" placeholder="HH:mm" required="required" />
            </div>
          </div>
          <div class="row g-3 mt-1">
            <div class="col-md-6">
              <label class="form-label" for="capacity">Capacity</label>
              <form:input path="capacity" id="capacity" cssClass="form-control" type="number" min="20" required="required" />
              <small class="text-muted">Default capacity is 20 seats.</small>
            </div>
            <div class="col-md-6">
              <label class="form-label" for="pricePerSeat">Price Per Seat</label>
              <form:input path="pricePerSeat" id="pricePerSeat" cssClass="form-control" type="number" step="0.01" min="0" required="required" />
            </div>
          </div>
          <button class="btn btn-primary mt-4" type="submit">Save Flight</button>
        </form:form>
      </div>
    </section>
  </main>
  <%@ include file="includes/footer.jsp" %>
</body>
</html>


