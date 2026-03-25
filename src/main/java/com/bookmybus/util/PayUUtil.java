package com.bookmybus.util;

import java.util.HashMap;
import java.util.Map;

/** Builds PayU test/live form fields: surl/furl, productinfo, and SHA-512 hash per PayU pipe sequence. */
public class PayUUtil {
  public static Map<String, String> build(String txnId, String amt, String name, String email, String udf1) {
    String key = AppConfig.env("PAYU_KEY", "payu.key", "");
    String salt = AppConfig.env("PAYU_SALT", "payu.salt", "");
    String base = AppConfig.env("APP_BASE_URL", "app.baseUrl", "http://localhost:8081");
    String product = "BusTicket", surl = base + "/payment/callback?status=success", furl = base + "/payment/callback?status=failure";
    String u1 = udf1 != null ? udf1 : "", u2 = "", u3 = "", u4 = "", u5 = "";
    // Hash string order is fixed by PayU; udf1 carries our checkout token for callback correlation.
    String raw = key + "|" + txnId + "|" + amt + "|" + product + "|" + name + "|" + email + "|" + u1 + "|" + u2 + "|" + u3 + "|" + u4 + "|" + u5 + "||||||" + salt;
    Map<String, String> m = new HashMap<>();
    m.put("action", AppConfig.env("PAYU_URL", "payu.baseUrl", "https://test.payu.in/_payment")); m.put("key", key); m.put("txnid", txnId);
    m.put("amount", amt); m.put("productinfo", product); m.put("firstname", name); m.put("email", email);
    m.put("udf1", u1); m.put("surl", surl); m.put("furl", furl); m.put("hash", HashUtil.sha512(raw).toLowerCase());
    return m;
  }
}

/*
 * PayU sandbox/production redirect form preparation: key, txnid, amount, return URLs, and checksum.
 * udf1 is reused as opaque pending-checkout token so the gateway callback can finalize the booking.
 */
