package com.bookmybus.controller;

import com.bookmybus.dao.UserDao;
import com.bookmybus.util.PendingCheckoutStore;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SessionRestoreController.class)
class SessionRestoreControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @Test
  void restore_validToken_setsSessionAndRedirects() throws Exception {
    MockHttpSession session = new MockHttpSession();

    try (var st = mockStatic(PendingCheckoutStore.class);
         var users = mockStatic(UserDao.class)) {
      st.when(() -> PendingCheckoutStore.consumeSessionToken("t1")).thenReturn(5);
      users.when(() -> UserDao.name(5)).thenReturn("Test User");

      mockMvc.perform(get("/session-restore").session(session).param("token", "t1").param("redirect", "/my-bookings"))
          .andExpect(status().is3xxRedirection())
          .andExpect(redirectedUrl("/my-bookings"))
          .andExpect(request().sessionAttribute("userId", 5))
          .andExpect(request().sessionAttribute("userName", "Test User"));
    }
  }

  @Test
  void restore_invalidToken_stillRedirects() throws Exception {
    try (var st = mockStatic(PendingCheckoutStore.class);
         var users = mockStatic(UserDao.class)) {
      st.when(() -> PendingCheckoutStore.consumeSessionToken(anyString())).thenReturn(null);

      mockMvc.perform(get("/session-restore").param("token", "bad").param("redirect", "/"))
          .andExpect(status().is3xxRedirection())
          .andExpect(redirectedUrl("/"));
      users.verify(() -> UserDao.name(anyInt()), never());
    }
  }
}

/*
 * Session rehydration after PayU: valid one-shot token sets userId and userName on the HTTP session.
 * Invalid or expired tokens skip UserDao and only perform redirect to the requested path (or /).
 */
