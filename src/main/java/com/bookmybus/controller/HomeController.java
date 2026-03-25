package com.bookmybus.controller;

import com.bookmybus.dao.BusDao;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** Spring MVC home at GET /: bus search uses BusDao with optional from/to filters (parallel to HomeServlet /). */
@Controller
public class HomeController {
  @GetMapping("/")
  public String home(@RequestParam(defaultValue = "") String from, @RequestParam(defaultValue = "") String to, Model model) {
    model.addAttribute("from", from.trim());
    model.addAttribute("to", to.trim());
    model.addAttribute("buses", BusDao.list(from.trim(), to.trim()));
    return "home";
  }
}

/*
 * Thymeleaf-free JSP view "home" with bus list model attributes for the ticket search UI.
 * Coexists with legacy HomeServlet mapping; both populate similar request/model data.
 */
