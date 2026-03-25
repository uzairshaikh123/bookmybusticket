package com.bookmybus.dao;

import com.bookmybus.util.DB;
import java.sql.*;
import java.math.BigDecimal;

/** Normalizes bus INSERT/UPDATE: copies source/destination from routes, parses dates/seats/fare safely. */
public class BusSaveHelper {
  public static boolean update(int busId, String n, String routeId, String dd, String dt, String ad, String at, String s, String fr) {
    if (n == null || n.isBlank() || routeId == null || routeId.isBlank() || dd == null || dd.isBlank() || dt == null || dt.isBlank() || ad == null || ad.isBlank() || at == null || at.isBlank() || s == null || s.isBlank() || fr == null || fr.isBlank()) return false;
    // Accept comma as decimal separator from HTML number fields in some locales.
    String fareStr = fr.replace(',', '.');
    try (Connection c = DB.get()) {
      int rid = Integer.parseInt(routeId.trim());
      int seats = Integer.parseInt(s.trim());
      BigDecimal fare = new BigDecimal(fareStr.trim());
      java.sql.Date depDate = java.sql.Date.valueOf(dd.trim());
      java.sql.Date arrDate = java.sql.Date.valueOf(ad.trim());
      String src, dst;
      try (PreparedStatement r = c.prepareStatement("SELECT source_city,destination_city FROM routes WHERE id=?")) {
        r.setInt(1, rid);
        try (ResultSet rs = r.executeQuery()) {
          if (!rs.next()) return false;
          src = rs.getString(1);
          dst = rs.getString(2);
        }
      }
      String q = "UPDATE buses SET bus_name=?,route_id=?,source_city=?,destination_city=?,departure_date=?,departure_time=?,arrival_date=?,arrival_time=?,total_seats=?,fare=? WHERE id=?";
      try (PreparedStatement p = c.prepareStatement(q)) {
        p.setString(1, n.trim()); p.setInt(2, rid); p.setString(3, src); p.setString(4, dst);
        p.setDate(5, depDate); p.setString(6, dt.trim()); p.setDate(7, arrDate); p.setString(8, at.trim());
        p.setInt(9, seats); p.setBigDecimal(10, fare); p.setInt(11, busId);
        return p.executeUpdate() == 1;
      }
    } catch (Exception e) { return false; }
  }
  public static boolean save(String n, String routeId, String dd, String dt, String ad, String at, String s, String fr) {
    if (n == null || n.isBlank() || routeId == null || routeId.isBlank() || dd == null || dd.isBlank() || dt == null || dt.isBlank() || ad == null || ad.isBlank() || at == null || at.isBlank() || s == null || s.isBlank() || fr == null || fr.isBlank()) return false;
    String fareStr = fr.replace(',', '.');
    try (Connection c = DB.get()) {
      int rid = Integer.parseInt(routeId.trim());
      int seats = Integer.parseInt(s.trim());
      BigDecimal fare = new BigDecimal(fareStr.trim());
      java.sql.Date depDate = java.sql.Date.valueOf(dd.trim());
      java.sql.Date arrDate = java.sql.Date.valueOf(ad.trim());
      String src, dst;
      // Keep buses.source_city/destination in sync with canonical route row for list/join consistency.
      try (PreparedStatement r = c.prepareStatement("SELECT source_city,destination_city FROM routes WHERE id=?")) {
        r.setInt(1, rid);
        try (ResultSet rs = r.executeQuery()) {
          if (!rs.next()) return false;
          src = rs.getString(1);
          dst = rs.getString(2);
        }
      }
      String q = "INSERT INTO buses(bus_name,route_id,source_city,destination_city,departure_date,departure_time,arrival_date,arrival_time,total_seats,fare) VALUES(?,?,?,?,?,?,?,?,?,?)";
      try (PreparedStatement p = c.prepareStatement(q)) {
        p.setString(1, n.trim());
        p.setInt(2, rid);
        p.setString(3, src);
        p.setString(4, dst);
        p.setDate(5, depDate);
        p.setString(6, dt.trim());
        p.setDate(7, arrDate);
        p.setString(8, at.trim());
        p.setInt(9, seats);
        p.setBigDecimal(10, fare);
        p.executeUpdate();
        return true;
      }
    } catch (Exception e) {
      System.err.println("[BusSave] " + e.getClass().getSimpleName() + ": " + e.getMessage());
      return false;
    }
  }
}

/*
 * Shared insert/update logic for AdminServlet bus forms: validates inputs and maps route_id → cities.
 * save() logs parse/SQL failures to stderr; update() fails quietly with false for bad ids or constraints.
 */
