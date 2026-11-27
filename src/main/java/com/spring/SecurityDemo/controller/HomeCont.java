package com.spring.SecurityDemo.controller;


import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class HomeCont {


    @GetMapping("/hello")
    public String home() {
        return "Hello AUTHENTICATED USER";
    }

    //preauthorize checks the db role value and provides access.

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin")
    public String admin() {
        return "HI Admin";
    }

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/user")
    public String user() {
        return "HI user";
    }
}
