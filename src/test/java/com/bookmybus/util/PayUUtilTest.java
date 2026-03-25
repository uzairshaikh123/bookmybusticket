package com.bookmybus.util;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PayUUtilTest {

  @Test
  void build_containsTxnUdf1AndHash() {
    Map<String, String> m = PayUUtil.build("TXN123", "99.00", "Ada", "ada@example.com", "checkout-token-1");
    assertEquals("TXN123", m.get("txnid"));
    assertEquals("99.00", m.get("amount"));
    assertEquals("checkout-token-1", m.get("udf1"));
    assertNotNull(m.get("action"));
    assertFalse(m.get("action").isBlank());
    String hash = m.get("hash");
    assertNotNull(hash);
    assertEquals(128, hash.length());
    assertTrue(hash.chars().allMatch(c -> (c >= '0' && c <= '9') || (c >= 'a' && c <= 'f')));
    assertTrue(m.get("surl").contains("/payment/callback"));
    assertTrue(m.get("furl").contains("/payment/callback"));
  }
}

/*
 * Integration-style test against real AppConfig-loaded keys: ensures PayU field map shape and checksum length.
 * udf1 must round-trip for PaymentCallbackController correlation with pending checkout rows.
 */
