package com.transaction.transaction_service.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
// import org.springframework.web.bind.annotation.RequestMapping;

@Controller
// @RequestMapping(value = "/")
public class SwaggerController {
    @GetMapping("/api-docs")
    public String index() {
        return "redirect:swagger-ui.html";
    }
}