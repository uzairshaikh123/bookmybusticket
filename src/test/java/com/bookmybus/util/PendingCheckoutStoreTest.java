package com.bookmybus.util;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class PendingCheckoutStoreTest {

  @Test
  void put_getAndRemove_byToken() {
    String token = PendingCheckoutStore.put(1, 2, "2025-06-01", List.of(3, 4), 500.0, "TXN999");
    assertNotNull(token);
    Map<String, Object> got = PendingCheckoutStore.getAndRemove(token, "TXN999");
    assertNotNull(got);
    assertEquals(1, got.get("userId"));
    assertEquals(2, got.get("busId"));
    assertEquals("2025-06-01", got.get("date"));
    assertEquals(List.of(3, 4), got.get("seats"));
    assertEquals(500.0, (Double) got.get("amt"));
    assertNull(PendingCheckoutStore.getAndRemove(token, null));
  }

  @Test
  void getAndRemove_byTxnId_whenTokenBlank() {
    String token = PendingCheckoutStore.put(9, 8, "2025-07-01", List.of(1), 100.0, "TXNABC");
    assertNotNull(token);
    Map<String, Object> got = PendingCheckoutStore.getAndRemove("", "TXNABC");
    assertNotNull(got);
    assertEquals(9, got.get("userId"));
  }

  @Test
  void sessionToken_roundTrip() {
    String t = PendingCheckoutStore.putSessionToken(42);
    assertNotNull(t);
    assertEquals(42, PendingCheckoutStore.consumeSessionToken(t));
    assertNull(PendingCheckoutStore.consumeSessionToken(t));
  }
}

/*
 * In-memory pending checkout and session-restore token behavior without servlet or database.
 * Ensures one-shot removal prevents double booking on duplicate PayU callbacks on the same JVM.
 */
