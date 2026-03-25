<%@ include file="partials/header.jsp" %>
<div class="auth-card">
  <h2>Create Account</h2>
  <form method="post" action="${pageContext.request.contextPath}/register" class="auth-form">
    <input type="hidden" name="action" value="register">
    <input name="name" placeholder="Full name" required>
    <input name="email" type="email" placeholder="Email address" required>
    <input name="phone" placeholder="Phone number" required>
    <input name="password" type="password" placeholder="Password" required>
    <button>Register</button>
  </form>
  <% if (request.getParameter("msg") != null) { %><p class="msg"><%=request.getParameter("msg")%></p><% } %>
  <p class="auth-links">Already have an account? <a href="${pageContext.request.contextPath}/login">Login</a></p>
</div>
<%@ include file="partials/footer.jsp" %>
<%-- Registration collects name, email, phone, password; AuthServlet hashes password before UserDao.register. --%>
<%-- Duplicate email returns false and redirects back with Registration failed message. --%>
<%-- On success redirects to login with prompt to sign in. --%>
