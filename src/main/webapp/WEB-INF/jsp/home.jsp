<%@ page import="java.util.*" %><%@ page import="java.text.SimpleDateFormat" %><%@ include file="partials/header.jsp" %>
<h2>Find Buses</h2>
<form method="get" action="${pageContext.request.contextPath}/" class="search-bar">
  <input name="from" placeholder="From" value="${from}">
  <input name="to" placeholder="To" value="${to}">
  <button type="submit">Search</button>
</form>
<div class="bus-ticket-cards">
<% for (Map<String,String> b : (List<Map<String,String>>)request.getAttribute("buses")) {
  String depDate = b.get("dep_date");
  String dateDisplay = depDate;
  if (depDate != null && depDate.length() >= 10) {
    try {
      dateDisplay = new SimpleDateFormat("dd MMM yyyy").format(new SimpleDateFormat("yyyy-MM-dd").parse(depDate.substring(0,10)));
    } catch (Exception e) {}
  }
%>
<div class="ticket-card-ref">
  <div class="ticket-card-header">
    <span class="ticket-date-badge"><%=dateDisplay%></span>
    <span class="ticket-status-badge">Available</span>
  </div>
  <div class="ticket-route-block">
    <div class="ticket-station"><span class="station-label">Departure</span><strong><%=b.get("from")%></strong><span class="station-time"><%=b.get("dep_time")%></span></div>
    <div class="ticket-route-line"><span class="dot"></span><span class="line"></span><span class="dot"></span></div>
    <div class="ticket-station"><span class="station-label">Arrival</span><strong><%=b.get("to")%></strong><span class="station-time"><%=b.get("arr_time")%></span></div>
  </div>
  <div class="ticket-meta"><span class="meta-item">&#128652; <%=b.get("name")%></span><span class="meta-item">&#8377;<%=b.get("fare")%>/seat</span></div>
  <form method="get" action="${pageContext.request.contextPath}/booking/seats" class="ticket-action">
    <input type="hidden" name="busId" value="<%=b.get("id")%>"><input type="hidden" name="date" value="<%=depDate%>">
    <button type="submit">Book Now</button>
  </form>
</div><% } %>
</div>
<% if (request.getParameter("msg") != null) { %><p class="msg"><%=request.getParameter("msg")%></p><% } %>
<% if ("failure".equals(request.getParameter("toast"))) { %><p class="msg toast-failure">Payment failed. Please try again.</p><% } %>
<%@ include file="partials/footer.jsp" %>
<%-- Home search: optional from/to filters; each card posts busId+date to booking/seats for seat selection. --%>
<%-- dep_date formatted with SimpleDateFormat for display; raw yyyy-MM-dd kept in hidden field for APIs. --%>
<%-- toast=failure surfaces PayU decline on return to home without a dedicated error page. --%>