package com.campusloop.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    @GetMapping("/api/7889")
    public String hello() {
        return "Campus Loop backend is running!";
    }
}
