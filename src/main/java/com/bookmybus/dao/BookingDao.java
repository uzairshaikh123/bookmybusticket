package com.bookmybus.dao;

import com.bookmybus.util.DB;
import java.sql.*;
import java.util.*;

/** Seat availability, transactional booking creation, user ticket listing, and PDF/view row assembly. */
public class BookingDao {
  public static List<Integer> takenSeats(int busId, String date) {
    List<Integer> a = new ArrayList<>(); String q = "SELECT s.seat_no FROM booking_seats s JOIN bookings b ON s.booking_id=b.id WHERE s.bus_id=? AND s.journey_date=? AND b.status='CONFIRMED'";
    try (Connection c = DB.get(); PreparedStatement s = c.prepareStatement(q)) { s.setInt(1, busId); s.setString(2, date); ResultSet r = s.executeQuery(); while (r.next()) a.add(r.getInt(1)); } catch (Exception ignored) {}
    return a;
  }
  public static Integer create(int uid, int bid, String date, List<Integer> seats, double amt, String status) {
    List<Integer> taken = takenSeats(bid, date);
    for (int s : seats) if (taken.contains(s)) return null;
    try (Connection c = DB.get()) {
      // Single transaction: booking row + booking_seats batch; DB UNIQUE(bus_id,journey_date,seat_no) is last line of defense.
      c.setAutoCommit(false); PreparedStatement b = c.prepareStatement("INSERT INTO bookings(user_id,bus_id,journey_date,total_amount,status) VALUES(?,?,?,?,?)", Statement.RETURN_GENERATED_KEYS);
      b.setInt(1, uid); b.setInt(2, bid); b.setString(3, date); b.setDouble(4, amt); b.setString(5, status); b.executeUpdate();
      ResultSet k = b.getGeneratedKeys(); if (!k.next()) throw new RuntimeException();
      int bookingId = k.getInt(1); PreparedStatement s = c.prepareStatement("INSERT INTO booking_seats(booking_id,bus_id,journey_date,seat_no) VALUES(?,?,?,?)");
      for (int seat : seats) { s.setInt(1, bookingId); s.setInt(2, bid); s.setString(3, date); s.setInt(4, seat); s.addBatch(); }
      s.executeBatch(); c.commit(); return bookingId;
    } catch (Exception e) { return null; }
  }
  public static List<Map<String, String>> byUser(int uid) {
    List<Map<String, String>> o = new ArrayList<>();     String q = "SELECT b.id,b.journey_date,b.total_amount,b.status,bs.bus_name,COALESCE(r.source_city,bs.source_city),COALESCE(r.destination_city,bs.destination_city),bs.departure_time,COALESCE(bs.arrival_time,bs.departure_time) FROM bookings b JOIN buses bs ON b.bus_id=bs.id LEFT JOIN routes r ON bs.route_id=r.id WHERE b.user_id=? ORDER BY b.id DESC";
    try (Connection c = DB.get(); PreparedStatement s = c.prepareStatement(q)) { s.setInt(1, uid); ResultSet r = s.executeQuery(); while (r.next()) { Map<String, String> m = new HashMap<>(); m.put("id", "" + r.getInt(1)); m.put("date", r.getString(2)); m.put("amt", r.getString(3)); m.put("status", r.getString(4)); m.put("bus", r.getString(5)); m.put("from", r.getString(6)); m.put("to", r.getString(7)); m.put("dep_time", r.getString(8)); m.put("arr_time", r.getString(9)); m.put("time", r.getString(8)); m.put("seats", seatsOf(r.getInt(1))); o.add(m); } } catch (Exception ignored) {}
    return o;
  }
  public static Map<String, String> getForUser(int bookingId, int uid) {
    String q = "SELECT b.id,b.journey_date,b.total_amount,b.status,bs.bus_name,COALESCE(r.source_city,bs.source_city),COALESCE(r.destination_city,bs.destination_city),bs.departure_time,COALESCE(bs.arrival_time,bs.departure_time) FROM bookings b JOIN buses bs ON b.bus_id=bs.id LEFT JOIN routes r ON bs.route_id=r.id WHERE b.id=? AND b.user_id=?";
    try (Connection c = DB.get(); PreparedStatement s = c.prepareStatement(q)) {
      s.setInt(1, bookingId); s.setInt(2, uid); ResultSet r = s.executeQuery();
      if (!r.next()) return null;
      Map<String, String> m = new HashMap<>();
      m.put("id", "" + r.getInt(1)); m.put("date", r.getString(2)); m.put("amt", r.getString(3)); m.put("status", r.getString(4));
      m.put("bus", r.getString(5)); m.put("from", r.getString(6)); m.put("to", r.getString(7)); m.put("dep_time", r.getString(8)); m.put("arr_time", r.getString(9)); m.put("time", r.getString(8));
      m.put("seats", seatsOf(r.getInt(1))); return m;
    } catch (Exception e) { return null; }
  }
  /** Comma-separated seat numbers for display/PDF via MySQL GROUP_CONCAT. */
  public static String seatsOf(int bookingId) {
    String q = "SELECT GROUP_CONCAT(seat_no ORDER BY seat_no) FROM booking_seats WHERE booking_id=?";
    try (Connection c = DB.get(); PreparedStatement s = c.prepareStatement(q)) { s.setInt(1, bookingId); ResultSet r = s.executeQuery(); return r.next() ? r.getString(1) : ""; } catch (Exception e) { return ""; }
  }
}

/*
 * takenSeats() only counts CONFIRMED bookings so pending checkouts do not block selection indefinitely.
 * create() rolls back implicitly on exception (autoCommit restored by close) and returns null on failure.
 */
