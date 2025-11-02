package com.example.cis4900.spring.template.controller;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin(origins = "*") // Allow CORS for all origins in development
public class HelloController {

    @GetMapping("/")
    public String hello() {
        return "Hello, Placeholder Backend is running!";
    }

    @GetMapping("/health")
    public String health() {
        return "OK";
    }
}