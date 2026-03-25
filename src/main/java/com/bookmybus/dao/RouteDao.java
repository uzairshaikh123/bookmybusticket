package com.bookmybus.dao;

import com.bookmybus.util.DB;
import java.sql.*;
import java.util.*;

/** Route CRUD for admin: supports schemas with or without distance_km column on INSERT. */
public class RouteDao {
  public static Map<String, String> getById(int id) {
    try (Connection c = DB.get(); PreparedStatement s = c.prepareStatement("SELECT id,source_city,destination_city FROM routes WHERE id=?")) {
      s.setInt(1, id); ResultSet r = s.executeQuery();
      if (!r.next()) return null;
      Map<String, String> m = new HashMap<>(); m.put("id", "" + r.getInt(1)); m.put("from", r.getString(2)); m.put("to", r.getString(3)); return m;
    } catch (Exception e) { return null; }
  }
  public static List<Map<String, String>> list() {
    List<Map<String, String>> o = new ArrayList<>();
    try (Connection c = DB.get(); PreparedStatement s = c.prepareStatement("SELECT id,source_city,destination_city FROM routes ORDER BY id")) {
      ResultSet r = s.executeQuery(); while (r.next()) { Map<String, String> m = new HashMap<>(); m.put("id", "" + r.getInt(1)); m.put("from", r.getString(2)); m.put("to", r.getString(3)); o.add(m); }
    } catch (Exception ignored) {}
    return o;
  }
  public static boolean save(String id, String from, String to) {
    String q = (id != null && !id.isBlank()) ? "UPDATE routes SET source_city=?,destination_city=? WHERE id=?" : "INSERT INTO routes(source_city,destination_city) VALUES(?,?)";
    try (Connection c = DB.get(); PreparedStatement p = c.prepareStatement(q)) { p.setString(1, from); p.setString(2, to); if (q.startsWith("UPDATE")) p.setInt(3, Integer.parseInt(id)); p.executeUpdate(); return true; }
    catch (Exception e1) {
      if (id != null && !id.isBlank()) return false;
      // New route on DBs that require distance_km NOT NULL: second INSERT shape.
      try (Connection c = DB.get(); PreparedStatement p = c.prepareStatement("INSERT INTO routes(source_city,destination_city,distance_km) VALUES(?,?,?)")) { p.setString(1, from); p.setString(2, to); p.setInt(3, 0); p.executeUpdate(); return true; }
      catch (Exception ignored) { return false; }
    }
  }
  public static void delete(int id) { try (Connection c = DB.get(); PreparedStatement s = c.prepareStatement("DELETE FROM routes WHERE id=?")) { s.setInt(1, id); s.executeUpdate(); } catch (Exception ignored) {} }
}

/*
 * save(null,...) inserts; save(id,...) updates; insert path retries with distance_km for stricter schemas.
 * list/getById back admin JSP dropdowns and edit forms.
 */
