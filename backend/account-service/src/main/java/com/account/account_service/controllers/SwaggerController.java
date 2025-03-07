package com.account.account_service.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SwaggerController {
    @GetMapping("/api-docs")
    public String index() {
        return "redirect:swagger-ui.html";
    }
}
