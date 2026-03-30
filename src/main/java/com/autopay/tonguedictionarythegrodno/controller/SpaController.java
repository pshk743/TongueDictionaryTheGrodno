package com.autopay.tonguedictionarythegrodno.controller;

import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * Handles SPA routing: serves index.html for /article/* routes
 * so that direct URL access and browser refresh work correctly.
 * The root "/" and static assets are handled automatically by Spring Boot.
 */
@Controller
public class SpaController {

    private final Resource indexHtml = new ClassPathResource("static/index.html");

    /** Article detail page — SPA route, must return index.html */
    @GetMapping(value = "/article/{slug}", produces = MediaType.TEXT_HTML_VALUE)
    @ResponseBody
    public ResponseEntity<Resource> articlePage(@PathVariable String slug) {
        return ResponseEntity.ok().contentType(MediaType.TEXT_HTML).body(indexHtml);
    }
}
