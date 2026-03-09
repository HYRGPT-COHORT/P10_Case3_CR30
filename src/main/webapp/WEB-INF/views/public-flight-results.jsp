<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Flight Search Results</title>
      <link rel="stylesheet" href="<%= request.getContextPath() %>/resources/Css/pages/public-flight-results.css" />
  <link rel="stylesheet" href="<%= request.getContextPath() %>/resources/Css/layout.css" />
</head>
<body>
  <%@ include file="includes/header.jsp" %>
<div class="container">
    <h1>Flight Search Results</h1>

    <div class="meta">
        <strong>From:</strong> ${source}&nbsp;&nbsp;
        <strong>To:</strong> ${destination}&nbsp;&nbsp;
        <strong>Date:</strong> ${date}
    </div>

    <c:choose>
        <c:when test="${not empty flights}">
            <table>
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
                            <a href="${pageContext.request.contextPath}/booking/form?flightId=${flight.flightId}">Book</a>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </c:when>
        <c:otherwise>
            <p>No flights found for the selected route.</p>
        </c:otherwise>
    </c:choose>

    <a class="back-link" href="<%= request.getContextPath() %>/"><- Back to Home</a>
</div>
  <%@ include file="includes/footer.jsp" %>
</body>
</html>



