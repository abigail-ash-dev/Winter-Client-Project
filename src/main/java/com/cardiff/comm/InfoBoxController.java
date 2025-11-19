package com.cardiff.comm;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class InfoBoxController {

    @GetMapping({"/home"})
    public ModelAndView home() {
        ModelAndView modelAndView = new ModelAndView("AddingInfoBox.html");
        return modelAndView;
    }
}
