<%@ include file="partials/header.jsp" %>
<div class="auth-card">
  <h2>User Login</h2>
  <form method="post" action="${pageContext.request.contextPath}/login" class="auth-form">
    <input type="hidden" name="action" value="login">
    <input name="email" type="email" placeholder="Email address" required>
    <input name="password" type="password" placeholder="Password" required>
    <button>Login</button>
  </form>
  <% if (request.getParameter("msg") != null) { %><p class="msg"><%=request.getParameter("msg")%></p><% } %>
  <p class="auth-links">No account? <a href="${pageContext.request.contextPath}/register">Create one</a> &nbsp;|&nbsp; Admin? <a href="${pageContext.request.contextPath}/admin-login">Admin Login</a></p>
</div>
<%@ include file="partials/footer.jsp" %>
<%-- User login form posts action=login to AuthServlet; msg query shows validation or credential errors. --%>
<%-- Links to register and admin-login; session userId set on successful UserDao.login. --%>
<%-- Centered auth-card layout shared with register and admin-login pages. --%>