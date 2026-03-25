package com.bookmybus.servlet;

import com.bookmybus.dao.BookingDao;
import com.bookmybus.util.PdfUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Map;

/** PDF download or HTML ticket view for a booking that belongs to the session user and is CONFIRMED. */
@WebServlet("/ticket")
public class TicketServlet extends HttpServlet {
  protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException, jakarta.servlet.ServletException {
    Object uidObj = req.getSession().getAttribute("userId");
    if (uidObj == null) { res.sendRedirect(req.getContextPath() + "/login?msg=Please+login"); return; }
    int uid = (int) uidObj;
    String idParam = req.getParameter("id");
    if (idParam == null || idParam.isBlank()) { res.sendError(400, "Missing booking id"); return; }
    int id; try { id = Integer.parseInt(idParam); } catch (NumberFormatException e) { res.sendError(400, "Invalid id"); return; }
    Map<String, String> row = BookingDao.getForUser(id, uid);
    if (row == null || !"CONFIRMED".equals(row.get("status"))) { res.sendError(403, "Ticket not found"); return; }
    row.put("name", (String) req.getSession().getAttribute("userName"));
    if ("1".equals(req.getParameter("view"))) {
      req.setAttribute("ticket", row);
      req.getRequestDispatcher("/WEB-INF/jsp/ticket-view.jsp").forward(req, res);
      return;
    }
    PdfUtil.ticket(res, row);
  }
}

/*
 * Security: booking id must match BookingDao.getForUser(uid); non-confirmed or foreign ids get 403/400.
 * view=1 forwards to ticket-view.jsp; default streams application/pdf attachment.
 */
