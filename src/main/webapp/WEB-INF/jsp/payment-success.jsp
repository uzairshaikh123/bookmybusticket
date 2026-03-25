<%@ page import="java.util.*" %><%@ include file="partials/header.jsp" %>
<% Map<String,String> b=(Map<String,String>)request.getAttribute("booking"); %>
<div class="auth-card payment-result success">
  <div class="result-icon">&#10003;</div>
  <h2>Payment Successful!</h2>
  <p>Your bus tickets have been confirmed.</p>
  <% if (b != null) { %><p class="booking-detail">Booking #<%=b.get("id")%> | <%=b.get("bus")%> | Seats: <%=b.get("seats")%> | &#8377;<%=b.get("amt")%></p><% } %>
  <p><a href="${pageContext.request.contextPath}/my-bookings" class="btn">View My Bookings</a>
  <% if (b != null && "CONFIRMED".equals(b.get("status"))) { %> <a href="${pageContext.request.contextPath}/ticket?id=<%=b.get("id")%>" class="btn secondary">Download Ticket</a><% } %></p>
</div>
<%@ include file="partials/footer.jsp" %>
<%-- Legacy or alternate success view: shows optional booking map and links to my-bookings / PDF. --%>
<%-- Primary flow may redirect straight to my-bookings after PayU; this JSP remains for explicit forwards. --%>
<%-- booking attribute expected from controller when used; null-safe checks avoid NPE in template. --%>
