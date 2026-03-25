package com.bookmybus.controller;

import com.bookmybus.dao.*;
import com.bookmybus.util.PendingCheckoutStore;
import jakarta.servlet.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import java.io.IOException;
import java.util.*;

/** PayU return URL handler: validates status, loads pending checkout, creates booking + payment row, redirects. */
@Controller
@RequestMapping("/payment")
public class PaymentCallbackController {
  @GetMapping("/callback")
  public void callbackGet(HttpServletRequest req, HttpServletResponse res) throws IOException { doCallback(req, res); }
  @PostMapping("/callback")
  public void callbackPost(HttpServletRequest req, HttpServletResponse res) throws IOException { doCallback(req, res); }
  private void doCallback(HttpServletRequest req, HttpServletResponse res) throws IOException {
    String token = req.getParameter("udf1");
    String txnId = req.getParameter("txnid");
    String status = Optional.ofNullable(req.getParameter("status")).orElse("failure");
    if ("failed".equalsIgnoreCase(status)) status = "failure";
    boolean success = "success".equalsIgnoreCase(status);
    Map<String, Object> pending = null;
    if (success) {
      // Memory first (same node); DB fallback if process restarted between checkout and callback.
      pending = PendingCheckoutStore.getAndRemove(token, txnId);
      if (pending == null) pending = PendingCheckoutDao.getAndRemove(token, txnId);
    }
    if (success && pending != null) {
      int uid = (int) pending.get("userId");
      int busId = (int) pending.get("busId"); String date = (String) pending.get("date");
      List<Integer> seats = (List<Integer>) pending.get("seats"); double amt = (double) pending.get("amt");
      Integer bid = BookingDao.create(uid, busId, date, seats, amt, "CONFIRMED");
      if (bid != null) {
        String txn = Optional.ofNullable(txnId).orElse("TXN" + bid);
        PaymentDao.save(bid, txn, amt, "success");
      }
      // PayU may not return the browser session cookie reliably; one-shot token rehydrates user session.
      String sessionToken = PendingCheckoutStore.putSessionToken(uid);
      String ctx = req.getContextPath();
      res.sendRedirect(ctx + "/session-restore?token=" + sessionToken + "&redirect=" + java.net.URLEncoder.encode("/my-bookings?toast=success", "UTF-8"));
      return;
    }
    String ctx = req.getContextPath();
    if (success) res.sendRedirect(ctx + "/my-bookings?toast=success");
    else res.sendRedirect(ctx + "/?toast=failure");
  }
}

/*
 * Accepts GET/POST from PayU sandbox with txnid, udf1 (checkout token), and status.
 * On success creates CONFIRMED booking and payment; failure redirects home with toast.
 */
