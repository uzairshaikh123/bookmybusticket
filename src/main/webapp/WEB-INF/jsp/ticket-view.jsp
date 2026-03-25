<%@ page import="java.util.*" %><%@ include file="partials/header.jsp" %>
<% Map<String,String> t=(Map<String,String>)request.getAttribute("ticket"); if(t==null){ %>
<p class="msg">Ticket not found.</p>
<% } else { %>
<div class="ticket-full-view">
  <div class="ticket-full-header">
    <div class="ticket-brand"><img src="${pageContext.request.contextPath}/assets/logo.svg" alt="" class="ticket-logo"><span>bookmybusticket</span></div>
    <h1>E-Ticket</h1>
  </div>
  <div class="ticket-full-card">
    <div class="ticket-full-id"><%=t.get("id")%> · <%=t.get("date")%></div>
    <div class="ticket-full-route">
      <div class="ticket-full-station"><span class="city"><%=t.get("from")%></span><span class="label">Departure <%=t.get("dep_time")!=null?t.get("dep_time"):t.get("time")%></span></div>
      <div class="ticket-full-line"><span class="dot"></span><span class="line"></span><span class="dot"></span></div>
      <div class="ticket-full-station"><span class="city"><%=t.get("to")%></span><span class="label">Arrival <%=t.get("arr_time")!=null?t.get("arr_time"):t.get("time")%></span></div>
    </div>
    <div class="ticket-full-details">
      <div class="detail-row"><span>Route</span><strong><%=t.get("bus")%></strong></div>
      <div class="detail-row"><span>Passenger</span><strong><%=t.get("name")%></strong></div>
      <div class="detail-row"><span>Seats</span><strong><%=t.get("seats")%></strong></div>
      <div class="detail-row"><span>Total price</span><strong class="price">&#8377;<%=t.get("amt")%></strong></div>
    </div>
    <div class="ticket-full-barcode">
      <svg class="barcode-svg" viewBox="0 0 200 50" xmlns="http://www.w3.org/2000/svg">
        <% String bc="BM"+t.get("id"); for(int i=0;i<bc.length();i++){ int w=(bc.charAt(i)%3)+1; %>
        <rect x="<%=i*8%>" y="5" width="<%=w%>" height="35" fill="#111"/>
        <% } %>
      </svg>
      <span class="barcode-code"><%=bc%></span>
    </div>
    <a href="${pageContext.request.contextPath}/ticket?id=<%=t.get("id")%>" class="ticket-download-btn">Download PDF</a>
  </div>
</div>
<% } %>
<%@ include file="partials/footer.jsp" %>
<%-- Full-screen e-ticket preview: data from TicketServlet when view=1 and booking CONFIRMED for session user. --%>
<%-- SVG barcode is decorative simplification; PDF uses OpenPDF Barcode128 for printable tickets. --%>
<%-- Download link hits same servlet without view= to stream application/pdf attachment. --%>
