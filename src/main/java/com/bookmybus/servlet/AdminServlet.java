package com.bookmybus.servlet;

import com.bookmybus.dao.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

/** CRUD UI backend for buses, routes, users; GET applies query-param deletes and edit prefill; POST saves. */
@WebServlet("/admin")
public class AdminServlet extends HttpServlet {
  protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException, jakarta.servlet.ServletException {
    if (req.getParameter("deleteBus") != null) BusDao.delete(Integer.parseInt(req.getParameter("deleteBus")));
    if (req.getParameter("deleteRoute") != null) RouteDao.delete(Integer.parseInt(req.getParameter("deleteRoute")));
    if (req.getParameter("deleteUser") != null) UserDao.delete(Integer.parseInt(req.getParameter("deleteUser")));
    req.setAttribute("msg", req.getParameter("msg"));
    String tab = req.getParameter("tab") == null ? "buses" : req.getParameter("tab"); req.setAttribute("tab", tab);
    String editRoute = req.getParameter("editRoute");
    if (editRoute != null) req.setAttribute("editRoute", RouteDao.getById(Integer.parseInt(editRoute)));
    String editUser = req.getParameter("editUser");
    if (editUser != null) req.setAttribute("editUser", UserDao.getById(Integer.parseInt(editUser)));
    String editBus = req.getParameter("editBus");
    if (editBus != null) req.setAttribute("editBus", BusDao.byId(Integer.parseInt(editBus)));
    req.setAttribute("busNames", BusMetaDao.names());
    req.setAttribute("routes", RouteDao.list()); req.setAttribute("users", AdminDataDao.users()); req.setAttribute("bookings", AdminDataDao.bookings());
    req.setAttribute("buses", BusDao.listAll());
    req.getRequestDispatcher("/WEB-INF/jsp/admin.jsp").forward(req, res);
  }
  protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
    try { req.setCharacterEncoding("UTF-8"); } catch (Exception ignored) {}
    String action = req.getParameter("action"); boolean ok = false; String tab = "buses";
    if ("saveRoute".equals(action) || "updateRoute".equals(action)) {
      String id = req.getParameter("route_id"); String from = req.getParameter("source_city"); String to = req.getParameter("destination_city");
      ok = from != null && !from.isBlank() && to != null && !to.isBlank() && RouteDao.save("updateRoute".equals(action) ? id : null, from.trim(), to.trim());
      tab = "routes";
    }
    if ("saveBus".equals(action) || "updateBus".equals(action)) {
      String bn = req.getParameter("bus_name"); String rid = req.getParameter("route_id"); String bid = req.getParameter("bus_id");
      if (bn != null && !bn.isBlank() && rid != null && !rid.isBlank()) {
        BusMetaDao.addName(bn);
        ok = "updateBus".equals(action) && bid != null ? BusDao.update(Integer.parseInt(bid), bn, rid, req.getParameter("departure_date"), req.getParameter("departure_time"), req.getParameter("arrival_date"), req.getParameter("arrival_time"), req.getParameter("total_seats"), req.getParameter("fare"))
            : BusDao.save(bn, rid, req.getParameter("departure_date"), req.getParameter("departure_time"), req.getParameter("arrival_date"), req.getParameter("arrival_time"), req.getParameter("total_seats"), req.getParameter("fare"));
      }
      tab = "buses";
    }
    if ("updateUser".equals(action)) {
      String uid = req.getParameter("user_id");
      ok = uid != null && UserDao.update(Integer.parseInt(uid), req.getParameter("name"), req.getParameter("email"), req.getParameter("phone"));
      tab = "users";
    }
    res.sendRedirect(req.getContextPath() + "/admin?tab=" + tab + "&msg=" + (ok ? "Saved" : "Save+failed"));
  }
}

/*
 * Admin-only CRUD (protected by AdminFilter): tabbed JSP reads attributes set here after each GET/POST.
 * Bus save/update delegates to BusDao/BusSaveHelper; routes and users use respective DAOs.
 */
