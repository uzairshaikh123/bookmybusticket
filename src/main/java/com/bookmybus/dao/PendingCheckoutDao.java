package com.bookmybus.dao;

import com.bookmybus.util.DB;
import java.sql.*;
import java.util.*;

/** Durable pending checkout rows: mirrors in-memory store for PayU callback after app restart. */
public class PendingCheckoutDao {
  public static void save(String token, String txnId, int userId, int busId, String date, String seats, double amt) {
    String q = "INSERT INTO pending_checkouts(token,txn_id,user_id,bus_id,journey_date,seats,amount,created_at) VALUES(?,?,?,?,?,?,?,NOW())";
    try (Connection c = DB.get(); PreparedStatement s = c.prepareStatement(q)) {
      s.setString(1, token); s.setString(2, txnId); s.setInt(3, userId); s.setInt(4, busId);
      s.setString(5, date); s.setString(6, seats); s.setDouble(7, amt); s.executeUpdate();
    } catch (Exception ignored) {}
  }
  public static Map<String, Object> getAndRemove(String token, String txnId) {
    String q = (token != null && !token.isBlank())
      ? "SELECT token,user_id,bus_id,journey_date,seats,amount FROM pending_checkouts WHERE token=? LIMIT 1"
      : "SELECT token,user_id,bus_id,journey_date,seats,amount FROM pending_checkouts WHERE txn_id=? LIMIT 1";
    try (Connection c = DB.get(); PreparedStatement s = c.prepareStatement(q)) {
      if (token != null && !token.isBlank()) s.setString(1, token); else s.setString(1, txnId != null ? txnId : "");
      ResultSet r = s.executeQuery();
      if (!r.next()) return null;
      String rowToken = r.getString("token");
      List<Integer> seatList = new ArrayList<>();
      for (String p : r.getString("seats").split(",")) if (!p.isBlank()) seatList.add(Integer.parseInt(p.trim()));
      Map<String, Object> m = new HashMap<>();
      m.put("userId", r.getInt("user_id")); m.put("busId", r.getInt("bus_id")); m.put("date", r.getString("journey_date"));
      m.put("seats", seatList); m.put("amt", r.getDouble("amount"));
      try (PreparedStatement d = c.prepareStatement("DELETE FROM pending_checkouts WHERE token=?")) {
        d.setString(1, rowToken); d.executeUpdate();
      }
      return m;
    } catch (Exception e) { return null; }
  }
}

/*
 * getAndRemove selects by udf1 token or txn_id, rebuilds seat list from CSV, then deletes the pending row.
 * save() is best-effort (swallowed) so checkout page still works if the table is missing in dev.
 */
