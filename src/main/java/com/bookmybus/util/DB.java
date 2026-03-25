package com.bookmybus.util;

import java.sql.Connection;
import java.sql.DriverManager;

/** Thin JDBC helper: reads connection settings from AppConfig (env vars override classpath properties). */
public class DB {
  public static Connection get() {
    try {
      String url = AppConfig.env("DB_URL", "db.url", "jdbc:mysql://localhost:3306/bookmybusticket?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
      String user = AppConfig.env("DB_USERNAME", "db.user", "root");
      String pass = AppConfig.env("DB_PASSWORD", "db.password", "");
      return DriverManager.getConnection(
        url, user, pass
      );
    } catch (Exception e) { throw new RuntimeException(e); }
  }
}

/*
 * Central place to open MySQL connections using URL/user/password from configuration.
 * Failures wrap as RuntimeException so callers can fail fast or catch at servlet/controller layer.
 */
