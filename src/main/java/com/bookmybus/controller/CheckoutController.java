package com.bookmybus.controller;

import com.bookmybus.dao.PendingCheckoutDao;
import com.bookmybus.dao.UserDao;
import com.bookmybus.util.PayUUtil;
import com.bookmybus.util.PendingCheckoutStore;
import jakarta.servlet.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.*;

/** Reads session pendingCheckout, registers PayU txn + persistence, exposes payu map to checkout.jsp. */
@Controller
@RequestMapping("/checkout")
public class CheckoutController {
  @GetMapping
  public String checkout(HttpServletRequest req, Model model) {
    Map<String, Object> pending = (Map<String, Object>) req.getSession().getAttribute("pendingCheckout");
    if (pending == null) return "redirect:/";
    int uid = (int) req.getSession().getAttribute("userId");
    int busId = (int) pending.get("busId"); String date = (String) pending.get("date");
    List<Integer> seats = (List<Integer>) pending.get("seats"); double amt = (double) pending.get("amt");
    String txn = "TXN" + System.currentTimeMillis();
    // Token in memory + DB so callback can recover after restart; txn links PayU post to our row.
    String token = PendingCheckoutStore.put(uid, busId, date, seats, amt, txn);
    String seatsStr = seats.stream().map(String::valueOf).reduce((a, b) -> a + "," + b).orElse("");
    PendingCheckoutDao.save(token, txn, uid, busId, date, seatsStr, amt);
    Map<String, String> bus = (Map<String, String>) pending.get("bus");
    Map<String, String> row = new HashMap<>();
    row.put("id", "pending"); row.put("seats", seatsStr); row.put("amt", String.format("%.2f", amt)); row.put("bus", bus.get("name"));
    model.addAttribute("booking", row);
    model.addAttribute("payu", PayUUtil.build(txn, row.get("amt"), (String) req.getSession().getAttribute("userName"), UserDao.email(uid), token));
    return "checkout";
  }
}

/*
 * GET /checkout builds hidden PayU form fields and a display booking summary for JSP auto-post or button.
 * Pending state is mirrored to PendingCheckoutDao for durability across JVM restarts.
 */
