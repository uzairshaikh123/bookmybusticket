package com.bookmybus.dao;

import com.bookmybus.util.DB;
import java.sql.*;
import java.util.*;

/** Read-only aggregates for admin dashboard: registered users and all bookings with joins. */
public class AdminDataDao {
  public static List<Map<String, String>> users() {
    List<Map<String, String>> o = new ArrayList<>();
    try (Connection c = DB.get(); PreparedStatement s = c.prepareStatement("SELECT id,name,email,phone FROM users ORDER BY id DESC")) {
      ResultSet r = s.executeQuery(); while (r.next()) { Map<String, String> m = new HashMap<>(); m.put("id", "" + r.getInt(1)); m.put("name", r.getString(2)); m.put("email", r.getString(3)); m.put("phone", r.getString(4)); o.add(m); }
    } catch (Exception ignored) {}
    return o;
  }
  public static List<Map<String, String>> bookings() {
    List<Map<String, String>> o = new ArrayList<>();
    String q = "SELECT b.id,u.name,bs.bus_name,b.journey_date,b.total_amount,b.status FROM bookings b JOIN users u ON b.user_id=u.id JOIN buses bs ON b.bus_id=bs.id ORDER BY b.id DESC";
    try (Connection c = DB.get(); PreparedStatement s = c.prepareStatement(q)) {
      ResultSet r = s.executeQuery(); while (r.next()) { Map<String, String> m = new HashMap<>(); m.put("id", "" + r.getInt(1)); m.put("user", r.getString(2)); m.put("bus", r.getString(3)); m.put("date", r.getString(4)); m.put("amt", r.getString(5)); m.put("status", r.getString(6)); o.add(m); }
    } catch (Exception ignored) {}
    return o;
  }
}

/*
 * bookings() joins users and buses for readable admin table columns (user name, bus name, amounts).
 * Empty lists on SQL errors keep JSP loops safe when the DB is temporarily unavailable.
 */
