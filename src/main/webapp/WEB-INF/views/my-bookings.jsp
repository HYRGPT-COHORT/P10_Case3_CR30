<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="en">
<head>
  <meta charset="utf-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1" />
  <title>My Bookings</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet" />
    <link rel="stylesheet" href="<%= request.getContextPath() %>/resources/Css/pages/my-bookings.css" />
  <link rel="stylesheet" href="<%= request.getContextPath() %>/resources/Css/layout.css" />
</head>
<body>
  <%@ include file="includes/header.jsp" %>
  <main class="container py-4 py-md-5">
    <div class="d-flex justify-content-between align-items-center mb-4">
      <h1 class="h3 mb-0">My Bookings</h1>
      <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/user/dashboard">Back to Dashboard</a>
    </div>

    <c:if test="${not empty successMessage}">
      <div class="alert alert-success" role="alert">${successMessage}</div>
    </c:if>
    <c:if test="${not empty errorMessage}">
      <div class="alert alert-danger" role="alert">${errorMessage}</div>
    </c:if>

    <section class="card shadow-sm">
      <div class="card-body p-3 p-md-4">
        <div class="table-responsive">
          <table class="table table-striped align-middle mb-0">
            <thead>
              <tr>
                <th>Booking ID</th>
                <th>Flight Number</th>
                <th>Journey Date</th>
                <th>Status</th>
                <th>Action</th>
                <th>Cancel</th>
              </tr>
            </thead>
            <tbody>
              <c:forEach var="b" items="${bookings}">
                <tr>
                  <td>${b.bookingId}</td>
                  <td>${b.flightNumber}</td>
                  <td>${b.journeyDate}</td>
                  <td>
                    <c:choose>
                      <c:when test="${b.status eq 'CONFIRMED'}">
                        <span class="badge text-bg-success status-pill">BOOKED</span>
                      </c:when>
                      <c:otherwise>
                        <span class="badge text-bg-secondary status-pill">CANCELLED</span>
                      </c:otherwise>
                    </c:choose>
                  </td>
                  <td>
                    <a class="btn btn-sm btn-info text-white" href="${pageContext.request.contextPath}/user/bookings/${b.bookingId}/ticket">View Ticket</a>
                  </td>
                  <td>
                    <c:choose>
                      <c:when test="${b.status eq 'CONFIRMED'}">
                        <form method="post" action="${pageContext.request.contextPath}/user/bookings/${b.bookingId}/cancel" class="m-0">
                          <button type="submit" class="btn btn-sm btn-danger">Cancel</button>
                        </form>
                      </c:when>
                      <c:otherwise>
                        <button type="button" class="btn btn-sm btn-secondary" disabled="disabled">Cancel</button>
                      </c:otherwise>
                    </c:choose>
                  </td>
                </tr>
              </c:forEach>
              <c:if test="${empty bookings}">
                <tr>
                  <td colspan="6" class="text-center text-muted">No bookings found for this user.</td>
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



