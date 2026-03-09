<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<!doctype html>
<html lang="en">
<head>
  <meta charset="utf-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1" />
  <title>Flight Journey Status</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet" />
    <link rel="stylesheet" href="<%= request.getContextPath() %>/resources/Css/pages/view-flights.css" />
  <link rel="stylesheet" href="<%= request.getContextPath() %>/resources/Css/layout.css" />
</head>
<body>
  <%@ include file="includes/header.jsp" %>
  <main class="container py-4 py-md-5">
    <div class="d-flex justify-content-between align-items-center mb-4">
      <h1 class="h3 mb-0">Flight Journey Status</h1>
      <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/dashboard">Back to Dashboard</a>
    </div>

    <div class="soft-info p-3 mb-3">
      <strong>Current Date:</strong> ${currentDate}
    </div>

    <c:if test="${not empty successMessage}">
      <div class="alert alert-success" role="alert">${successMessage}</div>
    </c:if>
    <c:if test="${not empty errorMessage}">
      <div class="alert alert-danger" role="alert">${errorMessage}</div>
    </c:if>

    <section class="card status-card shadow-sm">
      <div class="card-body p-3 p-md-4">
        <ul class="nav nav-tabs mb-3" id="journeyTabs">
          <li class="nav-item">
            <button class="nav-link active" id="upcoming-tab" data-bs-toggle="tab" data-bs-target="#upcoming" type="button" role="tab">
              Upcoming Journeys <span class="badge text-bg-primary ms-1">${fn:length(upcomingJourneys)}</span>
            </button>
          </li>
          <li class="nav-item">
            <button class="nav-link" id="completed-tab" data-bs-toggle="tab" data-bs-target="#completed" type="button" role="tab">
              Completed Journey <span class="badge text-bg-success ms-1">${fn:length(completedJourneys)}</span>
            </button>
          </li>
        </ul>

        <div class="tab-content">
          <div class="tab-pane fade show active" id="upcoming" role="tabpanel" aria-labelledby="upcoming-tab">
            <div class="table-responsive">
              <table class="table table-striped align-middle mb-0">
                <thead>
                  <tr>
                    <th>Flight Number</th>
                    <th>Journey Date</th>
                    <th>Total Passengers</th>
                    <th>Total Bookings</th>
                    <th>Total Revenue</th>
                    <th>Days Until Journey</th>
                  </tr>
                </thead>
                <tbody>
                  <c:forEach var="j" items="${upcomingJourneys}">
                    <tr>
                      <td>${j.flightNumber}</td>
                      <td>${j.journeyDate}</td>
                      <td>${j.totalPassengers}</td>
                      <td>${j.totalBookings}</td>
                      <td><fmt:formatNumber value="${j.totalRevenue}" type="number" minFractionDigits="2" maxFractionDigits="2" /></td>
                      <td>${j.daysUntilJourney} days</td>
                    </tr>
                  </c:forEach>
                  <c:if test="${empty upcomingJourneys}">
                    <tr>
                      <td colspan="6" class="text-center text-muted">No upcoming journeys with bookings.</td>
                    </tr>
                  </c:if>
                </tbody>
              </table>
            </div>
          </div>

          <div class="tab-pane fade" id="completed" role="tabpanel" aria-labelledby="completed-tab">
            <div class="table-responsive">
              <table class="table table-striped align-middle mb-0">
                <thead>
                  <tr>
                    <th>Flight Number</th>
                    <th>Journey Date</th>
                    <th>Total Passengers</th>
                    <th>Total Bookings</th>
                    <th>Total Revenue</th>
                    <th>Days Until Journey</th>
                  </tr>
                </thead>
                <tbody>
                  <c:forEach var="j" items="${completedJourneys}">
                    <tr>
                      <td>${j.flightNumber}</td>
                      <td>${j.journeyDate}</td>
                      <td>${j.totalPassengers}</td>
                      <td>${j.totalBookings}</td>
                      <td><fmt:formatNumber value="${j.totalRevenue}" type="number" minFractionDigits="2" maxFractionDigits="2" /></td>
                      <td>${j.daysUntilJourney} days</td>
                    </tr>
                  </c:forEach>
                  <c:if test="${empty completedJourneys}">
                    <tr>
                      <td colspan="6" class="text-center text-muted">No completed journeys with bookings.</td>
                    </tr>
                  </c:if>
                </tbody>
              </table>
            </div>
          </div>
        </div>
      </div>
    </section>
  </main>

  <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
  <%@ include file="includes/footer.jsp" %>
</body>
</html>



