package com.aravind.pharmacy.common;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ViewController {

    @GetMapping({"/", "/login", "/dashboard"})
    public String index(Model model, @RequestParam(required = false, defaultValue = "overview") String tab) {
        model.addAttribute("activeTab", tab);
        return "index";
    }

    @GetMapping("/medicines-view")
    public String medicines(Model model) {
        model.addAttribute("activeTab", "medicines");
        return "index";
    }

    @GetMapping("/shops-view")
    public String shops(Model model) {
        model.addAttribute("activeTab", "shops");
        return "index";
    }

    @GetMapping("/inventory-view")
    public String inventory(Model model) {
        model.addAttribute("activeTab", "inventory");
        return "index";
    }

    @GetMapping("/alerts-view")
    public String alerts(Model model) {
        model.addAttribute("activeTab", "alerts");
        return "index";
    }
}
