package com.cardiff.comm.controller;

import com.cardiff.comm.dto.ResidentSignIn;
import com.cardiff.comm.repository.LoginRepository;
import com.cardiff.comm.service.BlockService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.ui.Model;

@Controller
@RequestMapping("/")
@RequiredArgsConstructor
public class LoginController {

    private final LoginRepository loginRepository;
    private final BlockService blockService;


    @GetMapping("/")
    public ModelAndView testpage(){
        ModelAndView mav = new ModelAndView("residentsignin");
        mav.addObject("residentsignin", new ResidentSignIn());
        return mav;
    }

    @PostMapping("/AccessCodeSubmission")
    public ModelAndView AccessCodeSubmission(@Valid @ModelAttribute ("residentsignin") ResidentSignIn residentsignin, BindingResult bindingResult, Model model) {
        String Accesscode = residentsignin.access_code;
        if (bindingResult.hasErrors()) {
            ModelAndView mav = new ModelAndView("residentsignin", model.asMap());
            System.out.println(" Validation Errors Occurred");
            return mav;
        }
        if (!loginRepository.checkAccessCode(Accesscode)) {
            ModelAndView mav = new ModelAndView("residentsignin", model.asMap());
            System.out.println("Invalid Access Code");
            mav.addObject("residentsignin", new ResidentSignIn());
            return mav;
        }
        else {
            return new ModelAndView("redirect:/main");
        }

    }


}
