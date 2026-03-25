<%@ page import="java.util.*" %>
<%@ include file="partials/header.jsp" %>

<%
    // Get active tab (buses, routes, users, bookings)
    String tab = (String) request.getAttribute("tab");
%>

<h2>Admin Portal</h2>

<!-- Navigation Tabs -->
<p>
    <a href="?tab=buses">Buses</a> |
    <a href="?tab=routes">Routes</a> |
    <a href="?tab=users">Users</a> |
    <a href="?tab=bookings">Bookings</a>
</p>

<!-- Show success/error message -->
<% if (request.getAttribute("msg") != null) { %>
    <p class="msg"><%= request.getAttribute("msg") %></p>
<% } %>


<!-- ================= ROUTES SECTION ================= -->
<% if ("routes".equals(tab)) {

    // Check if editing a route
    Map<String, String> er = (Map<String, String>) request.getAttribute("editRoute");

    if (er != null) {
%>

<!-- Update Route Form -->
<form method="post" action="${pageContext.request.contextPath}/admin" class="grid">
    <input type="hidden" name="action" value="updateRoute">
    <input type="hidden" name="route_id" value="<%= er.get("id") %>">

    <input name="source_city" placeholder="Source city" value="<%= er.get("from") %>" required>
    <input name="destination_city" placeholder="Destination city" value="<%= er.get("to") %>" required>

    <button>Update Route</button>
    <a href="?tab=routes">Cancel</a>
</form>

<% } else { %>

<!-- Create Route Form -->
<form method="post" action="${pageContext.request.contextPath}/admin" class="grid">
    <input type="hidden" name="action" value="saveRoute">

    <input name="source_city" placeholder="Source city" required>
    <input name="destination_city" placeholder="Destination city" required>

    <button>Save Route</button>
</form>

<% } %>

<!-- Routes Table -->
<table>
    <tr>
        <th>ID</th><th>From</th><th>To</th><th>Edit</th><th>Delete</th>
    </tr>

    <% for (Map<String, String> r : (List<Map<String, String>>) request.getAttribute("routes")) { %>
    <tr>
        <td><%= r.get("id") %></td>
        <td><%= r.get("from") %></td>
        <td><%= r.get("to") %></td>
        <td><a href="?tab=routes&editRoute=<%= r.get("id") %>">Edit</a></td>
        <td>
            <a href="?tab=routes&deleteRoute=<%= r.get("id") %>"
               onclick="return confirm('Delete this route?')">
               Delete
            </a>
        </td>
    </tr>
    <% } %>
</table>


<!-- ================= USERS SECTION ================= -->
<% } else if ("users".equals(tab)) {

    Map<String, String> eu = (Map<String, String>) request.getAttribute("editUser");

    if (eu != null) {
%>

<!-- Update User Form -->
<form method="post" action="${pageContext.request.contextPath}/admin" class="grid">
    <input type="hidden" name="action" value="updateUser">
    <input type="hidden" name="user_id" value="<%= eu.get("id") %>">

    <input name="name" placeholder="Name" value="<%= eu.get("name") %>" required>
    <input name="email" type="email" placeholder="Email" value="<%= eu.get("email") %>" required>
    <input name="phone" placeholder="Phone" value="<%= eu.get("phone") %>" required>

    <button>Update User</button>
    <a href="?tab=users">Cancel</a>
</form>

<% } %>

<!-- Users Table -->
<table>
    <tr>
        <th>ID</th><th>Name</th><th>Email</th><th>Phone</th><th>Edit</th><th>Delete</th>
    </tr>

    <% for (Map<String, String> u : (List<Map<String, String>>) request.getAttribute("users")) { %>
    <tr>
        <td><%= u.get("id") %></td>
        <td><%= u.get("name") %></td>
        <td><%= u.get("email") %></td>
        <td><%= u.get("phone") %></td>
        <td><a href="?tab=users&editUser=<%= u.get("id") %>">Edit</a></td>
        <td>
            <a href="?tab=users&deleteUser=<%= u.get("id") %>"
               onclick="return confirm('Delete user and their bookings?')">
               Delete
            </a>
        </td>
    </tr>
    <% } %>
</table>


<!-- ================= BOOKINGS SECTION ================= -->
<% } else if ("bookings".equals(tab)) { %>

<table>
    <tr>
        <th>ID</th><th>User</th><th>Bus</th><th>Date</th><th>Amount</th><th>Status</th>
    </tr>

    <% for (Map<String, String> b : (List<Map<String, String>>) request.getAttribute("bookings")) { %>
    <tr>
        <td><%= b.get("id") %></td>
        <td><%= b.get("user") %></td>
        <td><%= b.get("bus") %></td>
        <td><%= b.get("date") %></td>
        <td><%= b.get("amt") %></td>
        <td><%= b.get("status") %></td>
    </tr>
    <% } %>
</table>


<!-- ================= BUSES SECTION (DEFAULT) ================= -->
<% } else {

    List<Map<String, String>> routesList =
        (List<Map<String, String>>) request.getAttribute("routes");

    boolean hasRoutes = routesList != null && !routesList.isEmpty();

    Map<String, String> eb = (Map<String, String>) request.getAttribute("editBus");

    if (eb != null) {
%>

<!-- Update Bus Form -->
<form method="post" action="${pageContext.request.contextPath}/admin" class="grid">
    <input type="hidden" name="action" value="updateBus">
    <input type="hidden" name="bus_id" value="<%= eb.get("id") %>">

    <input name="bus_name" list="busNames" value="<%= eb.get("name") %>" required>

    <!-- Bus Name Suggestions -->
    <datalist id="busNames">
        <% for (String n : (List<String>) request.getAttribute("busNames")) { %>
            <option value="<%= n %>">
        <% } %>
    </datalist>

    <!-- Route Dropdown -->
    <select name="route_id" required>
        <% for (Map<String, String> r : routesList) { %>
            <option value="<%= r.get("id") %>"
                <%= r.get("id").equals(eb.get("route_id")) ? "selected" : "" %>>
                <%= r.get("from") %> -> <%= r.get("to") %>
            </option>
        <% } %>
    </select>

    <!-- Timing + Details -->
    <input name="departure_date" type="date" value="<%= eb.get("dep_date") %>" required>
    <input name="departure_time" type="time" value="<%= eb.get("dep_time") %>" required>
    <input name="arrival_date" type="date" value="<%= eb.get("arr_date") %>" required>
    <input name="arrival_time" type="time" value="<%= eb.get("arr_time") %>" required>

    <input name="total_seats" type="number" min="1" value="<%= eb.get("seats") %>" required>
    <input name="fare" type="number" step="0.01" min="0" value="<%= eb.get("fare") %>" required>

    <button>Update Bus</button>
    <a href="?tab=buses">Cancel</a>
</form>

<% } else if (!hasRoutes) { %>

<p class="msg">Create a route first (Routes tab).</p>

<% } else { %>

<!-- Create Bus Form -->
<form method="post" action="${pageContext.request.contextPath}/admin" class="grid">
    <input type="hidden" name="action" value="saveBus">

    <input name="bus_name" list="busNames" placeholder="Bus name" required>

    <datalist id="busNames">
        <% for (String n : (List<String>) request.getAttribute("busNames")) { %>
            <option value="<%= n %>">
        <% } %>
    </datalist>

    <select name="route_id" required>
        <option value="">Select route</option>
        <% for (Map<String, String> r : routesList) { %>
            <option value="<%= r.get("id") %>">
                <%= r.get("from") %> -> <%= r.get("to") %>
            </option>
        <% } %>
    </select>

    <input name="departure_date" type="date" required>
    <input name="departure_time" type="time" required>
    <input name="arrival_date" type="date" required>
    <input name="arrival_time" type="time" required>

    <input name="total_seats" type="number" min="1" placeholder="Seats" required>
    <input name="fare" type="number" step="0.01" min="0" placeholder="Fare" required>

    <button>Save Bus</button>
</form>

<% } %>

<!-- Bus Table -->
<table>
    <tr>
        <th>ID</th><th>Name</th><th>Route</th><th>Departure</th>
        <th>Arrival</th><th>Seats</th><th>Fare</th><th>Edit</th><th>Delete</th>
    </tr>

    <% for (Map<String, String> b : (List<Map<String, String>>) request.getAttribute("buses")) { %>
    <tr>
        <td><%= b.get("id") %></td>
        <td><%= b.get("name") %></td>
        <td><%= b.get("from") %> -> <%= b.get("to") %></td>
        <td><%= b.get("dep_date") %> <%= b.get("dep_time") %></td>
        <td><%= b.get("arr_date") %> <%= b.get("arr_time") %></td>
        <td><%= b.get("seats") %></td>
        <td><%= b.get("fare") %></td>
        <td><a href="?tab=buses&editBus=<%= b.get("id") %>">Edit</a></td>
        <td>
            <a href="?tab=buses&deleteBus=<%= b.get("id") %>"
               onclick="return confirm('Delete this bus?')">
               Delete
            </a>
        </td>
    </tr>
    <% } %>
</table>

<% } %>

<%@ include file="partials/footer.jsp" %>
<%-- Admin tabbed CRUD: routes/users/bookings/buses driven by ?tab= and edit* query params from AdminServlet. --%>
<%-- Forms POST to /admin; GET delete links use confirm() to avoid accidental data loss. --%>
<%-- Bus section requires at least one route before create; datalist suggests names from BusMetaDao. --%>