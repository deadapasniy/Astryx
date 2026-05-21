package com.example.astryx.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SpaController {

    @GetMapping(value = {"/profile", "/admin"})
    public String spa() {
        return "forward:/index.html";
    }
}
