package com.cardiff.comm.controller;

import com.cardiff.comm.model.BlockModel;
import com.cardiff.comm.model.OrganisationBlockModel;

import com.cardiff.comm.repository.BlockRepository;
import com.cardiff.comm.service.BlockService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import java.util.List;

/**
 * Controller for handling block-related web requests
 * Handles user web requests and returns appropriate views
 */
@Slf4j
@Controller
@RequestMapping("/")
@RequiredArgsConstructor
public class BlockController {
    private final BlockService blockService;
    private final BlockRepository blockRepository;

    /**
     * Main page - Displays Main Street
     * GET /main
     * @param session HttpSession for role attribution
     * @return ModelAndView containing main blocks and view name
     */
    @GetMapping("/main")
    public ModelAndView home(HttpSession session) {
        ModelAndView mav = new ModelAndView("mainStreet");
        List<BlockModel> mainBlocks = blockService.getMainBlocks();
        mav.addObject("mainBlocks", mainBlocks);
        String role = (String) session.getAttribute("role");
        mav.addObject("role", role);
        return mav;
    }

    /**
     * Handles GET requests to the /secondary page.
     * Retrieves all secondary street blocks for the given navigationId
     * and passes them to the "secondary" view for rendering.
     */
    @GetMapping("/secondary")
    public ModelAndView secondary(@RequestParam("navigationId") Long navigationId) {
        ModelAndView mav = new ModelAndView("secondary");

        // Fetch all secondary blocks for this navigationId
        List<BlockModel> secondaryBlocks = blockService.getSecondaryBlocksByNavigationId(navigationId);



        // Add blocks and navigationId to the view
        mav.addObject("secondaryBlocks", secondaryBlocks);
        mav.addObject("navigationId", navigationId);

        return mav;
    }

    /**
     * Returns organisation block details as JSON for the info panel.
     * Called via AJAX when an organisation block is clicked.
     */
    @GetMapping("/organisation/{id}")
    @ResponseBody
    public OrganisationBlockModel getOrganisation(@PathVariable Long id) {
        return blockService.getOrganisationByBlockId(id);
    }

    @GetMapping("/tertiary")
    public  ModelAndView tertiary(@RequestParam("navigationId") Long navigationId) {
        ModelAndView mav = new ModelAndView("tertiary");
        List<BlockModel> tertiaryBlocks = blockService.getNavigationTertiaryBlocks(navigationId);
        mav.addObject("tertiaryBlocks", tertiaryBlocks);
        return mav;
    }

    /**
     * View all Organisations
     *
     * Retrieves all organisations and their information from the database and sends it to the ViewAllOrgs.html page
     *
     * @return All organisations
     */
    @GetMapping("/ViewAllOrgs")
    public ModelAndView ViewAllOrgs() {
        ModelAndView mav = new ModelAndView("ViewAllOrgs");
        mav.addObject("organisations", blockRepository.findAllOrganisations());
        return mav;
    }

    /**
     * Delete Organisation
     *
     * Deletes an organisation based on its block ID
     *
     * @param blockId ID of the block to be deleted
     * @return Redirects back to the ViewAllOrgs.html page
     */
    @PostMapping("/organisation/delete")
    public String deleteOrganisation(@RequestParam("blockId") Long blockId) {
        blockRepository.deleteOrganisationById(blockId);
        return "redirect:/ViewAllOrgs";
    }
}

