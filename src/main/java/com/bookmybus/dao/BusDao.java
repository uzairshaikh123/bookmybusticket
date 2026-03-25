package com.bookmybus.dao;

import com.bookmybus.util.DB;
import java.sql.*;
import java.util.*;

/** Public bus search (with route join), single-bus detail, admin list/save/update/delete entry points. */
public class BusDao {
  public static List<Map<String, String>> list(String f, String t) {
    List<Map<String, String>> o = new ArrayList<>(); String q = "SELECT b.id,b.bus_name,r.source_city,r.destination_city,b.departure_time,b.arrival_time,b.departure_date,b.arrival_date,b.total_seats,b.fare,b.route_id FROM buses b LEFT JOIN routes r ON b.route_id=r.id WHERE (?='' OR r.source_city=?) AND (?='' OR r.destination_city=?) AND (b.departure_date IS NULL OR b.departure_date >= CURDATE()) ORDER BY b.departure_date,b.id";
    try (Connection c = DB.get(); PreparedStatement s = c.prepareStatement(q)) {
      s.setString(1, f); s.setString(2, f); s.setString(3, t); s.setString(4, t); ResultSet r = s.executeQuery();
      while (r.next()) { Map<String, String> m = new HashMap<>(); m.put("id", "" + r.getInt("id")); m.put("name", r.getString("bus_name")); m.put("from", r.getString("source_city")); m.put("to", r.getString("destination_city")); m.put("dep_time", r.getString("departure_time")); m.put("arr_time", r.getString("arrival_time")); m.put("dep_date", "" + r.getDate("departure_date")); m.put("arr_date", "" + r.getDate("arrival_date")); m.put("seats", "" + r.getInt("total_seats")); m.put("fare", r.getString("fare")); m.put("route_id", "" + r.getInt("route_id")); o.add(m); }
    } catch (Exception e) {
      // Legacy schema without routes join: fall back to denormalized source/destination on buses row.
      String q2 = "SELECT id,bus_name,source_city,destination_city,departure_time,departure_date,total_seats,fare FROM buses WHERE departure_date IS NULL OR departure_date >= CURDATE() ORDER BY departure_date,id";
      try (Connection c = DB.get(); PreparedStatement s = c.prepareStatement(q2)) { ResultSet r = s.executeQuery(); while (r.next()) { Map<String, String> m = new HashMap<>(); m.put("id", "" + r.getInt(1)); m.put("name", r.getString(2)); m.put("from", r.getString(3)); m.put("to", r.getString(4)); m.put("dep_time", r.getString(5)); m.put("arr_time", "-"); m.put("dep_date", "" + r.getDate(6)); m.put("arr_date", ""); m.put("seats", "" + r.getInt(7)); m.put("fare", r.getString(8)); m.put("route_id", "0"); o.add(m); } } catch (Exception ignored) {}
    }
    return o;
  }
  public static Map<String, String> byId(int id) {
    try (Connection c = DB.get(); PreparedStatement s = c.prepareStatement("SELECT b.id,b.bus_name,r.source_city,r.destination_city,b.departure_time,b.arrival_time,b.departure_date,b.arrival_date,b.total_seats,b.fare,b.route_id FROM buses b LEFT JOIN routes r ON b.route_id=r.id WHERE b.id=?")) {
      s.setInt(1, id); ResultSet r = s.executeQuery(); if (!r.next()) return null; Map<String, String> m = new HashMap<>();
      m.put("id", "" + r.getInt("id")); m.put("name", r.getString("bus_name")); m.put("from", r.getString("source_city")); m.put("to", r.getString("destination_city")); m.put("dep_time", r.getString("departure_time")); m.put("arr_time", r.getString("arrival_time")); m.put("dep_date", "" + r.getDate("departure_date")); m.put("arr_date", "" + r.getDate("arrival_date")); m.put("seats", "" + r.getInt("total_seats")); m.put("fare", r.getString("fare")); m.put("route_id", "" + r.getInt("route_id")); return m;
    } catch (Exception e) { return null; }
  }
  public static boolean save(String n, String routeId, String dd, String dt, String ad, String at, String s, String fr) {
    return BusSaveHelper.save(n, routeId, dd, dt, ad, at, s, fr);
  }
  public static boolean update(int id, String n, String routeId, String dd, String dt, String ad, String at, String s, String fr) {
    return BusSaveHelper.update(id, n, routeId, dd, dt, ad, at, s, fr);
  }
  public static List<Map<String, String>> listAll() {
    List<Map<String, String>> o = new ArrayList<>();
    String q = "SELECT b.id,b.bus_name,r.source_city,r.destination_city,b.departure_time,b.arrival_time,b.departure_date,b.arrival_date,b.total_seats,b.fare,b.route_id FROM buses b LEFT JOIN routes r ON b.route_id=r.id ORDER BY b.departure_date DESC,b.id DESC";
    try (Connection c = DB.get(); PreparedStatement s = c.prepareStatement(q)) {
      ResultSet r = s.executeQuery();
      while (r.next()) { Map<String, String> m = new HashMap<>(); m.put("id", "" + r.getInt("id")); m.put("name", r.getString("bus_name")); m.put("from", r.getString("source_city")); m.put("to", r.getString("destination_city")); m.put("dep_time", r.getString("departure_time")); m.put("arr_time", r.getString("arrival_time")); m.put("dep_date", "" + r.getDate("departure_date")); m.put("arr_date", "" + r.getDate("arrival_date")); m.put("seats", "" + r.getInt("total_seats")); m.put("fare", r.getString("fare")); m.put("route_id", "" + r.getInt("route_id")); o.add(m); }
    } catch (Exception e) { return o; }
    return o;
  }
  public static void delete(int id) { try (Connection c = DB.get(); PreparedStatement s = c.prepareStatement("DELETE FROM buses WHERE id=?")) { s.setInt(1, id); s.executeUpdate(); } catch (Exception ignored) {} }
}

/*
 * list() filters by optional from/to against joined routes and hides past departure_date rows.
 * save/update delegate to BusSaveHelper to keep route-derived cities consistent with route_id.
 */
