package com.cardiff.comm.controller;

import com.cardiff.comm.dto.*;
import com.cardiff.comm.exception.BlockCreationException;
import com.cardiff.comm.model.BlockHierarchyModel;
import com.cardiff.comm.model.BlockModel;
import com.cardiff.comm.model.MainStreetSlot;
import com.cardiff.comm.model.NavigationBlockModel;
import com.cardiff.comm.model.OrganisationBlockModel;
import com.cardiff.comm.repository.BlockManagementRepository;
import com.cardiff.comm.repository.BlockRepository;
import com.cardiff.comm.service.BlockManagementService;
import com.cardiff.comm.service.BlockMovementService;
import com.cardiff.comm.service.BlockService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import java.util.*;
import java.util.stream.Collectors;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Slf4j
@Controller
@RequestMapping("/")
public class BlockMovementController {

    private final BlockService blockService;
    private final BlockRepository blockRepository;

    private final BlockManagementRepository blockManagementRepository;
    private final BlockManagementService blockManagementService;
    private final BlockMovementService blockMovementService;

    public BlockMovementController(BlockService blockService, BlockRepository blockRepository, BlockManagementRepository blockManagementRepository, BlockManagementService blockManagementService, BlockMovementService blockMovementService) {
        this.blockService = blockService;
        this.blockRepository = blockRepository;
        this.blockManagementRepository = blockManagementRepository;
        this.blockManagementService = blockManagementService;
        this.blockMovementService = blockMovementService;
    }

    @GetMapping("/mainstreet")
    public ModelAndView mainStreet() {
        ModelAndView mav = new ModelAndView("mainstreet-map");


        List<MainStreetSlot> streetMap = blockMovementService.generateMainStreetMap();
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
            blockMovementService.moveBlock(req.getFrom(), req.getTo(), req.getBlockName());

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

    @GetMapping("/main-blocks")
    @ResponseBody
    public List<MainStreetSlot> getMainBlocksForDropdown() {
        return blockMovementService.generateMainStreetMap();
    }


    /**
     * Endpoint to move a block inside Main Street via AJAX (drag & drop or form)
     */
    @PostMapping("/move-main-block")
    @ResponseBody
    public ResponseEntity<String> moveMainBlock(@RequestBody MoveRequest req) {
        try {
            // Call service method for moving main street block
            blockMovementService.moveBlock(
                    req.getFrom(),
                    req.getTo(),
                    req.getBlockName()
            );

            // Response message
            String message = req.getBlockName() + " moved from address "
                    + req.getFrom() + " to address " + req.getTo();

            return ResponseEntity.ok(message);

        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Unexpected error: " + e.getMessage());
        }
    }
    /** ===================== SECONDARY STREET ===================== */

    /**
     * Secondary street page - move blocks
     */
    @GetMapping("/secondarystreet")
    public ModelAndView secondaryStreet(@RequestParam(value = "navigationId", required = false) Long navigationId) {
        ModelAndView mav = new ModelAndView("secondarystreet-map");

        Long navId = (navigationId != null) ? navigationId : 1L;

        // Generate slots for the selected secondary street
        List<MainStreetSlot> secondaryBlocks = blockMovementService.generateSecondaryStreetMap(navId);

        // Fetch all secondary streets for dropdown
        List<NavigationBlockModel> secondaryStreets = blockService.getSecondaryBlocksByNavigationId(null)
                .stream()
                .filter(b -> b instanceof NavigationBlockModel)
                .map(b -> (NavigationBlockModel) b)
                .collect(Collectors.toList());

        mav.addObject("secondaryBlocks", secondaryBlocks);
        mav.addObject("secondaryStreets", secondaryStreets);
        mav.addObject("navigationId", navId);

        return mav;
    }

    /**
     * Returns all secondary blocks for a navigationId (JSON)
     * Used by the secondary street grid
     */
    @GetMapping("/secondary-blocks")
    @ResponseBody
    public List<MainStreetSlot> getSecondaryBlocks(@RequestParam Long navigationId) {
        // Return the slot objects, not just the block DTO
        return blockMovementService.generateSecondaryStreetMap(navigationId);
    }

    /**
     * Move a block inside secondary street or to another street
     */
    @PostMapping("/move-secondary-block")
    @ResponseBody
    public ResponseEntity<String> moveSecondaryBlock(@RequestBody MoveRequest req) {
        try {
            blockMovementService.moveSecondaryBlock(req.getFrom(), req.getTo(), req.getNavigationId(), req.getBlockName());
            String message = req.getBlockName() + " moved from " + req.getFrom() + " to " + req.getTo();
            return ResponseEntity.ok(message);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Unexpected error: " + e.getMessage());
        }
    }

    /**
     * Returns all blocks that belong to a specific tertiary street (navigationId)
     * Used for the dropdown that lists blocks inside a selected tertiary street
     */
    @GetMapping("/tertiary-blocks")
    @ResponseBody
    public List<MainStreetSlot> getTertiaryBlocks(@RequestParam Long navigationId) {
        return blockMovementService.generateTertiaryStreetMap(navigationId);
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
        List<MainStreetSlot> streetMap = blockMovementService.generateTertiaryStreetMap(navId);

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
            blockMovementService.moveTertiaryBlock(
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

            blockMovementService.moveBlockInStreet(blockId, fromStreet, fromAddress, toStreet, toAddress, navigationId, blockName);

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
                blockMovementService.generateMainStreetMap().forEach(slot -> {
                    if (slot.isValidMove()) {
                        Map<String, Object> s = new HashMap<>();
                        s.put("address", slot.getAddress());
                        result.add(s);
                    }
                });
                break;

            case "SECONDARY":
                if (navigationId == null) throw new IllegalArgumentException("navigationId is required for Secondary Street");
                blockMovementService.generateSecondaryStreetMap(navigationId).forEach(slot -> {
                    if (slot.isValidMove()) {
                        Map<String, Object> s = new HashMap<>();
                        s.put("address", slot.getAddress());
                        result.add(s);
                    }
                });
                break;

            case "TERTIARY":
                if (navigationId == null) throw new IllegalArgumentException("navigationId is required for Tertiary Street");
                blockMovementService.generateTertiaryStreetMap(navigationId).forEach(slot -> {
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
        return blockMovementService.getAllSecondaryStreets();
    }

    @GetMapping("/tertiary-streets")
    @ResponseBody
    public List<BlockDTO> tertiaryStreets() {
        return blockMovementService.getAllTertiaryStreets();
    }

    @GetMapping("/secondary-street-slots")
    @ResponseBody
    public List<MainStreetSlot> getSecondaryStreetSlots(@RequestParam Long navigationId) {
        return blockMovementService.generateSecondaryStreetMap(navigationId);
    }

    @GetMapping("/api/blocks/latest-id")
    public ResponseEntity<String> getLatestBlockId() {
        Optional<String> lastId = blockManagementRepository.retrieveLastInsertId();

        if (lastId.isEmpty() || "0".equals(lastId.get())) {
            System.out.println("LAST_INSERT_ID() returned null or 0, using fallback.");
            Optional<String> fallbackId = blockManagementRepository.getLatestBlockIdFallback();
            return fallbackId.map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(""));
        }

        return ResponseEntity.ok(lastId.get());
    }

    @GetMapping("/api/blocks/latest-address")
    public ResponseEntity<String> getLatestBlockAddress(@RequestParam String navId) {

        BlockPositionDTO lastBlock = blockManagementRepository.findLastBlockPosition(navId);

        System.out.println("Debug: lastBlock retrieved from DB -> " + lastBlock);

        if (lastBlock == null) {
            System.out.println("No blocks found for navId: " + navId + ", returning empty string");
            return ResponseEntity.ok("");
        }

        StringBuilder address = new StringBuilder();
        address.append(lastBlock.getNs());

        if (lastBlock.getNr() != null) {
            address.append(lastBlock.getNr());
            if (lastBlock.getNl() != null) {
                address.append(lastBlock.getNl());
            }
        }

        System.out.println("Returning latest address: " + address.toString());
        return ResponseEntity.ok(address.toString());
    }


    /**=======================ADMINISTRATOR MOVEBLOCK======================*****/
    @GetMapping("/move-blocks")
    public ModelAndView moveBlocksPage(
            @RequestParam(value = "navigationId", required = false) Long navigationId) {

        ModelAndView mav = new ModelAndView("moveBlocks");

        // MAIN STREET
        List<MainStreetSlot> mainStreetMap = blockMovementService.generateMainStreetMap();
        List<BlockModel> mainBlocks = blockService.getMainBlocks();

        // Use default navId if none provided
        Long navId = (navigationId != null) ? navigationId : 1L;

        // SECONDARY STREET (REAL DATA)
        List<MainStreetSlot> secondaryBlocks = blockMovementService.generateSecondaryStreetMap(navId);

        List<NavigationBlockModel> secondaryStreets =
                blockService.getSecondaryBlocksByNavigationId(null)
                        .stream()
                        .map(b -> (NavigationBlockModel) b)
                        .collect(Collectors.toList());

        // TERTIARY STREET - now mirrors secondary street format
        List<MainStreetSlot> tertiaryBlocks = blockMovementService.generateTertiaryStreetMap(navId);

        List<BlockDTO> tertiaryStreets = blockMovementService.getAllTertiaryStreets(); // for dropdown

        mav.addObject("mainBlocks", mainBlocks);
        mav.addObject("streetMap", mainStreetMap);

        mav.addObject("secondaryBlocks", secondaryBlocks);
        mav.addObject("secondaryStreets", secondaryStreets);
        mav.addObject("navigationId", navId);

        mav.addObject("tertiaryBlocks", tertiaryBlocks); // for grid display
        mav.addObject("tertiaryStreets", tertiaryStreets); // for dropdown

        return mav;
    }

    /**=======================ORGANISER MOVEBLOCK======================*****/
    @GetMapping("/move-blocks-organiser")
    public ModelAndView moveBlocksOrganiser(
            @RequestParam(value = "navigationId", required = false) Long navigationId) {

        ModelAndView mav = new ModelAndView("moveBlocksOrganiser");

        // MAIN STREET
        List<MainStreetSlot> mainStreetMap = blockMovementService.generateMainStreetMap();
        List<BlockModel> mainBlocks = blockService.getMainBlocks();

        // Use default navId if none provided
        Long navId = (navigationId != null) ? navigationId : 1L;

        // SECONDARY STREET (REAL DATA)
        List<MainStreetSlot> secondaryBlocks = blockMovementService.generateSecondaryStreetMap(navId);

        List<NavigationBlockModel> secondaryStreets =
                blockService.getSecondaryBlocksByNavigationId(null)
                        .stream()
                        .map(b -> (NavigationBlockModel) b)
                        .collect(Collectors.toList());

        // TERTIARY STREET - now mirrors secondary street format
        List<MainStreetSlot> tertiaryBlocks = blockMovementService.generateTertiaryStreetMap(navId);

        List<BlockDTO> tertiaryStreets = blockMovementService.getAllTertiaryStreets(); // for dropdown

        mav.addObject("mainBlocks", mainBlocks);
        mav.addObject("streetMap", mainStreetMap);

        mav.addObject("secondaryBlocks", secondaryBlocks);
        mav.addObject("secondaryStreets", secondaryStreets);
        mav.addObject("navigationId", navId);

        mav.addObject("tertiaryBlocks", tertiaryBlocks); // for grid display
        mav.addObject("tertiaryStreets", tertiaryStreets); // for dropdown

        return mav;
    }
}
