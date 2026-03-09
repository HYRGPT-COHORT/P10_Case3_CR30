<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!doctype html>
<html lang="en">
<head>
  <meta charset="utf-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1" />
  <title>Ticket View</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet" />
    <link rel="stylesheet" href="<%= request.getContextPath() %>/resources/Css/pages/ticket-view.css" />
  <link rel="stylesheet" href="<%= request.getContextPath() %>/resources/Css/layout.css" />
</head>
<body>
  <%@ include file="includes/header.jsp" %>
  <main class="container py-4 py-md-5">
    <div class="d-flex justify-content-between align-items-center mb-4">
      <h1 class="h3 mb-0">Ticket Details</h1>
      <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/user/bookings">Back to My Bookings</a>
    </div>

    <c:if test="${not empty successMessage}">
      <div class="alert alert-success" role="alert">${successMessage}</div>
    </c:if>
    <c:if test="${not empty errorMessage}">
      <div class="alert alert-danger" role="alert">${errorMessage}</div>
    </c:if>

      <p class="text-muted mb-1">Tickets generated: ${ticket.seats}</p>
      <p class="text-muted mb-3">Booking Total: <fmt:formatNumber value="${ticket.totalPrice}" type="number" minFractionDigits="2" maxFractionDigits="2" /></p>

    <div class="row g-3">
      <c:forEach var="p" items="${passengerTickets}" varStatus="s">
        <div class="col-12 col-md-6">
          <section class="card shadow-sm h-100">
            <div class="card-body p-4">
              <h2 class="h6 mb-3">Flight Ticket - Passenger ${s.index + 1}</h2>
              <div class="row g-2 small">
                <div class="col-12"><strong>Name:</strong> ${p.fullName}</div>
                <div class="col-6"><strong>Gender:</strong> ${p.gender}</div>
                <div class="col-6"><strong>Age:</strong> ${p.age}</div>
                <div class="col-6"><strong>Journey Date:</strong> ${ticket.journeyDate}</div>
                <div class="col-6"><strong>Seat Number:</strong> ${p.seatNo}</div>
                <div class="col-6"><strong>Booking ID:</strong> ${ticket.bookingId}</div>
                <div class="col-6"><strong>Status:</strong> ${p.status}</div>
                <div class="col-6"><strong>Flight Number:</strong> ${ticket.flightNumber}</div>
                  <div class="col-6"><strong>Ticket Price:</strong> <fmt:formatNumber value="${p.ticketPrice}" type="number" minFractionDigits="2" maxFractionDigits="2" /></div>
              </div>

              <div class="mt-3">
                <c:choose>
                  <c:when test="${not empty p.pnrNo and p.status eq 'CONFIRMED' and ticket.status eq 'CONFIRMED'}">
                    <form method="post" action="${pageContext.request.contextPath}/user/bookings/${ticket.bookingId}/tickets/${p.pnrNo}/cancel" class="m-0">
                      <button type="submit" class="btn btn-sm btn-danger">Cancel This Ticket</button>
                    </form>
                  </c:when>
                  <c:otherwise>
                    <button type="button" class="btn btn-sm btn-secondary" disabled="disabled">Ticket Cancelled</button>
                  </c:otherwise>
                </c:choose>
              </div>
            </div>
          </section>
        </div>
      </c:forEach>
    </div>
  </main>
  <%@ include file="includes/footer.jsp" %>
</body>
</html>



