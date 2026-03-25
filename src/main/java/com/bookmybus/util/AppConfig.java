package com.bookmybus.util;

import java.io.InputStream;
import java.util.Properties;

/** Loads classpath app.properties once; env() prefers OS environment for secrets and deployment overrides. */
public class AppConfig {
  private static final Properties P = new Properties();
  static {
    try (InputStream is = AppConfig.class.getClassLoader().getResourceAsStream("app.properties")) {
      if (is == null) throw new RuntimeException("app.properties missing");
      P.load(is);
    } catch (Exception e) { throw new RuntimeException(e); }
  }
  public static String get(String key) { return P.getProperty(key); }
  /** Resolution order: ENV_VAR → app.properties key → hardcoded fallback (safe defaults for local dev). */
  public static String env(String envKey, String propKey, String fallback) {
    String v = System.getenv(envKey); if (v != null && !v.isBlank()) return v;
    v = P.getProperty(propKey); return (v != null && !v.isBlank()) ? v : fallback;
  }
}

/*
 * Application configuration bridge: static properties from app.properties plus environment overrides.
 * Used for DB credentials, PayU keys, and public base URL without hardcoding in business logic.
 */
