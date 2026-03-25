package com.bookmybus;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class BookmybusticketApplicationTests {

  @Test
  void contextLoads() {
    // Verifies the Spring container starts without DbInit (MySQL seed) when profile "test" is active.
  }
}

/*
 * Smoke test for application wiring: controllers, view resolver, and filters register without a live database.
 * DbInit is excluded via @Profile("!test") so CI and local mvn test do not require MySQL.
 */
