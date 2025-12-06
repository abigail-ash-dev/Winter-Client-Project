package com.cardiff.comm.controller;

import com.cardiff.comm.dto.SignInDTO;
import com.cardiff.comm.model.UserModel;
import com.cardiff.comm.repository.LoginRepository;
import com.cardiff.comm.service.BlockService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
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
        ModelAndView mav = new ModelAndView("residentsignin");
        mav.addObject("residentsignin", new SignInDTO());
        return mav;
    }

    /** Sends off the Access code verification submission
     *
     * @param residentsignin Form data bound to the residentSignIn Object (in DTO's)
     * @param bindingResult Contain the validation results of the form
     * @param model Passing the model to view the residentsSignIn page (if there is a problem)
     * @param session Used to set the User Role during the session
     * @return redirects the user to the Main Street or back to the  Resident Sign-In page (with errors associated)
     */

    @PostMapping("/AccessCodeSubmission")
    public ModelAndView AccessCodeSubmission(
            @Valid @ModelAttribute("residentsignin") SignInDTO residentsignin,
            BindingResult bindingResult,
            Model model,
            HttpSession session
    ) {

        if (bindingResult.hasErrors()) {
            ModelAndView mav = new ModelAndView("residentsignin", model.asMap());
            System.out.println(" Validation Errors Occurred");
            return mav;
        }

        String accessCode = residentsignin.access_code;
        UserModel user = loginRepository.findByAccessCode(accessCode);

        if (user == null) {
            System.out.println("Invalid Access Code");
            ModelAndView mav = new ModelAndView("residentsignin", model.asMap());
            mav.addObject("residentsignin", new SignInDTO());
            mav.addObject("error", "Invalid access code");
            return mav;
        }

        session.setAttribute("userId", user.getUserId());
        session.setAttribute("accessCode", user.getAccessCode());
        session.setAttribute("role", user.getRole());

        System.out.println("User logged in with role = " + user.getRole());

        return new ModelAndView("redirect:/main");
    }
}
