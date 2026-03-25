package com.bookmybus.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;

/** Guards user-only URLs: requires session userId (login); otherwise redirects to login with message. */
@WebFilter(urlPatterns = {"/booking/*", "/my-bookings", "/checkout", "/ticket"})
public class UserFilter implements Filter {
  public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) throws IOException, ServletException {
    HttpServletRequest r = (HttpServletRequest) req; HttpServletResponse p = (HttpServletResponse) res;
    if (r.getSession().getAttribute("userId") == null) { p.sendRedirect(r.getContextPath() + "/login?msg=Please+login"); return; }
    chain.doFilter(req, res);
  }
}

/*
 * Servlet filter for authenticated passenger flows: seat selection, checkout, bookings list, ticket PDF.
 * Complements Spring Security-free setup by centralizing session checks on sensitive paths.
 */
