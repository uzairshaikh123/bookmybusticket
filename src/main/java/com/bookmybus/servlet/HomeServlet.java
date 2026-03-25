package com.bookmybus.servlet;

import com.bookmybus.dao.BusDao;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

/** Legacy servlet home: forwards to home.jsp with bus list (Spring HomeController may also serve / in some setups). */
@WebServlet("/")
public class HomeServlet extends HttpServlet {
  protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException, jakarta.servlet.ServletException {
    String from = n(req.getParameter("from")), to = n(req.getParameter("to"));
    req.setAttribute("from", from); req.setAttribute("to", to);
    req.setAttribute("buses", BusDao.list(from, to));
    req.getRequestDispatcher("/WEB-INF/jsp/home.jsp").forward(req, res);
  }
  private String n(String s) { return s == null ? "" : s.trim(); }
}

/*
 * Populates request attributes from/to search params and delegates rendering to WEB-INF/jsp/home.jsp.
 * Empty from/to means list all upcoming buses per BusDao.list semantics.
 */
