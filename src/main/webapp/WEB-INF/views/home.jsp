<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Flight Booking System - Home</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet" />
    <link rel="stylesheet" href="<%= request.getContextPath() %>/resources/Css/pages/home.css" />
    <link rel="stylesheet" href="<%= request.getContextPath() %>/resources/Css/layout.css" />
</head>
<body>
    <%@ include file="includes/header.jsp" %>

    <% String success = (String) request.getAttribute("success"); %>
    <% if (success != null && !success.isEmpty()) { %>
        <div class="alert alert-success app-shell mt-3"><%= success %></div>
    <% } %>

    <section class="hero">
        <div class="app-shell hero-content">
            <h1>Book Your Next Flight</h1>
            <p>Search routes quickly and reserve with confidence.</p>
        </div>
    </section>

    <section class="search-section app-shell app-card">
        <h2 class="search-title">Search Flights</h2>
        <form:form action="${pageContext.request.contextPath}/search-flights" method="post" modelAttribute="searchFlightForm" cssClass="search-form">
            <div class="form-group">
                <label for="source">From</label>
                <form:input path="source" id="source" type="text" placeholder="e.g. Mumbai" required="required" />
                <div class="field-error"><form:errors path="source" /></div>
            </div>
            <div class="form-group">
                <label for="destination">To</label>
                <form:input path="destination" id="destination" type="text" placeholder="e.g. Delhi" required="required" />
                <div class="field-error"><form:errors path="destination" /></div>
            </div>
            <div class="form-group">
                <label for="date">Journey Date</label>
                <form:input path="date" id="date" type="date" required="required" min="<%= java.time.LocalDate.now() %>" />
                <div class="field-error"><form:errors path="date" /></div>
            </div>
            <div class="form-group">
                <button type="submit" class="search-btn">Search</button>
            </div>
        </form:form>
    </section>

    <section class="features app-shell">
        <h2>Why Choose Us</h2>
        <div class="feature-grid">
            <div class="feature-card">
                <h3>Best Prices</h3>
                <p>Competitive fares across multiple destinations and dates.</p>
            </div>
            <div class="feature-card">
                <h3>Easy Booking</h3>
                <p>Simple steps from search to confirmation.</p>
            </div>
            <div class="feature-card">
                <h3>Secure Payments</h3>
                <p>Protected transactions and reliable confirmation flow.</p>
            </div>
            <div class="feature-card">
                <h3>Support</h3>
                <p>Responsive assistance for booking and account help.</p>
            </div>
        </div>
    </section>

    <%@ include file="includes/footer.jsp" %>
</body>
</html>

