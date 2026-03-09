<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="en">
<head>
  <meta charset="utf-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1" />
  <title>Booking Confirmation</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet" />
  <link rel="stylesheet" href="<%= request.getContextPath() %>/resources/Css/layout.css" />
</head>
<body class="bg-light">
  <%@ include file="includes/header.jsp" %>
  <main class="container py-4 py-md-5">
    <div class="alert alert-success" role="alert">
      Booking confirmed successfully. Booking ID: <strong>${bookingId}</strong>
    </div>

    <section class="card shadow-sm">
      <div class="card-body p-4">
        <h1 class="h4 mb-3">Booking Details</h1>
        <p><strong>Booking ID:</strong> ${ticket.bookingId}</p>
        <p><strong>Flight:</strong> ${ticket.flightNumber}</p>
        <p><strong>Journey Date:</strong> ${ticket.journeyDate}</p>
        <p><strong>Seats:</strong> ${ticket.seats}</p>
        <p><strong>Total Price:</strong> ${ticket.totalPrice}</p>
        <p><strong>Status:</strong> ${ticket.status}</p>
        <a class="btn btn-primary" href="${pageContext.request.contextPath}/user/bookings">Go to My Bookings</a>
      </div>
    </section>
  </main>
  <%@ include file="includes/footer.jsp" %>
</body>
</html>


