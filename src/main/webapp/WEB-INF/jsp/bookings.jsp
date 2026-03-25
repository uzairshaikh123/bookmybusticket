<%@ page import="java.util.*" %><%@ include file="partials/header.jsp" %>
<h2>My Tickets</h2>
<% if ("success".equals(request.getParameter("toast"))) { %><p class="msg toast-success">Payment successful! Your ticket is confirmed.</p><% } %>
<div class="my-tickets-cards">
<% for (Map<String,String> r : (List<Map<String,String>>)request.getAttribute("rows")) { %>
<div class="ticket-card-ref">
  <div class="ticket-card-header">
    <span class="ticket-date-badge"><%=r.get("date")%></span>
    <span class="ticket-status-badge <%= "CONFIRMED".equals(r.get("status")) ? "active" : "expired" %>"><%= "CONFIRMED".equals(r.get("status")) ? "Active" : r.get("status")%></span>
  </div>
  <div class="ticket-route-block">
    <div class="ticket-station"><span class="station-label">Departure</span><strong><%=r.get("from")%></strong><span class="station-time"><%=r.get("dep_time") != null ? r.get("dep_time") : r.get("time")%></span></div>
    <div class="ticket-route-line"><span class="dot"></span><span class="line"></span><span class="dot"></span></div>
    <div class="ticket-station"><span class="station-label">Arrival</span><strong><%=r.get("to")%></strong><span class="station-time"><%=r.get("arr_time") != null ? r.get("arr_time") : r.get("time")%></span></div>
  </div>
  <div class="ticket-meta"><span class="meta-item">&#128652; <%=r.get("bus")%></span><span class="meta-item">&#128100; <%=r.get("seats")%> seat(s)</span><span class="meta-item">&#8377;<%=r.get("amt")%></span></div>
  <div class="ticket-id">#<%=r.get("id")%></div>
  <% if ("CONFIRMED".equals(r.get("status"))) { %>
  <a href="${pageContext.request.contextPath}/ticket?id=<%=r.get("id")%>&view=1" class="ticket-show-btn">Show Ticket</a>
  <% } else { %><span class="ticket-pending">Pending payment</span><% } %>
</div><% } %>
</div>
<%@ include file="partials/footer.jsp" %>
<%-- My bookings list: CONFIRMED rows link to HTML ticket (view=1) or PDF download from TicketServlet. --%>
<%-- toast=success shown after PayU success + session-restore redirect to this page. --%>
<%-- Status badge CSS classes distinguish active vs pending/other states for quick scanning. --%>