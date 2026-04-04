package com.cardiff.comm.controller;

import com.cardiff.comm.dto.OrgSignInDTO;
import com.cardiff.comm.dto.ReviewDTO;
import com.cardiff.comm.dto.UserSignInDTO;
import com.cardiff.comm.model.UserModel;
import com.cardiff.comm.repository.LoginRepository;
import com.cardiff.comm.repository.ReviewRespository;
import com.cardiff.comm.service.BlockService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.ui.Model;

import java.util.List;


@Controller
@RequestMapping("/")
@RequiredArgsConstructor
public class LoginController {

    private final LoginRepository loginRepository;
    private final BlockService blockService;
    private final ReviewRespository reviewRespository;

    /** Starting Page - Displays the Residents Login
     * @GET "/"
     * @return The resident signup page with an entry to input the Access Code
     */
    @GetMapping("/")
    public ModelAndView residentLogin(){
        ModelAndView mav = new ModelAndView("residentsignin");
        mav.addObject("residentsignin", new UserSignInDTO());
        return mav;
    }

    /** This is the form submission page where a resident could contact the local administrator
     *
     * @return The resident fills in the form
     */
    @GetMapping("/formsubmission")
    public ModelAndView formsubmission(){
        ModelAndView mav = new ModelAndView("residentContactForm");
        mav.addObject("adminForm", new ReviewDTO());
        return mav;
    }

    /**Sends off the form submission
     *
     * @param adminForm  Form data bound to the Review Object (in DTO's)
     * @param bindingResult Contain the validation results of the form
     * @param model Passing the model to view the residentsContactForm page (if there is a problem)
     * @return  redirects the user back to Main Street or back to the  Resident Contact Form page (with errors associated)
     */
    @PostMapping("/submitAdminForm")
    public ModelAndView ReviewFormSubmission(
            @Valid @ModelAttribute ("adminForm") ReviewDTO adminForm,
            BindingResult bindingResult,
            Model model
    ){
        if (bindingResult.hasErrors()) {
        ModelAndView mav = new ModelAndView("residentContactForm");
        System.out.println(" Validation Errors Occurred within the Form");
        return mav;
    }
    else {
        reviewRespository.saveReview(adminForm);
        return new ModelAndView("redirect:/main");
        }
    }

    /** Admin user able to see resident comments
     * @GET "/adminResidentForms"
     * @return a page with residents comments using the reviews DTO
     */

    @GetMapping("/adminResidentForms")
    public ModelAndView adminResidentForms(){
        ModelAndView mav = new ModelAndView("adminResidentForms");
        List<ReviewDTO> reviews = reviewRespository.getAllReviews();
        mav.addObject("residents_reviews", reviews);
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
    @PostMapping("/UserAccessCodeSubmission")
    public ModelAndView UserAccessCodeSubmission(
            @Valid @ModelAttribute("residentsignin") UserSignInDTO residentsignin,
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
            mav.addObject("residentsignin", new UserSignInDTO());
            mav.addObject("error", "Invalid access code");
            return mav;
        }

        session.setAttribute("userId", user.getUserId());
        session.setAttribute("accessCode", user.getAccessCode());
        session.setAttribute("role", user.getRole());

        System.out.println("User logged in with role = " + user.getRole());

        return new ModelAndView("redirect:/main");
    }

    /** Displaying the Organiser Login Page
     *
     * @return The organiser login page with the username and access-code for the organiser
     */
    @GetMapping("/organiser_login")
    public ModelAndView organiserLogin(){
        ModelAndView mav = new ModelAndView("organiserLogin");
        mav.addObject("organiserlogin", new OrgSignInDTO());
        return mav;
    }

    /** Sends off the Username and Access code submission for an Organiser
     *
     * @param organiserlogin Form data bound to the OrgSigInDTO (in the DTO's)
     * @param bindingResult Contain the validation results of the form
     * @param model Passing the model to view the organiserLogin page (if there is a problem)
     * @param session Used to set the User Role during the session
     * @return redirects the user to the Main Street or back to the Organisation page (with errors associated)
     */

    @PostMapping("/OrganiserCodeSubmission")
    public ModelAndView OrganAccessSubmission(
            @Valid @ModelAttribute("organiserlogin") OrgSignInDTO organiserlogin,
            BindingResult bindingResult,
            Model model,
            HttpSession session
    ) {
        String username = organiserlogin.getOrganiser_username();
        String accessCode = organiserlogin.getOrganiser_access_code();

        if (bindingResult.hasErrors()) {
            System.out.println("Validation Errors Occurred");
            return new ModelAndView("organiserLogin", model.asMap());
        }

        if (!loginRepository.checkOrgAcessCode(username, accessCode)) {
            bindingResult.rejectValue("organiser_access_code", "error.organiserlogin", "Invalid Username or Access Code");
            System.out.println("Invalid Username or Access Code");
            return new ModelAndView("organiserLogin", model.asMap());
        }

        UserModel user = loginRepository.findByAccessCode(accessCode);

        if (user == null) {
            bindingResult.rejectValue("organiser_access_code", "error.organiserlogin", "System Error: User not found");
            return new ModelAndView("organiserLogin", model.asMap());
        }

        session.setAttribute("userId", user.getUserId());
        session.setAttribute("accessCode", user.getAccessCode());
        session.setAttribute("role", user.getRole());

        System.out.println("User logged in with role = " + user.getRole());

        return new ModelAndView("redirect:/main");
    }

    /** Displaying the Local Administrator Login Page
     *
     * @return The Administrator login page with the username and access-code for the local administrator
     */
    @GetMapping("/admin_login")
    public ModelAndView adminLogin(){
        ModelAndView mav = new ModelAndView("adminLogin");
        mav.addObject("adminlogin", new OrgSignInDTO());
        return mav;
    }

    /** Sends off the Username and Access code submission for an Administrator
     *
     * @param adminlogin Form data bound to the OrgSigInDTO (in the DTO's)
     * @param bindingResult Contain the validation results of the form
     * @param model Passing the model to view the adminLogin  page (if there is a problem)
     * @return redirects the user to the Main Street or back to the Administrator page (with errors associated)
     */
    @PostMapping("/AdminCodeSubmission")
    public ModelAndView AdminAccessSubmission(
            @Valid @ModelAttribute ("adminlogin")OrgSignInDTO adminlogin,
            BindingResult bindingResult,
            Model model,
            HttpSession session
    ) {
        String Username = adminlogin.organiser_username;
        String Accesscode = adminlogin.organiser_access_code;

        if (bindingResult.hasErrors()) {
            ModelAndView mav = new ModelAndView("adminLogin", model.asMap());
            System.out.println("Validation Errors Occurred");
            return mav;
        }

        if (!loginRepository.checkOrgAcessCode(Username, Accesscode)) {
            bindingResult.rejectValue("organiser_access_code", "error.adminLogin", "Invalid Username or Access Code");
            System.out.println("Invalid Username or Access Code");
            return new ModelAndView("adminLogin", model.asMap());
        }

        UserModel user = loginRepository.findByAccessCode(Accesscode);

        if (user == null) {
            bindingResult.rejectValue("organiser_access_code", "error.adminLogin", "System Error: User not found");
            return new ModelAndView("adminLogin", model.asMap());
        }

        session.setAttribute("userId", user.getUserId());
        session.setAttribute("accessCode", user.getAccessCode());
        session.setAttribute("role", user.getRole());

        System.out.println("User logged in with role = " + user.getRole());

        return new ModelAndView("redirect:/main");
    }

    /** Loggining Out Page - When a user want to log out
     *
     * @return it returns the logout html page  when a user no longer want to use the Community Connect
     */
    @GetMapping("/logout")
    public ModelAndView logout(){
        ModelAndView mav = new ModelAndView("Logout");
        return mav;
    }
}
