package com.bookmybus.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HashUtilTest {

  @Test
  void sha256_knownVector() {
    // NIST-style sanity check: deterministic hex length and value for ASCII input.
    String h = HashUtil.sha256("hello");
    assertEquals(64, h.length());
    assertEquals(
        "2cf24dba5fb0a30e26e83b2ac5b9e29e1b161e5c1fa7425e73043362938b9824",
        h
    );
  }

  @Test
  void sha512_lowercaseHex128Chars() {
    String h = HashUtil.sha512("test");
    assertEquals(128, h.length());
    assertTrue(h.chars().allMatch(c -> (c >= '0' && c <= '9') || (c >= 'a' && c <= 'f')));
  }
}

/*
 * Unit tests for password/PayU digests: fixed-length hex and a known SHA-256 vector for "hello".
 * PayU expects lowercase SHA-512 hex; second test guards against accidental uppercase formatting.
 */
