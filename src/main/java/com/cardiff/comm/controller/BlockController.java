package com.cardiff.comm.controller;

import com.cardiff.comm.dto.BlockDTO;
import com.cardiff.comm.dto.MoveRequest;
import com.cardiff.comm.model.BlockModel;
import com.cardiff.comm.model.MainStreetSlot;
import com.cardiff.comm.model.NavigationBlockModel;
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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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



    @GetMapping("/mainstreet")
    public ModelAndView mainStreet() {
        ModelAndView mav = new ModelAndView("mainstreet-map");

        List<MainStreetSlot> streetMap = blockService.generateMainStreetMap();
        List<BlockModel> mainBlocks = blockService.getMainBlocks();

        // Fetch all secondary streets (navigation blocks)
        List<NavigationBlockModel> secondaryStreets = blockService.getSecondaryBlocksByNavigationId(null).stream()
                .filter(b -> b instanceof NavigationBlockModel)
                .map(b -> (NavigationBlockModel) b)
                .collect(Collectors.toList());

        mav.addObject("streetMap", streetMap);
        mav.addObject("mainBlocks", mainBlocks);
        mav.addObject("secondaryStreets", secondaryStreets);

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
            // Call service with blockName for proper logging/debugging
            blockService.moveBlock(req.getFrom(), req.getTo(), req.getBlockName());

            // Response message with block display name
            String message = req.getBlockName() + " has been moved from address "
                    + req.getFrom() + " to address " + req.getTo();

            return ResponseEntity.ok(message);

        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Unexpected error");
        }
    }


    /**
     * SECONDARY STREET PAGE DEALING WITH MOVING BLOCKS
     */
    @GetMapping("/secondarystreet")
    public ModelAndView secondaryStreet(@RequestParam(value = "navigationId", required = false) Long navigationId) {
        ModelAndView mav = new ModelAndView("secondarystreet-map");

        // Use provided navigationId or fallback to default
        Long navId = (navigationId != null) ? navigationId : 1L;

        // Generate secondary street slots with block info
        List<MainStreetSlot> secondaryBlocks = blockService.generateSecondaryStreetMap(navId);

        // Fetch all secondary streets (for the dropdown in the fragment)
        List<NavigationBlockModel> secondaryStreets = blockService.getSecondaryBlocksByNavigationId(null).stream()
                .filter(b -> b instanceof NavigationBlockModel)
                .map(b -> (NavigationBlockModel) b)
                .collect(Collectors.toList());

        // Add attributes for Thymeleaf fragment
        mav.addObject("secondaryBlocks", secondaryBlocks);
        mav.addObject("secondaryStreets", secondaryStreets);
        mav.addObject("navigationId", navId);

        return mav;
    }

    /**
     * Returns all blocks that belong to a specific secondary street (navigationId)
     * Used for the dropdown that lists blocks inside a selected secondary street
     */
    @GetMapping("/secondary-blocks")
    @ResponseBody
    public List<BlockModel> getSecondaryBlocks(@RequestParam Long navigationId) {
        return blockService.getSecondaryBlocksByNavigationId(navigationId);
    }


    /** Dealing with moving secondary blocks */
    @PostMapping("/move-secondary-block")
    @ResponseBody
    public ResponseEntity<String> moveSecondaryBlock(@RequestBody MoveRequest req) {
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

    @PostMapping("/move-block-cross-street")
    public ResponseEntity<String> moveBlockCrossStreet(@RequestBody Map<String, Object> body) {
        try {
            Long blockId = Long.valueOf(body.get("blockId").toString());
            String fromStreet = body.get("fromStreet").toString();
            int fromAddress = Integer.parseInt(body.get("fromAddress").toString());
            String toStreet = body.get("toStreet").toString();
            int toAddress = Integer.parseInt(body.get("toAddress").toString());
            Long navigationId = body.get("navigationId") != null
                    ? Long.valueOf(body.get("navigationId").toString())
                    : null;
            String blockName = body.get("blockName").toString();

            blockService.moveBlockToStreet(blockId, fromStreet, fromAddress, toStreet, toAddress, navigationId, blockName);

            return ResponseEntity.ok("Block " + blockName + " moved to " + toStreet + " address " + toAddress);
        } catch (Exception e) {
            return ResponseEntity.status(org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(e.getMessage());
        }
    }

    @GetMapping("/available-slots")
    @ResponseBody
    public List<Map<String, Object>> getAvailableSlots(@RequestParam String street,
                                                       @RequestParam(required = false) Long navigationId) {
        List<Map<String, Object>> result = new ArrayList<>();

        switch (street.toUpperCase()) {
            case "MAIN":
                blockService.generateMainStreetMap().forEach(slot -> {
                    if (slot.isValidMove()) {
                        Map<String, Object> s = new HashMap<>();
                        s.put("address", slot.getAddress());
                        result.add(s);
                    }
                });
                break;

            case "SECONDARY":
                if (navigationId == null) throw new IllegalArgumentException("navigationId is required for Secondary Street");
                blockService.generateSecondaryStreetMap(navigationId).forEach(slot -> {
                    if (slot.isValidMove()) {
                        Map<String, Object> s = new HashMap<>();
                        s.put("address", slot.getAddress());
                        result.add(s);
                    }
                });
                break;

            case "TERTIARY":
                if (navigationId == null) throw new IllegalArgumentException("navigationId is required for Tertiary Street");
                blockService.generateTertiaryStreetMap(navigationId).forEach(slot -> {
                    if (slot.isValidMove()) {
                        Map<String, Object> s = new HashMap<>();
                        s.put("address", slot.getAddress());
                        result.add(s);
                    }
                });
                break;

            default:
                throw new IllegalArgumentException("Unknown street: " + street);
        }

        return result;
    }

    @GetMapping("/secondary-streets")
    @ResponseBody
    public List<BlockDTO> secondaryStreets() {
        return blockService.getAllSecondaryStreets();
    }

    @GetMapping("/tertiary-streets")
    @ResponseBody
    public List<BlockDTO> tertiaryStreets() {
        return blockService.getAllTertiaryStreets();
    }


    /**=======================MAIN MOVEBLOCK======================*****/
    @GetMapping("/move-blocks")
    public ModelAndView moveBlocksPage() {

       // System.out.println("===== DEBUG: Loading moveBlocks page =====");

        ModelAndView mav = new ModelAndView("moveBlocks");

        List<BlockModel> mainBlocks = blockService.getMainBlocks();
       // System.out.println("MAIN BLOCKS: " + mainBlocks.size());
        //mainBlocks.forEach(b -> System.out.println(" - " + b.getBlockId() + " | " + b.getDisplayName()));

        List<MainStreetSlot> secondaryBlocks = blockService.generateSecondaryStreetMap(1L);
        //System.out.println("SECONDARY STREET BLOCKS: " + secondaryBlocks.size());
       // secondaryBlocks.forEach(b ->
               // System.out.println(" - Address: " + b.getAddress() + " | Block: " + (b.getBlock() != null ? b.getBlock().getDisplayName() : "EMPTY"))
       // );

        List<MainStreetSlot> tertiaryBlocks = blockService.generateTertiaryStreetMap(1L);
      //  System.out.println("TERTIARY STREET BLOCKS: " + tertiaryBlocks.size());
       // tertiaryBlocks.forEach(b ->
          //      System.out.println(" - Address: " + b.getAddress() + " | Block: " + (b.getBlock() != null ? b.getBlock().getDisplayName() : "EMPTY"))
      //  );

        List<NavigationBlockModel> secondaryStreets = blockService.getSecondaryBlocksByNavigationId(null)
                .stream()
                .filter(b -> b instanceof NavigationBlockModel)
                .map(b -> (NavigationBlockModel) b)
                .collect(Collectors.toList());

        //System.out.println("SECONDARY STREET LIST:");
       // secondaryStreets.forEach(s ->
              //  System.out.println(" - " + s.getBlockId() + " | " + s.getDisplayName())
      //  );

        mav.addObject("mainBlocks", mainBlocks);
        mav.addObject("secondaryBlocks", secondaryBlocks);
        mav.addObject("tertiaryBlocks", tertiaryBlocks);
        mav.addObject("secondaryStreets", secondaryStreets);

        return mav;
    }
}

