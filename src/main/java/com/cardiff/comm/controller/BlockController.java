package com.cardiff.comm.controller;

import com.cardiff.comm.dto.MoveRequest;
import com.cardiff.comm.model.BlockModel;
import com.cardiff.comm.model.MainStreetSlot;
import com.cardiff.comm.model.OrganisationBlockModel;

import com.cardiff.comm.service.BlockService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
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
     * MainStreet page
     */
    @GetMapping("/mainstreet")
    public ModelAndView mainStreet() {
        ModelAndView mav = new ModelAndView("mainstreet-map");
        List<MainStreetSlot> map = blockService.generateMainStreetMap();
        mav.addObject("streetMap", map);
        return mav;
    }

    /**
     * Endpoint to move a block via AJAX
     * Works for both drag/drop and dropdown form
     */
    @PostMapping("/move-block")
    @ResponseBody
    public ResponseEntity<String> moveBlock(@RequestBody MoveRequest req) {
        try {
            blockService.moveBlock(req.getFrom(), req.getTo());

            // Use block display name instead of generic "Block"
            String message = req.getBlockName() + " has been moved from address " + req.getFrom() + " to address " + req.getTo();

            return ResponseEntity.ok(message);

        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Unexpected error");
        }
    }

    /**
     * SECONDARY STREET PAGE DEALING FOR MOVING BLOCKS
     */
    @GetMapping("/secondarystreet")
    public ModelAndView secondaryStreet(@RequestParam(value = "navigationId", required = false) Long navigationId) {
        ModelAndView mav = new ModelAndView("secondarystreet-map");

        // Use provided navigationId or fallback to default
        Long navId = (navigationId != null) ? navigationId : 1L;

        // Use service method to generate MainStreetSlot objects with BlockDTO inside
        List<MainStreetSlot> streetMap = blockService.generateSecondaryStreetMap(navId);

        mav.addObject("secondaryBlocks", streetMap);
        mav.addObject("navigationId", navId);

        return mav;
    }

    /** Dealing with moving secondary blocks */
    @PostMapping("/move-secondary-block")
    @ResponseBody
    public ResponseEntity<String> moveSecondaryBlock(@RequestBody MoveRequest req) {
        System.out.println("DEBUG: moveSecondaryBlock called with navigationId = " + req.getNavigationId()
                + ", from=" + req.getFrom() + ", to=" + req.getTo() + ", blockName=" + req.getBlockName());
        try {
            // Call service
            blockService.moveSecondaryBlock(req.getFrom(), req.getTo(), req.getNavigationId(), req.getBlockName());

            String message = req.getBlockName() + " moved from " + req.getFrom() + " to " + req.getTo();
            return ResponseEntity.ok(message);

        } catch (IllegalArgumentException | IllegalStateException e) {
            e.printStackTrace();  // Log stack trace for debugging
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();  // Log full exception for debugging
            return ResponseEntity.internalServerError().body("Unexpected error: " + e.getMessage());
        }
    }

    /**
     * TERTIARY STREET PAGE FOR MOVING BLOCKS
     */
    @GetMapping("/tertiarystreet")
    public ModelAndView tertiaryStreet(@RequestParam(value = "navigationId", required = false) Long navigationId) {
        ModelAndView mav = new ModelAndView("tertiarystreet-map");

        // Use provided navigationId or fallback to default
        Long navId = (navigationId != null) ? navigationId : 1L;

        // Use service method to generate MainStreetSlot objects with BlockDTO inside
        List<MainStreetSlot> streetMap = blockService.generateTertiaryStreetMap(navId);

        mav.addObject("tertiaryBlocks", streetMap);
        mav.addObject("navigationId", navId);

        return mav;
    }

    /**
     * Dealing with moving tertiary blocks
     */
    @PostMapping("/move-tertiary-block")
    @ResponseBody
    public ResponseEntity<String> moveTertiaryBlock(@RequestBody MoveRequest req) {
        System.out.println("DEBUG: moveTertiaryBlock called with navigationId = "
                + req.getNavigationId()
                + ", from=" + req.getFrom()
                + ", to=" + req.getTo()
                + ", blockName=" + req.getBlockName());

        try {
            // Call service
            blockService.moveTertiaryBlock(
                    req.getFrom(),
                    req.getTo(),
                    req.getNavigationId(),
                    req.getBlockName()
            );

            String message = req.getBlockName()
                    + " moved from " + req.getFrom()
                    + " to " + req.getTo();

            return ResponseEntity.ok(message);

        } catch (IllegalArgumentException | IllegalStateException e) {
            e.printStackTrace();  // Log stack trace for debugging
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();  // Log full exception for debugging
            return ResponseEntity.internalServerError().body("Unexpected error: " + e.getMessage());
        }
    }

}

