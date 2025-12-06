package com.cardiff.comm.controller;

import com.cardiff.comm.dto.SignInDTO;
import com.cardiff.comm.repository.LoginRepository;
import com.cardiff.comm.service.BlockService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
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

    /** Starting Page - Displays the Residents LOgin
     * @GET "/"
     * @return The resident signup page with an entry to input the Access Code
     */

    @GetMapping("/")
    public ModelAndView residentLogin(){
        ModelAndView mav = new ModelAndView("userLogin");
        mav.addObject("residentsignin", new SignInDTO());
        return mav;
    }

    /** Sends off the Access code verification submission
     *
     * @param residentsignin Form data bound to the residentSignIn Object (in DTO's)
     * @param bindingResult Contain the validation results of the form
     * @param model Passing the model to view the residentsSignIn page (if there is a problem)
     * @return redirects the user to the Main Street or back to the  Resident Sign-In page (with errors associated)
     */

    @PostMapping("/AccessCodeSubmission")
    public ModelAndView AccessCodeSubmission(@Validated(SignInDTO.ResidentValidation.class) @ModelAttribute ("residentsignin") SignInDTO residentsignin, BindingResult bindingResult, Model model) {
        String Accesscode = residentsignin.access_code;
        if (bindingResult.hasErrors()) {
            ModelAndView mav = new ModelAndView("userLogin", model.asMap());
            System.out.println(" Validation Errors Occurred");
            return mav;
        }
        if (!loginRepository.checkAccessCode(Accesscode)) {
            ModelAndView mav = new ModelAndView("userLogin", model.asMap());
            System.out.println("Invalid Access Code");
            mav.addObject("residentsignin", new SignInDTO());
            return mav;
        }
        else {
            return new ModelAndView("redirect:/main");
        }

    }
    @GetMapping("/organiser_login")
    public ModelAndView organiserLogin(){
        ModelAndView mav = new ModelAndView("organiserLogin");
        mav.addObject("organiserlogin", new SignInDTO());
        return mav;
    }


}
