<%@ include file="partials/header.jsp" %>
<div class="auth-card">
  <h2>Admin Login</h2>
  <form method="post" action="${pageContext.request.contextPath}/admin-login" class="auth-form">
    <input type="hidden" name="action" value="admin">
    <input name="username" placeholder="Admin username" required>
    <input name="password" type="password" placeholder="Admin password" required>
    <button>Admin Login</button>
  </form>
  <% if (request.getParameter("msg") != null) { %><p class="msg"><%=request.getParameter("msg")%></p><% } %>
  <p class="auth-links">Back to <a href="${pageContext.request.contextPath}/login">User Login</a></p>
</div>
<%@ include file="partials/footer.jsp" %>
<%-- Admin login posts action=admin; success sets session admin=true and redirects to /admin (AdminFilter). --%>
<%-- Separate from user login to avoid mixing passenger and operator sessions on same forms. --%>
<%-- Invalid credentials redirect here with msg query for inline feedback. --%>
