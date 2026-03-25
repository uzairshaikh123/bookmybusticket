<%@ page import="java.util.*" %><%@ include file="partials/header.jsp" %>
<% Map<String,String> b=(Map<String,String>)request.getAttribute("bus"); List<Integer> t=(List<Integer>)request.getAttribute("taken"); %>
<h2>Select Seats: <%=b.get("name")%> (<%=b.get("from")%> &rarr; <%=b.get("to")%>)</h2>
<p>Date: ${date} | Fare per seat: &#8377;<%=b.get("fare")%></p>
<div class="bus-layout"><div class="bus-front">Driver</div>
<div class="seat-map"><% int total=Integer.parseInt(b.get("seats")); int rows=(int)Math.ceil(total/4.0); int seat=1;
  for(int r=0;r<rows;r++){ %><div class="seat-row"><% for(int c=0;c<4;c++){ if(seat<=total){ boolean tk=t.contains(seat); %>
    <button type="button" class="seat <%=tk?"taken":""%>" <%=tk?"disabled":""%> onclick="pickSeat(this,<%=seat%>)" title="<%=tk?"Booked":("Seat "+seat)%>"><span class="seat-num"><%=seat%></span><% if(tk){ %><span class="lock-icon">&#128274;</span><% } %></button>
  <% seat++; } if(c==1){ %><span class="aisle"></span><% } } %></div><% } %></div></div>
<form method="post" action="${pageContext.request.contextPath}/booking/create">
  <input type="hidden" name="busId" value="<%=b.get("id")%>"><input type="hidden" name="date" value="${date}">
  <input type="text" id="seats" name="seats" placeholder="Selected seats (click to select)" readonly required>
  <button type="submit">Proceed to Checkout</button>
</form>
<% if (request.getParameter("msg") != null) { %><p class="msg"><%=request.getParameter("msg")%></p><% } %>
<%@ include file="partials/footer.jsp" %>
<%-- Seat grid: 4 seats per row with aisle after column 2; taken seats disabled server-side from BookingDao. --%>
<%-- pickSeat() in app.js maintains hidden "seats" field; POST /booking/create validates again on server. --%>
<%-- total_seats from bus drives row count via ceil(total/4). --%>