package com.LifeSaverBD.BMS.controller;

import com.LifeSaverBD.BMS.service.HomeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
    
    @Autowired
    private HomeService homeService;
    
    @GetMapping("/")
    public String root(Model model) {
        model.addAttribute("stats", homeService.getStatistics());
        model.addAttribute("recentRequests", java.util.Collections.emptyList());
        model.addAttribute("topDonors", homeService.getTopDonors());
        return "non-user/home";
    }
    
    @GetMapping("/home")
    public String home(Model model) {
        model.addAttribute("stats", homeService.getStatistics());
        model.addAttribute("recentRequests", java.util.Collections.emptyList());
        model.addAttribute("topDonors", homeService.getTopDonors());
        return "non-user/home";
    }
    
    @GetMapping("/about")
    public String about() {
        return "non-user/about";
    }
    
    @GetMapping("/contact")
    public String contact() {
        return "non-user/contact";
    }
}
