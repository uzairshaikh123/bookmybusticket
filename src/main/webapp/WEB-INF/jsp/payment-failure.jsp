<%@ page import="java.util.*" %><%@ include file="partials/header.jsp" %>
<% String msg=(String)request.getAttribute("message"); %>
<div class="auth-card payment-result failure">
  <div class="result-icon">&#10007;</div>
  <h2>Payment Failed</h2>
  <p><%=msg != null ? msg : "We were unable to process your payment. Your seats have been released."%></p>
  <p><a href="${pageContext.request.contextPath}/my-bookings" class="btn">My Bookings</a>
  <a href="${pageContext.request.contextPath}/" class="btn secondary">Search Buses Again</a></p>
</div>
<%@ include file="partials/footer.jsp" %>
<%-- Payment failure landing: message from request attribute or generic copy; links back to bookings or search. --%>
<%-- Used when a controller forwards here instead of home toast=failure redirect pattern. --%>
<%-- Styling reuses payment-result failure classes from style.css for consistent UX. --%>
