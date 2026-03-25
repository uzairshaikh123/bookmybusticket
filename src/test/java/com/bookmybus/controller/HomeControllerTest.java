package com.bookmybus.controller;

import com.bookmybus.dao.BusDao;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.mockStatic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(HomeController.class)
class HomeControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @Test
  void home_returnsHomeViewAndBuses() throws Exception {
    Map<String, String> row = new HashMap<>();
    row.put("id", "1");
    row.put("name", "Express");
    List<Map<String, String>> buses = List.of(row);

    try (var busDao = mockStatic(BusDao.class)) {
      busDao.when(() -> BusDao.list("", "")).thenReturn(buses);
      mockMvc.perform(get("/"))
          .andExpect(status().isOk())
          .andExpect(view().name("home"))
          .andExpect(model().attribute("from", ""))
          .andExpect(model().attribute("to", ""))
          .andExpect(model().attribute("buses", buses));
    }
  }

  @Test
  void home_trimsFromAndTo() throws Exception {
    try (var busDao = mockStatic(BusDao.class)) {
      busDao.when(() -> BusDao.list("Delhi", "Jaipur")).thenReturn(List.of());
      mockMvc.perform(get("/").param("from", "  Delhi  ").param("to", " Jaipur "))
          .andExpect(status().isOk())
          .andExpect(model().attribute("from", "Delhi"))
          .andExpect(model().attribute("to", "Jaipur"));
    }
  }
}

/*
 * Slice tests for HomeController with MockMvc; BusDao is static so Mockito mockStatic isolates the web layer.
 * Validates view name and model attributes without starting MySQL or running DbInit.
 */
