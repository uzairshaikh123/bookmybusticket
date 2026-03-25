package com.bookmybus.dao;

import com.bookmybus.util.DB;
import java.sql.*;
import java.util.*;

/** Suggested bus names for admin datalist: prefers bus_catalog, falls back to DISTINCT from buses. */
public class BusMetaDao {
  public static List<String> names() {
    List<String> o = new ArrayList<>();
    try (Connection c = DB.get(); PreparedStatement s = c.prepareStatement("SELECT name FROM bus_catalog ORDER BY name")) { ResultSet r = s.executeQuery(); while (r.next()) o.add(r.getString(1)); }
    catch (Exception e1) { try (Connection c = DB.get(); PreparedStatement s = c.prepareStatement("SELECT DISTINCT bus_name FROM buses ORDER BY bus_name")) { ResultSet r = s.executeQuery(); while (r.next()) o.add(r.getString(1)); } catch (Exception ignored) {} }
    return o;
  }
  public static void addName(String name) {
    if (name == null || name.isBlank()) return;
    try (Connection c = DB.get(); PreparedStatement s = c.prepareStatement("INSERT IGNORE INTO bus_catalog(name) VALUES(?)")) { s.setString(1, name.trim()); s.executeUpdate(); }
    catch (Exception ignored) {}
  }
}

/*
 * addName() uses INSERT IGNORE to grow catalog without errors on duplicates.
 * names() supports older databases that only have buses.bus_name without a catalog table.
 */
