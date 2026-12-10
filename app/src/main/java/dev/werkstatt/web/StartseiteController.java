package dev.werkstatt.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class StartseiteController {

    @GetMapping("/")
    public String startseite() {
        return "index";
    }
}
