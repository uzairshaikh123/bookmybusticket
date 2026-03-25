package com.bookmybus.dao;

import com.bookmybus.util.DB;
import java.sql.*;
import java.util.Map;
import java.util.HashMap;

/** User registration, login lookup, profile helpers, admin user maintenance, and cascading delete of bookings. */
public class UserDao {
  public static boolean register(String n, String e, String p, String ph) {
    String q = "INSERT INTO users(name,email,password_hash,phone) VALUES(?,?,?,?)";
    try (Connection c = DB.get(); PreparedStatement s = c.prepareStatement(q)) {
      s.setString(1, n); s.setString(2, e); s.setString(3, p); s.setString(4, ph); return s.executeUpdate() == 1;
    } catch (Exception ex) { return false; }
  }
  public static Integer login(String e, String p) {
    String q = "SELECT id FROM users WHERE email=? AND password_hash=?";
    try (Connection c = DB.get(); PreparedStatement s = c.prepareStatement(q)) {
      s.setString(1, e); s.setString(2, p); ResultSet r = s.executeQuery(); return r.next() ? r.getInt(1) : null;
    } catch (Exception ex) { return null; }
  }
  public static String name(int id) {
    try (Connection c = DB.get(); PreparedStatement s = c.prepareStatement("SELECT name FROM users WHERE id=?")) {
      s.setInt(1, id); ResultSet r = s.executeQuery(); return r.next() ? r.getString(1) : "User";
    } catch (Exception ex) { return "User"; }
  }
  public static String email(int id) {
    try (Connection c = DB.get(); PreparedStatement s = c.prepareStatement("SELECT email FROM users WHERE id=?")) {
      s.setInt(1, id); ResultSet r = s.executeQuery(); return r.next() ? r.getString(1) : "demo@example.com";
    } catch (Exception ex) { return "demo@example.com"; }
  }
  public static Map<String, String> getById(int id) {
    try (Connection c = DB.get(); PreparedStatement s = c.prepareStatement("SELECT id,name,email,phone FROM users WHERE id=?")) {
      s.setInt(1, id); ResultSet r = s.executeQuery();
      if (!r.next()) return null;
      Map<String, String> m = new HashMap<>();
      m.put("id", "" + r.getInt(1)); m.put("name", r.getString(2)); m.put("email", r.getString(3)); m.put("phone", r.getString(4));
      return m;
    } catch (Exception e) { return null; }
  }
  public static boolean update(int id, String name, String email, String phone) {
    try (Connection c = DB.get(); PreparedStatement s = c.prepareStatement("UPDATE users SET name=?,email=?,phone=? WHERE id=?")) {
      s.setString(1, name); s.setString(2, email); s.setString(3, phone); s.setInt(4, id);
      return s.executeUpdate() == 1;
    } catch (Exception e) { return false; }
  }
  /** Deletes dependent booking_seats, payments, bookings, then user (order avoids FK issues if added later). */
  public static boolean delete(int id) {
    try (Connection c = DB.get()) {
      try (PreparedStatement s = c.prepareStatement("DELETE bs FROM booking_seats bs JOIN bookings b ON bs.booking_id=b.id WHERE b.user_id=?")) { s.setInt(1, id); s.executeUpdate(); }
      try (PreparedStatement s = c.prepareStatement("DELETE p FROM payments p JOIN bookings b ON p.booking_id=b.id WHERE b.user_id=?")) { s.setInt(1, id); s.executeUpdate(); }
      try (PreparedStatement s = c.prepareStatement("DELETE FROM bookings WHERE user_id=?")) { s.setInt(1, id); s.executeUpdate(); }
      try (PreparedStatement s = c.prepareStatement("DELETE FROM users WHERE id=?")) { s.setInt(1, id); return s.executeUpdate() == 1; }
    } catch (Exception e) { return false; }
  }
}

/*
 * Passenger persistence: unique email enforced by DB; password_hash compared after servlet-side hashing.
 * delete() cleans related reservation rows so admin removal does not orphan seat or payment records.
 */
