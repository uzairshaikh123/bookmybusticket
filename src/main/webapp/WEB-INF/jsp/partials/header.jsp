<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html><html><head>
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>bookmybusticket</title><link rel="stylesheet" href="${pageContext.request.contextPath}/assets/style.css">
<script src="${pageContext.request.contextPath}/assets/app.js" defer></script></head><body>
<%-- Site chrome: nav links depend on session userId vs admin; logout posts to /auth with action=logout. --%>
<%-- CSS/JS use contextPath so assets resolve when the app is deployed under a non-root context. --%>
<nav>
  <a class="brand" href="${pageContext.request.contextPath}/"><img src="${pageContext.request.contextPath}/assets/logo.svg" alt="" class="nav-logo"><span>bookmybusticket</span></a>
  <% boolean isUser = session.getAttribute("userId") != null; boolean isAdmin = Boolean.TRUE.equals(session.getAttribute("admin")); boolean loggedIn = isUser || isAdmin; %>
  <% if (isUser) { %><a href="${pageContext.request.contextPath}/my-bookings">My Bookings</a><% } %>
  <% if (isAdmin) { %><a href="${pageContext.request.contextPath}/admin">Admin</a><% } %>
  <% if (loggedIn) { %>
  <form method="post" action="${pageContext.request.contextPath}/auth" class="inline"><input type="hidden" name="action" value="logout"><button>Logout</button></form>
  <% } else { %>
  <a href="${pageContext.request.contextPath}/login">Sign in</a>
  <a href="${pageContext.request.contextPath}/register">Register</a>
  <a href="${pageContext.request.contextPath}/admin-login">Admin</a>
  <% } %>
</nav>
<main><section class="panel">
