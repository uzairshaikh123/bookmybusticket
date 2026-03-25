package com.bookmybus.dao;

import com.bookmybus.util.DB;
import java.sql.*;

/** Minimal admin authentication: username + password_hash match against admins table. */
public class AdminDao {
  public static boolean login(String u, String p) {
    String q = "SELECT id FROM admins WHERE username=? AND password_hash=?";
    try (Connection c = DB.get(); PreparedStatement s = c.prepareStatement(q)) {
      s.setString(1, u); s.setString(2, p); ResultSet r = s.executeQuery(); return r.next();
    } catch (Exception e) { return false; }
  }
}

/*
 * Used by AuthServlet admin POST; returns boolean only (no admin id stored in session today).
 * Hashing matches UserDao pattern via HashUtil.sha256 in the servlet layer.
 */
