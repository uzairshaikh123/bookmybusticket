package com.bookmybus.servlet;

import com.bookmybus.dao.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.time.LocalDate;
import java.util.*;

/** Seat map, POST to create pending checkout in session, and my-bookings list for logged-in user. */
@WebServlet({"/booking/seats", "/booking/create", "/my-bookings"})
public class BookingServlet extends HttpServlet {
  protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException, jakarta.servlet.ServletException {
    if (req.getServletPath().equals("/my-bookings")) { req.setAttribute("rows", BookingDao.byUser((int) req.getSession().getAttribute("userId"))); req.getRequestDispatcher("/WEB-INF/jsp/bookings.jsp").forward(req, res); return; }
    int busId = Integer.parseInt(req.getParameter("busId")); String date = req.getParameter("date");
    if (isPastDate(date)) { res.sendRedirect(req.getContextPath() + "/?msg=Past+date+not+available+for+booking"); return; }
    req.setAttribute("bus", BusDao.byId(busId)); req.setAttribute("date", date); req.setAttribute("taken", BookingDao.takenSeats(busId, date));
    req.getRequestDispatcher("/WEB-INF/jsp/seats.jsp").forward(req, res);
  }
  protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
    int busId = Integer.parseInt(req.getParameter("busId")); String date = req.getParameter("date");
    if (isPastDate(date)) { res.sendRedirect(req.getContextPath() + "/?msg=Past+date+not+available+for+booking"); return; }
    List<Integer> seats = parse(req.getParameter("seats")); Map<String, String> bus = BusDao.byId(busId);
    if (bus == null || seats.isEmpty()) { res.sendRedirect(req.getContextPath() + "/booking/seats?busId=" + busId + "&date=" + date + "&msg=Invalid selection"); return; }
    double amt = Double.parseDouble(bus.get("fare")) * seats.size();
    List<Integer> taken = BookingDao.takenSeats(busId, date);
    // Server-side race reduction: re-check taken seats before storing session checkout (DB unique still applies).
    for (int s : seats) if (taken.contains(s)) { res.sendRedirect(req.getContextPath() + "/booking/seats?busId=" + busId + "&date=" + date + "&msg=Seat not available"); return; }
    Map<String, Object> pending = new HashMap<>(); pending.put("busId", busId); pending.put("date", date); pending.put("seats", seats); pending.put("amt", amt); pending.put("bus", bus);
    req.getSession().setAttribute("pendingCheckout", pending);
    res.sendRedirect(req.getContextPath() + "/checkout");
  }
  private List<Integer> parse(String s) { List<Integer> l = new ArrayList<>(); if (s == null) return l; for (String p : s.split(",")) if (!p.isBlank()) l.add(Integer.parseInt(p.trim())); return l; }
  private boolean isPastDate(String date) {
    if (date == null || date.isBlank()) return true;
    try { return LocalDate.parse(date.substring(0, Math.min(10, date.length()))).isBefore(LocalDate.now()); } catch (Exception e) { return true; }
  }
}

/*
 * Booking flow servlet: GET seats with taken list; POST validates fare and seats then redirects to /checkout.
 * UserFilter protects these paths; past or malformed dates are rejected with redirect message.
 */
