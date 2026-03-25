package com.bookmybus.servlet;

import com.bookmybus.dao.*;
import com.bookmybus.util.HashUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

/** Unified auth endpoints: JSP forwards on GET; POST handles register, user login, admin login, logout. */
@WebServlet({"/login", "/register", "/admin-login", "/auth"})
public class AuthServlet extends HttpServlet {
  protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException, jakarta.servlet.ServletException {
    String p = req.getServletPath();
    if ("/register".equals(p)) req.getRequestDispatcher("/WEB-INF/jsp/register.jsp").forward(req, res);
    else if ("/admin-login".equals(p)) req.getRequestDispatcher("/WEB-INF/jsp/admin-login.jsp").forward(req, res);
    else req.getRequestDispatcher("/WEB-INF/jsp/auth.jsp").forward(req, res);
  }
  protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
    String a = req.getParameter("action"); HttpSession s = req.getSession();
    if ("register".equals(a)) {
      boolean ok = UserDao.register(req.getParameter("name"), req.getParameter("email"), HashUtil.sha256(req.getParameter("password")), req.getParameter("phone"));
      res.sendRedirect(req.getContextPath() + (ok ? "/login?msg=Registered!+Please+login" : "/register?msg=Registration+failed")); return;
    }
    if ("login".equals(a)) {
      Integer id = UserDao.login(req.getParameter("email"), HashUtil.sha256(req.getParameter("password")));
      if (id != null) { s.setAttribute("userId", id); s.setAttribute("userName", UserDao.name(id)); res.sendRedirect(req.getContextPath() + "/"); }
      else { res.sendRedirect(req.getContextPath() + "/login?msg=Invalid+credentials"); } return;
    }
    if ("admin".equals(a)) {
      boolean ok = AdminDao.login(req.getParameter("username"), HashUtil.sha256(req.getParameter("password")));
      if (ok) { s.setAttribute("admin", true); res.sendRedirect(req.getContextPath() + "/admin"); }
      else res.sendRedirect(req.getContextPath() + "/admin-login?msg=Invalid+admin+credentials"); return;
    }
    if ("logout".equals(a)) { s.invalidate(); }
    res.sendRedirect(req.getContextPath() + "/");
  }
}

/*
 * Passwords are hashed with HashUtil before UserDao/AdminDao; session stores userId/userName or admin flag.
 * Redirect URLs use query msg for JSP flash-style feedback on success or failure.
 */
