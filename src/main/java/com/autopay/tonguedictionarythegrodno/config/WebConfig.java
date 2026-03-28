package com.autopay.tonguedictionarythegrodno.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC configuration.
 * Static resources (css, js, html) are served automatically by Spring Boot
 * from classpath:/static/ — no custom resource handlers needed.
 * SPA routing (/article/*) is handled by SpaController.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {
    // Intentionally empty — Spring Boot auto-configures static resource serving
    // from classpath:/static/ which covers /css/**, /js/**, /*.html etc.
}
