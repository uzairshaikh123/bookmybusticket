package com.bookmybus.controller;

import com.bookmybus.dao.UserDao;
import com.bookmybus.util.PendingCheckoutStore;
import jakarta.servlet.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import java.io.IOException;

/** One-shot token → session userId/name after external payment redirect (see PaymentCallbackController). */
@Controller
public class SessionRestoreController {
  @GetMapping("/session-restore")
  public void restore(HttpServletRequest req, HttpServletResponse res) throws IOException {
    String token = req.getParameter("token");
    Integer uid = PendingCheckoutStore.consumeSessionToken(token);
    String redirect = req.getParameter("redirect");
    if (uid != null) {
      HttpSession s = req.getSession(true);
      s.setAttribute("userId", uid);
      s.setAttribute("userName", UserDao.name(uid));
    }
    String target = (redirect != null && !redirect.isBlank()) ? redirect : "/";
    res.sendRedirect(req.getContextPath() + target);
  }
}

/*
 * GET /session-restore consumes PendingCheckoutStore session token and optional redirect path.
 * Prevents users from landing logged-out after PayU despite a successful server-side booking.
 */
