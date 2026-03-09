<%@ page language="java" contentType="text/html; charset=UTF-8"
		pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>Something Went Wrong</title>
  <link rel="stylesheet" href="<%= request.getContextPath() %>/resources/Css/layout.css" />
	<link rel="stylesheet" href="<%= request.getContextPath() %>/resources/Css/pages/error.css" />
</head>
<body>
  <%@ include file="includes/header.jsp" %>

	<main class="app-main">
		<section class="error-wrap app-shell">
			<article class="error-card">
				<p class="error-code">${empty errorCode ? 'Error' : errorCode}</p>
				<h1 class="error-title">${empty errorTitle ? 'Something went wrong' : errorTitle}</h1>
				<p class="error-message">
					${empty errorMessage ? 'An unexpected error occurred. Please try again.' : errorMessage}
				</p>
				<p class="error-hint">
					${empty errorHint ? 'Please use the options below to continue.' : errorHint}
				</p>
				<p class="error-meta">Status: ${empty errorCode ? 'N/A' : errorCode}</p>

				<div class="error-actions">
					<a class="btn" href="${pageContext.request.contextPath}/">Go to Home</a>
					<a class="btn btn-secondary" href="${pageContext.request.contextPath}/auth/signup">Go to Signup</a>
				</div>
			</article>
		</section>
	</main>

  <%@ include file="includes/footer.jsp" %>
</body>
</html>
