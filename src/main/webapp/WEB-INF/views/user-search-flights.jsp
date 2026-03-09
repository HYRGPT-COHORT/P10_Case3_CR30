<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="utf-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1" />
  <title>Search Flights</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet" />
    <link rel="stylesheet" href="<%= request.getContextPath() %>/resources/Css/pages/user-search-flights.css" />
  <link rel="stylesheet" href="<%= request.getContextPath() %>/resources/Css/layout.css" />
</head>
<body>
  <%@ include file="includes/header.jsp" %>
  <main class="container py-4 py-md-5">
    <div class="d-flex justify-content-between align-items-center mb-4">
      <h1 class="h3 mb-0">Search Flights</h1>
      <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/user/dashboard">Back to Dashboard</a>
    </div>

    <section class="card shadow-sm mb-4">
      <div class="card-body p-4">
        <form method="get" action="${pageContext.request.contextPath}/user/search-flights">
          <div class="row g-3">
            <div class="col-md-4">
              <label class="form-label" for="source">Source</label>
              <input class="form-control" id="source" name="source" value="${source}" required />
            </div>
            <div class="col-md-4">
              <label class="form-label" for="destination">Destination</label>
              <input class="form-control" id="destination" name="destination" value="${destination}" required />
            </div>
            <div class="col-md-4">
              <label class="form-label" for="date">Date</label>
              <input class="form-control" id="date" name="date" value="${date}" type="date" />
            </div>
          </div>
          <button class="btn btn-success mt-3" type="submit">Find Flights</button>
        </form>
      </div>
    </section>

    <section class="card shadow-sm">
      <div class="card-body p-3 p-md-4">
        <div class="table-responsive">
          <table class="table table-striped align-middle mb-0">
            <thead>
              <tr>
                <th>Flight No</th>
                <th>Source</th>
                <th>Destination</th>
                <th>Departure</th>
                <th>Arrival</th>
                <th>Price/Seat</th>
                <th>Action</th>
              </tr>
            </thead>
            <tbody>
              <c:forEach var="flight" items="${flights}">
                <tr>
                  <td>${flight.flightNumber}</td>
                  <td>${flight.source}</td>
                  <td>${flight.destination}</td>
                  <td>${flight.departureTime}</td>
                  <td>${flight.arrivalTime}</td>
                  <td>${flight.pricePerSeat}</td>
                  <td>
                    <a class="btn btn-sm btn-primary" href="${pageContext.request.contextPath}/booking/form?flightId=${flight.flightId}">Book</a>
                  </td>
                </tr>
              </c:forEach>
              <c:if test="${empty flights}">
                <tr>
                  <td colspan="7" class="text-center text-muted">No flights found for the selected route.</td>
                </tr>
              </c:if>
            </tbody>
          </table>
        </div>
      </div>
    </section>
  </main>
  <%@ include file="includes/footer.jsp" %>
</body>
</html>



