package com.cardiff.comm.controller;

import com.cardiff.comm.model.BlockHierarchyModel;
import com.cardiff.comm.model.BlockModel;
import com.cardiff.comm.model.OrganisationBlockModel;

import com.cardiff.comm.service.BlockService;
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

    /**
     * Index page - Displays Main Street
     * GET /
     * @return ModelAndView containing main blocks and view name
     */
    @GetMapping("/")
    public ModelAndView home() {
        ModelAndView mav = new ModelAndView("index");
        List<BlockModel> mainBlocks = blockService.getMainBlocks();
        mav.addObject("mainBlocks", mainBlocks);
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
     * Editing Organisation Block page - Add and Modify organisation blocks
     * GET /block-editor
     */
    @GetMapping("/block-editor")
    public ModelAndView blockEditor() {
        ModelAndView mav = new ModelAndView("block-editor");
        List<BlockHierarchyModel> hierarchyList = blockService.getBlockHierarchyList();
        mav.addObject("hierarchyList", hierarchyList);
        return mav;
    }

    /**
     * Handles block creation form submission
     * Receives organisation details and displays confirmation page from user
     * TODO: Add database insert logic
     */
    @PostMapping("/block-editor")
    public ModelAndView createBlock(
            @RequestParam String title,
            @RequestParam String description,
            @RequestParam(required = false) String mainCategory,
            @RequestParam(required = false) String mainNavId,
            @RequestParam(required = false) String subCategory,
            @RequestParam(required = false) String subNavId,
            @RequestParam String mainPosition,
            @RequestParam String subPosition,
            @RequestParam String svgData,
            @RequestParam(required = false) String instagram,
            @RequestParam(required = false) String facebook,
            @RequestParam String address,
            @RequestParam(required = false) String weeklyPromo,
            @RequestParam(required = false) String dailyPromo
    ) {
        ModelAndView mav = new ModelAndView("block-editor-result");

        String position = subPosition != null && !subPosition.isEmpty() ? subPosition : mainPosition;
        mav.addObject("businessId", position + "-" + title);
        mav.addObject("title", title);
        mav.addObject("description", description);
        mav.addObject("mainCategory", mainCategory);
        mav.addObject("mainNavId", mainNavId);
        mav.addObject("subCategory", subCategory);
        mav.addObject("subNavId", subNavId);
        mav.addObject("svgData", svgData);
        mav.addObject("instagram", instagram);
        mav.addObject("facebook", facebook);
        mav.addObject("address", address);
        mav.addObject("weeklyPromo", weeklyPromo);
        mav.addObject("dailyPromo", dailyPromo);

        return mav;
    }
}

