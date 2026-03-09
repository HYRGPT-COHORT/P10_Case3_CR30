<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="en">
<head>
  <meta charset="utf-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1" />
  <title>Book Flight</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet" />
    <link rel="stylesheet" href="<%= request.getContextPath() %>/resources/Css/pages/booking-form.css" />
  <link rel="stylesheet" href="<%= request.getContextPath() %>/resources/Css/layout.css" />
</head>
<body class="bg-light">
  <%@ include file="includes/header.jsp" %>
  <main class="container py-4 py-md-5">
    <div class="d-flex justify-content-between align-items-center mb-4">
      <h1 class="h3 mb-0">Book Flight</h1>
      <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/user/search-flights">Back to Search</a>
    </div>

    <c:if test="${not empty errorMessage}">
      <div class="alert alert-danger" role="alert">${errorMessage}</div>
    </c:if>

    <section class="card shadow-sm mb-4">
      <div class="card-body p-4">
        <h2 class="h5 mb-3">Selected Flight</h2>
        <p class="mb-1"><strong>Flight:</strong> ${flight.flight_number}</p>
        <p class="mb-1"><strong>Route:</strong> ${flight.source} -> ${flight.destination}</p>
        <p class="mb-0"><strong>Schedule:</strong> ${flight.departure_time} - ${flight.arrival_time}</p>
      </div>
    </section>

    <section class="card shadow-sm">
      <div class="card-body p-4">
        <form:form method="post" modelAttribute="bookingForm" action="${pageContext.request.contextPath}/booking/form">
          <form:hidden path="flightId" />
          <div class="mb-3">
            <label class="form-label" for="journeyDate">Journey Date</label>
            <form:input path="journeyDate" id="journeyDate" type="date" cssClass="form-control" required="required" />
            <div class="field-error"><form:errors path="journeyDate" /></div>
          </div>
          <div class="mb-3">
            <label class="form-label" for="passengers">Number of Passengers</label>
            <form:input path="passengers" id="passengers" type="number" min="1" cssClass="form-control" required="required" />
            <div class="field-error"><form:errors path="passengers" /></div>
          </div>
          <button type="submit" class="btn btn-primary">Book Now</button>
        </form:form>
      </div>
    </section>
  </main>
  <%@ include file="includes/footer.jsp" %>
</body>
</html>



