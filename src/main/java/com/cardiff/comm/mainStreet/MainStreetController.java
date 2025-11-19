package com.cardiff.comm.mainStreet;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class MainStreetController {
    @GetMapping("/mainStreet")
    public ModelAndView mainStreet() {
        return new ModelAndView("mainStreet");
    }
}
