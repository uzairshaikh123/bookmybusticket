package com.bookmybus.controller;

import com.bookmybus.dao.BookingDao;
import com.bookmybus.dao.PendingCheckoutDao;
import com.bookmybus.dao.PaymentDao;
import com.bookmybus.util.PendingCheckoutStore;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mockStatic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PaymentCallbackController.class)
class PaymentCallbackControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @Test
  void callback_failure_redirectsHomeWithToast() throws Exception {
    mockMvc.perform(get("/payment/callback").param("status", "failure"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/?toast=failure"));
  }

  @Test
  void callback_failedAlias_redirectsHomeWithToast() throws Exception {
    mockMvc.perform(get("/payment/callback").param("status", "failed"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/?toast=failure"));
  }

  @Test
  void callback_successWithoutPending_redirectsBookings() throws Exception {
    try (var st = mockStatic(PendingCheckoutStore.class);
         var dao = mockStatic(PendingCheckoutDao.class)) {
      st.when(() -> PendingCheckoutStore.getAndRemove(any(), any())).thenReturn(null);
      dao.when(() -> PendingCheckoutDao.getAndRemove(any(), any())).thenReturn(null);

      mockMvc.perform(get("/payment/callback").param("status", "success"))
          .andExpect(status().is3xxRedirection())
          .andExpect(redirectedUrl("/my-bookings?toast=success"));
    }
  }

  @Test
  void callback_successWithPending_redirectsSessionRestore() throws Exception {
    Map<String, Object> pending = new HashMap<>();
    pending.put("userId", 1);
    pending.put("busId", 2);
    pending.put("date", "2025-06-15");
    pending.put("seats", List.of(5, 6));
    pending.put("amt", 200.0);

    String enc = URLEncoder.encode("/my-bookings?toast=success", StandardCharsets.UTF_8);

    try (var st = mockStatic(PendingCheckoutStore.class);
         var dao = mockStatic(PendingCheckoutDao.class);
         var booking = mockStatic(BookingDao.class);
         var pay = mockStatic(PaymentDao.class)) {

      st.when(() -> PendingCheckoutStore.getAndRemove(any(), any())).thenReturn(pending);
      dao.when(() -> PendingCheckoutDao.getAndRemove(any(), any())).thenReturn(null);
      booking.when(() -> BookingDao.create(anyInt(), anyInt(), anyString(), anyList(), anyDouble(), eq("CONFIRMED")))
          .thenReturn(99);
      pay.when(() -> PaymentDao.save(anyInt(), anyString(), anyDouble(), eq("success")))
          .thenAnswer(invocation -> null);
      st.when(() -> PendingCheckoutStore.putSessionToken(1)).thenReturn("sessTok");

      mockMvc.perform(post("/payment/callback")
              .param("status", "success")
              .param("udf1", "tok1")
              .param("txnid", "TXN1"))
          .andExpect(status().is3xxRedirection())
          .andExpect(redirectedUrl("/session-restore?token=sessTok&redirect=" + enc));
    }
  }
}

/*
 * PayU callback mapping tests: failure paths, success without recoverable pending, and full success with mocks.
 * Static DAO/store types are mocked so no database or in-memory pollution is required across tests.
 */
