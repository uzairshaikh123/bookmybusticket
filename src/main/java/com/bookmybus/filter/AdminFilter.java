package com.bookmybus.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;

/** Ensures only sessions with admin flag (set after AdminDao.login) can hit /admin servlet. */
@WebFilter(urlPatterns = {"/admin"})
public class AdminFilter implements Filter {
  public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) throws IOException, ServletException {
    HttpServletRequest r = (HttpServletRequest) req; HttpServletResponse p = (HttpServletResponse) res;
    if (!Boolean.TRUE.equals(r.getSession().getAttribute("admin"))) { p.sendRedirect(r.getContextPath() + "/admin-login?msg=Admin+login+required"); return; }
    chain.doFilter(req, res);
  }
}

/*
 * Lightweight admin gate before AdminServlet: Boolean session attribute "admin" must be true.
 * Unauthenticated users are sent to admin-login with a query message for the JSP.
 */
