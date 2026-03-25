package com.bookmybus;

import com.bookmybus.util.DB;
import com.bookmybus.util.HashUtil;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import java.sql.*;

/** Runs once at startup: creates missing tables (idempotent), applies optional ALTERs for older DBs, seeds demo data. */
@Profile("!test")
@Configuration
public class DbInit {
  @Bean
  ApplicationRunner init() {
    return args -> {
      try (Connection c = DB.get(); Statement s = c.createStatement()) {
        s.execute("CREATE TABLE IF NOT EXISTS admins(id INT AUTO_INCREMENT PRIMARY KEY,username VARCHAR(50) UNIQUE NOT NULL,password_hash VARCHAR(255) NOT NULL)");
        s.execute("CREATE TABLE IF NOT EXISTS users(id INT AUTO_INCREMENT PRIMARY KEY,name VARCHAR(100) NOT NULL,email VARCHAR(120) UNIQUE NOT NULL,password_hash VARCHAR(255) NOT NULL,phone VARCHAR(20) NOT NULL)");
        s.execute("CREATE TABLE IF NOT EXISTS routes(id INT AUTO_INCREMENT PRIMARY KEY,source_city VARCHAR(80) NOT NULL,destination_city VARCHAR(80) NOT NULL)");
        // ALTER in try/catch: no-op if column already exists (upgrades DBs created before distance_km).
        try { s.execute("ALTER TABLE routes ADD COLUMN distance_km INT DEFAULT 0"); } catch(Exception ignored){}
        s.execute("CREATE TABLE IF NOT EXISTS bus_catalog(id INT AUTO_INCREMENT PRIMARY KEY,name VARCHAR(100) UNIQUE NOT NULL)");
        s.execute("CREATE TABLE IF NOT EXISTS buses(id INT AUTO_INCREMENT PRIMARY KEY,bus_name VARCHAR(100) NOT NULL,source_city VARCHAR(80) NOT NULL,destination_city VARCHAR(80) NOT NULL,departure_time VARCHAR(20) NOT NULL,total_seats INT NOT NULL,fare DECIMAL(10,2) NOT NULL)");
        try { s.execute("ALTER TABLE buses ADD COLUMN route_id INT"); } catch(Exception ignored){}
        try { s.execute("ALTER TABLE buses ADD COLUMN departure_date DATE"); } catch(Exception ignored){}
        try { s.execute("ALTER TABLE buses ADD COLUMN arrival_date DATE"); } catch(Exception ignored){}
        try { s.execute("ALTER TABLE buses ADD COLUMN arrival_time VARCHAR(20)"); } catch(Exception ignored){}
        s.execute("CREATE TABLE IF NOT EXISTS bookings(id INT AUTO_INCREMENT PRIMARY KEY,user_id INT NOT NULL,bus_id INT NOT NULL,journey_date DATE NOT NULL,total_amount DECIMAL(10,2) NOT NULL,status VARCHAR(20) NOT NULL,created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
        s.execute("CREATE TABLE IF NOT EXISTS booking_seats(id INT AUTO_INCREMENT PRIMARY KEY,booking_id INT NOT NULL,bus_id INT NOT NULL,journey_date DATE NOT NULL,seat_no INT NOT NULL,UNIQUE(bus_id,journey_date,seat_no))");
        s.execute("CREATE TABLE IF NOT EXISTS payments(id INT AUTO_INCREMENT PRIMARY KEY,booking_id INT UNIQUE NOT NULL,txn_id VARCHAR(80) NOT NULL,amount DECIMAL(10,2) NOT NULL,payment_status VARCHAR(20) NOT NULL,gateway VARCHAR(20) NOT NULL,created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
        s.execute("CREATE TABLE IF NOT EXISTS pending_checkouts(token VARCHAR(40) PRIMARY KEY,txn_id VARCHAR(80),user_id INT NOT NULL,bus_id INT NOT NULL,journey_date DATE NOT NULL,seats VARCHAR(200) NOT NULL,amount DECIMAL(10,2) NOT NULL,created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
        s.execute("UPDATE admins SET password_hash='"+HashUtil.sha256("admin")+"' WHERE username='admin'");
        s.execute("INSERT INTO admins(username,password_hash) SELECT 'admin','"+HashUtil.sha256("admin")+"' WHERE NOT EXISTS(SELECT 1 FROM admins WHERE username='admin')");
        safe(s, "INSERT INTO bus_catalog(name) VALUES ('Express A1'),('Night Rider'),('City Link'),('BookMyBusTicket Express 101'),('BookMyBusTicket Express 202'),('CityLink 303'),('Shiva Travels AC'),('Orange Bus Premium'),('GreenLine Express')");
        seedRoute(s, "Delhi", "Jaipur"); seedRoute(s, "Delhi", "Chandigarh"); seedRoute(s, "Mumbai", "Pune");
        seedRoute(s, "Delhi", "Lucknow"); seedRoute(s, "Bengaluru", "Hyderabad"); seedRoute(s, "Chennai", "Bengaluru"); seedRoute(s, "Kolkata", "Patna");
        safe(s, "UPDATE buses b SET route_id=(SELECT r.id FROM routes r WHERE r.source_city=b.source_city AND r.destination_city=b.destination_city LIMIT 1) WHERE b.route_id IS NULL");
        safe(s, "INSERT INTO buses(bus_name,source_city,destination_city,departure_date,departure_time,arrival_date,arrival_time,total_seats,fare) SELECT 'Express A1','Delhi','Jaipur',CURDATE(),'08:30',CURDATE(),'13:30',40,550.00 WHERE NOT EXISTS(SELECT 1 FROM buses WHERE bus_name='Express A1')");
        safe(s, "INSERT INTO buses(bus_name,source_city,destination_city,departure_date,departure_time,arrival_date,arrival_time,total_seats,fare) SELECT 'Night Rider','Delhi','Chandigarh',CURDATE(),'22:00',DATE_ADD(CURDATE(), INTERVAL 1 DAY),'04:00',36,700.00 WHERE NOT EXISTS(SELECT 1 FROM buses WHERE bus_name='Night Rider')");
        safe(s, "INSERT INTO buses(bus_name,source_city,destination_city,departure_date,departure_time,arrival_date,arrival_time,total_seats,fare) SELECT 'City Link','Mumbai','Pune',CURDATE(),'09:45',CURDATE(),'13:00',32,450.00 WHERE NOT EXISTS(SELECT 1 FROM buses WHERE bus_name='City Link')");
        safe(s, "INSERT INTO buses(bus_name,route_id,departure_date,departure_time,arrival_date,arrival_time,total_seats,fare) SELECT 'Express A1',(SELECT id FROM routes WHERE source_city='Delhi' AND destination_city='Jaipur' LIMIT 1),CURDATE(),'08:30',CURDATE(),'13:30',40,550.00 WHERE NOT EXISTS(SELECT 1 FROM buses WHERE bus_name='Express A1')");
        safe(s, "INSERT INTO buses(bus_name,route_id,departure_date,departure_time,arrival_date,arrival_time,total_seats,fare) SELECT 'Night Rider',(SELECT id FROM routes WHERE source_city='Delhi' AND destination_city='Chandigarh' LIMIT 1),CURDATE(),'22:00',DATE_ADD(CURDATE(), INTERVAL 1 DAY),'04:00',36,700.00 WHERE NOT EXISTS(SELECT 1 FROM buses WHERE bus_name='Night Rider')");
        safe(s, "INSERT INTO buses(bus_name,route_id,departure_date,departure_time,arrival_date,arrival_time,total_seats,fare) SELECT 'City Link',(SELECT id FROM routes WHERE source_city='Mumbai' AND destination_city='Pune' LIMIT 1),CURDATE(),'09:45',CURDATE(),'13:00',32,450.00 WHERE NOT EXISTS(SELECT 1 FROM buses WHERE bus_name='City Link')");
        DbSeed.seedBuses(s);
      } catch (Exception e) { System.err.println("[DbInit] " + e.getMessage()); }
    };
  }
  /** Executes seed SQL; failures are swallowed so startup continues if rows already exist or syntax differs. */
  private static void safe(Statement s, String q) { try { s.execute(q); } catch (Exception ignored) {} }
  private static void seedRoute(Statement s, String from, String to) {
    try { s.execute("INSERT INTO routes(source_city,destination_city) SELECT '"+from+"','"+to+"' WHERE NOT EXISTS(SELECT 1 FROM routes WHERE source_city='"+from+"' AND destination_city='"+to+"')"); }
    // Fallback INSERT includes distance_km when the simpler INSERT fails (e.g. NOT NULL on distance_km).
    catch (Exception e1) { try { s.execute("INSERT INTO routes(source_city,destination_city,distance_km) SELECT '"+from+"','"+to+"',0 WHERE NOT EXISTS(SELECT 1 FROM routes WHERE source_city='"+from+"' AND destination_city='"+to+"')"); }
    catch (Exception ignored) {} }
  }
}

/*
 * Database bootstrap: IF NOT EXISTS tables, tolerant ALTERs, admin password hash sync, route/bus seeding.
 * Called via Spring ApplicationRunner so the app is usable immediately after first run.
 */
