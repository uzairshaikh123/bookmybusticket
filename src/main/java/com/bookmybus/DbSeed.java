package com.bookmybus;

import java.sql.*;

public class DbSeed {
  /** Generates many future-dated buses unless enough rows already exist (avoids re-seeding large datasets). */
  static void seedBuses(Statement s) {
    try { ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM buses WHERE departure_date >= CURDATE()"); if (rs.next() && rs.getInt(1) >= 200) return; } catch (Exception e) { return; }
    String[] buses = {"BookMyBusTicket Express 101","BookMyBusTicket Express 202","CityLink 303","Shiva Travels AC","Orange Bus Premium","GreenLine Express"};
    String[][] routes = {{"Delhi","Jaipur","07:00","12:30","40","699"},{"Delhi","Lucknow","20:00","06:00","38","1299"},{"Bengaluru","Hyderabad","21:00","06:00","45","999"},{"Mumbai","Pune","06:00","10:00","36","499"},{"Chennai","Bengaluru","14:00","19:30","42","849"},{"Kolkata","Patna","22:00","08:00","40","699"}};
    for (String[] r : routes) {
      for (String bn : buses) {
        for (int d = 0; d <= 13; d++) {
          String dt = d == 0 ? "CURDATE()" : "DATE_ADD(CURDATE(), INTERVAL " + d + " DAY)";
          // Overnight legs: arrival calendar day is next day for selected destinations.
          String arrDt = r[1].equals("Lucknow") || r[1].equals("Hyderabad") || r[1].equals("Patna") ? "DATE_ADD(" + dt + ", INTERVAL 1 DAY)" : dt;
          safe(s, "INSERT INTO buses(bus_name,route_id,source_city,destination_city,departure_date,departure_time,arrival_date,arrival_time,total_seats,fare) SELECT '" + bn.replace("'","''") + "',(SELECT id FROM routes WHERE source_city='" + r[0] + "' AND destination_city='" + r[1] + "' LIMIT 1),'" + r[0] + "','" + r[1] + "'," + dt + ",'" + r[2] + "'," + arrDt + ",'" + r[3] + "'," + r[4] + "," + (Integer.parseInt(r[5]) + d * 25) + ".00 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM buses b2 WHERE b2.bus_name='" + bn.replace("'","''") + "' AND b2.source_city='" + r[0] + "' AND b2.destination_city='" + r[1] + "' AND b2.departure_date=" + dt + ")");
        }
      }
    }
  }
  private static void safe(Statement s, String q) { try { s.execute(q); } catch (Exception ignored) {} }
}

/*
 * Bulk bus seed: Cartesian product of routes × bus names × next 14 days with fare drift.
 * Invoked from DbInit after base routes exist; INSERTs are guarded by NOT EXISTS on name+route+date.
 */
