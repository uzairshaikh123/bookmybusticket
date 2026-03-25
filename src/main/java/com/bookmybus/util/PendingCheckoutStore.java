package com.bookmybus.util;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory pending checkout and short-lived session-restore tokens (survives PayU redirect if same JVM).
 * DB mirror: {@link com.bookmybus.dao.PendingCheckoutDao} for multi-instance or cold restarts.
 */
public class PendingCheckoutStore {
  private static final Map<String, Map<String, Object>> BY_TOKEN = new ConcurrentHashMap<>();
  private static final Map<String, String> TXN_TO_TOKEN = new ConcurrentHashMap<>();
  public static String put(int userId, int busId, String date, List<Integer> seats, double amt, String txnId) {
    String token = UUID.randomUUID().toString().replace("-", "").substring(0, 20);
    Map<String, Object> m = new HashMap<>();
    m.put("userId", userId); m.put("busId", busId); m.put("date", date);
    m.put("seats", new ArrayList<>(seats)); m.put("amt", amt);
    BY_TOKEN.put(token, m);
    if (txnId != null && !txnId.isBlank()) TXN_TO_TOKEN.put(txnId, token);
    return token;
  }
  /** Consumes pending checkout once: prefer udf1 token; else resolve via txnid mapping (PayU may vary params). */
  public static Map<String, Object> getAndRemove(String token, String txnId) {
    if (token != null && !token.isBlank()) {
      Map<String, Object> d = BY_TOKEN.remove(token);
      if (txnId != null) TXN_TO_TOKEN.remove(txnId);
      return d;
    }
    if (txnId != null) {
      String t = TXN_TO_TOKEN.remove(txnId);
      return t != null ? BY_TOKEN.remove(t) : null;
    }
    return null;
  }
  public static String putSessionToken(int userId) {
    String t = UUID.randomUUID().toString().replace("-", "");
    SESSION_TOKENS.put(t, userId);
    return t;
  }
  public static Integer consumeSessionToken(String t) {
    return t != null ? SESSION_TOKENS.remove(t) : null;
  }
  private static final Map<String, Integer> SESSION_TOKENS = new ConcurrentHashMap<>();
}

/*
 * ConcurrentHashMap-backed store for pre-payment cart state and one-shot post-payment session restore.
 * PayU returns in a new request; session-restore token re-binds userId after booking commit.
 */
