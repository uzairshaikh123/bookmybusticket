<%@ page import="java.util.*" %><%@ include file="partials/header.jsp" %>
<% Map<String,String> b=(Map<String,String>)request.getAttribute("booking"); Map<String,String> p=(Map<String,String>)request.getAttribute("payu"); %>
<h2>Checkout</h2>
<p>Seats: <%=b.get("seats")%> | Amount: &#8377;<%=b.get("amt")%></p>
<form method="post" action="<%=p.get("action")%>">
  <% for (Map.Entry<String,String> e : p.entrySet()) { if (!"action".equals(e.getKey())) { %>
  <input type="hidden" name="<%=e.getKey()%>" value="<%=e.getValue()%>">
  <% }} %>
  <button>Pay with PayU Sandbox</button>
</form>
<% if ("failure".equals(request.getParameter("toast"))) { %><p class="msg toast-failure">Payment failed. Please try again.</p><% } %>
<%@ include file="partials/footer.jsp" %>
<%-- Checkout: auto-generated hidden fields from payu map (except action URL) for PayU browser POST. --%>
<%-- booking attribute is a lightweight summary; real txn/token built in CheckoutController. --%>
<%-- User must be logged in (UserFilter) and have pendingCheckout in session to reach this page. --%>