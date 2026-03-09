<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="en">
<head>
  <meta charset="utf-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1" />
  <title>Add Passenger</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet" />
    <link rel="stylesheet" href="<%= request.getContextPath() %>/resources/Css/pages/add-passenger.css" />
  <link rel="stylesheet" href="<%= request.getContextPath() %>/resources/Css/layout.css" />
</head>
<body class="bg-light">
  <%@ include file="includes/header.jsp" %>
  <main class="container py-4 py-md-5">
    <h1 class="h3 mb-4">Add Passenger ${passengerIndex} of ${passengerCount}</h1>
    <c:if test="${not empty errorMessage}">
      <div class="alert alert-danger" role="alert">${errorMessage}</div>
    </c:if>
    <section class="card shadow-sm">
      <div class="card-body p-4">
        <form:form method="post" modelAttribute="passengerForm">
          <div class="mb-3">
            <label class="form-label" for="fullName">Full Name</label>
            <form:input path="fullName" id="fullName" cssClass="form-control" required="required" />
            <div class="field-error"><form:errors path="fullName" /></div>
          </div>
          <div class="mb-3">
            <label class="form-label" for="age">Age</label>
            <form:input path="age" id="age" type="number" min="1" max="120" cssClass="form-control" required="required" />
            <div class="field-error"><form:errors path="age" /></div>
          </div>
          <div class="mb-3">
            <label class="form-label" for="gender">Gender</label>
            <form:select path="gender" id="gender" cssClass="form-select" required="required">
              <form:option value="" label="-- Select Gender --" />
              <form:option value="Male" label="Male" />
              <form:option value="Female" label="Female" />
              <form:option value="Other" label="Other" />
            </form:select>
            <div class="field-error"><form:errors path="gender" /></div>
          </div>
          <button type="submit" class="btn btn-primary">${passengerIndex == passengerCount ? 'Complete Booking' : 'Next Passenger'}</button>
        </form:form>
      </div>
    </section>
  </main>
  <%@ include file="includes/footer.jsp" %>
</body>
</html>



