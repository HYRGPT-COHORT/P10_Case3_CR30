<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    // Avoid redirecting to the same root URL repeatedly.
    response.sendRedirect(request.getContextPath() + "/home");
%>



