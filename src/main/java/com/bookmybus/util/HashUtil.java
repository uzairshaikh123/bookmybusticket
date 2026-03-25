package com.bookmybus.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/** Password and payment-hash helpers using JVM MessageDigest (hex output for storage and PayU). */
public class HashUtil {
  public static String sha256(String v) {
    return hash(v, "SHA-256");
  }
  public static String sha512(String v) {
    return hash(v, "SHA-512");
  }
  private static String hash(String v, String algo) {
    try {
      MessageDigest md = MessageDigest.getInstance(algo);
      byte[] d = md.digest(v.getBytes(StandardCharsets.UTF_8));
      StringBuilder sb = new StringBuilder();
      for (byte b : d) sb.append(String.format("%02x", b));
      return sb.toString();
    } catch (Exception e) { throw new RuntimeException(e); }
  }
}

/*
 * SHA-256 for user/admin passwords; SHA-512 lowercase hex for PayU request hash per gateway rules.
 * Digest output is formatted as hex strings for VARCHAR columns and form posts.
 */
