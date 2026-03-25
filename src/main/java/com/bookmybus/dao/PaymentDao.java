package com.bookmybus.dao;

import com.bookmybus.util.DB;
import java.sql.*;

/** Persists gateway outcome; ON DUPLICATE KEY handles re-posts; syncs booking status and rolls back seats on failure. */
public class PaymentDao {
  public static void save(int bookingId, String txn, double amt, String status) {
    String q = "INSERT INTO payments(booking_id,txn_id,amount,payment_status,gateway) VALUES(?,?,?,?,?) ON DUPLICATE KEY UPDATE payment_status=VALUES(payment_status),txn_id=VALUES(txn_id)";
    try (Connection c = DB.get(); PreparedStatement s = c.prepareStatement(q)) {
      s.setInt(1, bookingId); s.setString(2, txn); s.setDouble(3, amt); s.setString(4, status); s.setString(5, "PAYU"); s.executeUpdate();
      PreparedStatement u = c.prepareStatement("UPDATE bookings SET status=? WHERE id=?"); u.setString(1, "success".equals(status) ? "CONFIRMED" : "PAYMENT_FAILED"); u.setInt(2, bookingId); u.executeUpdate();
      if (!"success".equals(status)) {
        try (PreparedStatement ds = c.prepareStatement("DELETE FROM booking_seats WHERE booking_id=?")) { ds.setInt(1, bookingId); ds.executeUpdate(); }
        try (PreparedStatement dp = c.prepareStatement("DELETE FROM payments WHERE booking_id=?")) { dp.setInt(1, bookingId); dp.executeUpdate(); }
        try (PreparedStatement db = c.prepareStatement("DELETE FROM bookings WHERE id=? AND status='PAYMENT_FAILED'")) { db.setInt(1, bookingId); db.executeUpdate(); }
      }
    } catch (Exception ignored) {}
  }
}

/*
 * booking_id UNIQUE on payments enables upsert; booking row status mirrors CONFIRMED vs PAYMENT_FAILED.
 * Failure path deletes seats/payments/booking when status is not success to avoid zombie reservations.
 */
