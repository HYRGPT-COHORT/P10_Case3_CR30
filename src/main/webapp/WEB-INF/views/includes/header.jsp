<header class="app-header">
  <div class="app-shell app-header-inner">
    <a class="brand" href="<%= request.getContextPath() %>/">
      <span class="brand-logo" aria-hidden="true">&#9992;</span>
      <span>Flight Management</span>
    </a>
    <nav class="app-nav" aria-label="Primary navigation">
      <a href="<%= request.getContextPath() %>/">Home</a>
      <a href="<%= request.getContextPath() %>/auth/login">Login</a>
      <a href="<%= request.getContextPath() %>/auth/signup">Sign Up</a>
    </nav>
  </div>
</header>
