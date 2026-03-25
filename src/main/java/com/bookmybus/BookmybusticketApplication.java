package com.bookmybus;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

/** Spring Boot root: MVC + JSP; ServletComponentScan registers @WebServlet and @WebFilter beans. */
@SpringBootApplication
@ServletComponentScan
public class BookmybusticketApplication extends SpringBootServletInitializer {
  public static void main(String[] args) {
    SpringApplication.run(BookmybusticketApplication.class, args);
  }

  /** Required when deploying as WAR on an external Tomcat; points the container at this configuration class. */
  @Override
  protected SpringApplicationBuilder configure(SpringApplicationBuilder app) {
    return app.sources(BookmybusticketApplication.class);
  }
}

/*
 * BookMyBusTicket application bootstrap: runs embedded Tomcat for dev and supports WAR deployment.
 * ServletComponentScan registers annotated servlets/filters alongside Spring MVC controllers.
 */
