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

import org.springframework.web.servlet.mvc.support.RedirectAttributes;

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
    private final BlockRepository blockRepository;
    private final BlockManagementRepository blockManagementRepository;

    private final BlockManagementService blockManagementService;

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
     * Editing Organisation Block page - Add and Modify organisation blocks
     * GET /block-editor
     */
    @GetMapping("/block-editor")
    public ModelAndView blockEditor() {
        ModelAndView mav = new ModelAndView("blockEditor");
        List<BlockHierarchyModel> hierarchyList = blockManagementService.getBlockHierarchyList();
        mav.addObject("hierarchyList", hierarchyList);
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

    /**
     * Handles block creation form submission
     * Receives organisation details and displays confirmation page from user
     */
    @PostMapping("/block-editor/nav")
    public ModelAndView createNavigationBlock(
            @RequestParam(required = false) String mainCategory,
            @RequestParam(required = false) String mainNavId,
            @RequestParam(required = false) String subNavId,
            @RequestParam("nav.title") String navTitle,
            @RequestParam("nav.svgData") String navSvgData,

            @RequestParam("firstOrg.title") String firstOrgTitle,
            @RequestParam("firstOrg.description") String firstOrgDescription,
            @RequestParam("firstOrg.svgData") String firstOrgSvgData,
            @RequestParam("firstOrg.address") String firstOrgAddress,
            @RequestParam(value = "firstOrg.instagram", required = false) String firstOrgInstagram,
            @RequestParam(value = "firstOrg.facebook", required = false) String firstOrgFacebook,
            @RequestParam(value = "firstOrg.weeklyPromo", required = false) String firstOrgWeeklyPromo,
            @RequestParam(value = "firstOrg.dailyPromo", required = false) String firstOrgDailyPromo,

            @RequestParam("secondOrg.title") String secondOrgTitle,
            @RequestParam("secondOrg.description") String secondOrgDescription,
            @RequestParam("secondOrg.svgData") String secondOrgSvgData,
            @RequestParam("secondOrg.address") String secondOrgAddress,
            @RequestParam(value = "secondOrg.instagram", required = false) String secondOrgInstagram,
            @RequestParam(value = "secondOrg.facebook", required = false) String secondOrgFacebook,
            @RequestParam(value = "secondOrg.weeklyPromo", required = false) String secondOrgWeeklyPromo,
            @RequestParam(value = "secondOrg.dailyPromo", required = false) String secondOrgDailyPromo,

            RedirectAttributes redirectAttributes
    ) {
        String navDescription = (subNavId == null || subNavId.isEmpty())
                ? navTitle + " category"
                : "Under " + mainCategory;

        NavigationBlockDTO navDto = NavigationBlockDTO.builder()
                .title(navTitle)
                .description(navDescription)
                .svgData(navSvgData)
                .build();

        String currentNavId = (subNavId == null || subNavId.isEmpty()) ? mainNavId : subNavId;
        String targetId;

        try {
            targetId = blockManagementService.createNavigationBlock(navDto, currentNavId);
            redirectAttributes.addFlashAttribute("successMessage", "Navigation Block created successfully!");
        } catch (BlockCreationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to create block: " + e.getMessage());
            return new ModelAndView("redirect:/block-editor");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "An unexpected error occurred");
            return new ModelAndView("redirect:/block-editor");
        }

        OrganisationBlockDTO firstOrg = OrganisationBlockDTO.builder()
                .title(firstOrgTitle)
                .description(firstOrgDescription)
                .svgData(firstOrgSvgData)
                .address(firstOrgAddress)
                .instagram(firstOrgInstagram)
                .facebook(firstOrgFacebook)
                .weeklyPromo(firstOrgWeeklyPromo)
                .dailyPromo(firstOrgDailyPromo)
                .build();

        try {
            blockManagementService.createOrganisationBlock(firstOrg, targetId);
            redirectAttributes.addFlashAttribute("successMessage", "First Organisation Block created successfully!");
        } catch (BlockCreationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to create block: " + e.getMessage());
            return new ModelAndView("redirect:/block-editor");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "An unexpected error occurred");
            return new ModelAndView("redirect:/block-editor");
        }

        OrganisationBlockDTO secondOrg = OrganisationBlockDTO.builder()
                .title(secondOrgTitle)
                .description(secondOrgDescription)
                .svgData(secondOrgSvgData)
                .address(secondOrgAddress)
                .instagram(secondOrgInstagram)
                .facebook(secondOrgFacebook)
                .weeklyPromo(secondOrgWeeklyPromo)
                .dailyPromo(secondOrgDailyPromo)
                .build();

        try {
            blockManagementService.createOrganisationBlock(secondOrg, targetId);
            redirectAttributes.addFlashAttribute("successMessage", "Second Organisation Block created successfully!");
        } catch (BlockCreationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to create block: " + e.getMessage());
            return new ModelAndView("redirect:/block-editor");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "An unexpected error occurred");
            return new ModelAndView("redirect:/block-editor");
        }

        return new ModelAndView("redirect:/main");
    }

    /**
     * Handles block creation form submission
     * Receives organisation details and displays confirmation page from user
     */
    @PostMapping("/block-editor/org")
    public ModelAndView createOrganisationBlock(
            @RequestParam(required = false) String mainNavId,
            @RequestParam(required = false) String subNavId,
            @RequestParam("org.title") String title,
            @RequestParam("org.description") String description,
            @RequestParam("org.svgData") String svgData,
            @RequestParam("org.address") String address,
            @RequestParam(value = "org.instagram", required = false) String instagram,
            @RequestParam(value = "org.facebook", required = false) String facebook,
            @RequestParam(value = "org.weeklyPromo", required = false) String weeklyPromo,
            @RequestParam(value = "org.dailyPromo", required = false) String dailyPromo,
            RedirectAttributes redirectAttributes
    ) {
        OrganisationBlockDTO orgData = OrganisationBlockDTO.builder()
                .title(title)
                .description(description)
                .svgData(svgData)
                .address(address)
                .instagram(instagram)
                .facebook(facebook)
                .weeklyPromo(weeklyPromo)
                .dailyPromo(dailyPromo)
                .build();

        String finalNavId = (subNavId == null || subNavId.isEmpty()) ? mainNavId : subNavId;

        try {
            blockManagementService.createOrganisationBlock(orgData, finalNavId);
            redirectAttributes.addFlashAttribute("successMessage", "Block created successfully!");
        } catch (BlockCreationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to create block: " + e.getMessage());
            return new ModelAndView("redirect:/block-editor");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "An unexpected error occurred");
            return new ModelAndView("redirect:/block-editor");
        }

        return new ModelAndView("redirect:/main");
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
    @GetMapping("/main-blocks")
    @ResponseBody
    public List<MainStreetSlot> getMainBlocksForDropdown() {
        return blockService.generateMainStreetMap();
    }


    /**
     * Endpoint to move a block inside Main Street via AJAX (drag & drop or form)
     */
    @PostMapping("/move-main-block")
    @ResponseBody
    public ResponseEntity<String> moveMainBlock(@RequestBody MoveRequest req) {
        try {
            // Call service method for moving main street block
            blockService.moveBlock(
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
        List<MainStreetSlot> secondaryBlocks = blockService.generateSecondaryStreetMap(navId);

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
        return blockService.generateSecondaryStreetMap(navigationId);
    }


    /**
     * Move a block inside secondary street or to another street
     */
    @PostMapping("/move-secondary-block")
    @ResponseBody
    public ResponseEntity<String> moveSecondaryBlock(@RequestBody MoveRequest req) {
        try {
            blockService.moveSecondaryBlock(req.getFrom(), req.getTo(), req.getNavigationId(), req.getBlockName());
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
        return blockService.generateTertiaryStreetMap(navigationId);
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

    @GetMapping("/secondary-street-slots")
    @ResponseBody
    public List<MainStreetSlot> getSecondaryStreetSlots(@RequestParam Long navigationId) {
        return blockService.generateSecondaryStreetMap(navigationId);
    }

    @GetMapping("/api/blocks/latest-id")
    public ResponseEntity<String> getLatestBlockId() {
        Optional<String> lastId = blockManagementRepository.retrieveLastInsertId();

        System.out.println("Debug: lastId retrieved from DB -> " + lastId);

        return lastId
                .map(id -> {
                    System.out.println("Returning ID: " + id);
                    return ResponseEntity.ok(id);
                })
                .orElseGet(() -> {
                    System.out.println("No ID found, returning 404");
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body("");
                });
    }

    @GetMapping("/api/blocks/latest-address")
    public ResponseEntity<String> getLatestBlockAddress(@RequestParam String navId) {
        BlockPositionDTO lastBlock = blockManagementRepository.findLastBlockPosition(navId);

        System.out.println("Debug: lastBlock retrieved from DB -> " + lastBlock);

        if (lastBlock != null) {
            String ns = lastBlock.getNs();              // always non-null
            String nr = lastBlock.getNr();              // can be null
            String nl = lastBlock.getNl();              // can be null, but only if NR is null

            // Combine NS, NR, NL safely
            String latestAddress;
            if (nr == null) {
                latestAddress = ns;                     // only NS
            } else {
                latestAddress = ns + nr + (nl != null ? nl : "");
            }

            System.out.println("Returning latest address: " + latestAddress);
            return ResponseEntity.ok(latestAddress);
        } else {
            System.out.println("No blocks found for navId: " + navId + ", returning empty string");
            return ResponseEntity.ok(""); // Street is empty
        }
    }



    /**=======================ADMIN MOVEBLOCK======================*****/
    @GetMapping("/move-blocks")
    public ModelAndView moveBlocksPage(
            @RequestParam(value = "navigationId", required = false) Long navigationId) {

        ModelAndView mav = new ModelAndView("moveBlocks");

        // MAIN STREET
        List<MainStreetSlot> mainStreetMap = blockService.generateMainStreetMap();
        List<BlockModel> mainBlocks = blockService.getMainBlocks();

        // Use default navId if none provided
        Long navId = (navigationId != null) ? navigationId : 1L;

        // SECONDARY STREET (REAL DATA)
        List<MainStreetSlot> secondaryBlocks = blockService.generateSecondaryStreetMap(navId);

        List<NavigationBlockModel> secondaryStreets =
                blockService.getSecondaryBlocksByNavigationId(null)
                        .stream()
                        .map(b -> (NavigationBlockModel) b)
                        .collect(Collectors.toList());

        // TERTIARY STREET - now mirrors secondary street format
        List<MainStreetSlot> tertiaryBlocks = blockService.generateTertiaryStreetMap(navId);

        List<BlockDTO> tertiaryStreets = blockService.getAllTertiaryStreets(); // for dropdown

        mav.addObject("mainBlocks", mainBlocks);
        mav.addObject("streetMap", mainStreetMap);

        mav.addObject("secondaryBlocks", secondaryBlocks);
        mav.addObject("secondaryStreets", secondaryStreets);
        mav.addObject("navigationId", navId);

        mav.addObject("tertiaryBlocks", tertiaryBlocks); // for grid display
        mav.addObject("tertiaryStreets", tertiaryStreets); // for dropdown

        return mav;
    }

    /**=======================ADMIN MOVEBLOCK======================*****/
    @GetMapping("/move-blocks-organiser")
    public ModelAndView moveBlocksOrganiser(
            @RequestParam(value = "navigationId", required = false) Long navigationId) {

        ModelAndView mav = new ModelAndView("moveBlocksOrganiser");

        // MAIN STREET
        List<MainStreetSlot> mainStreetMap = blockService.generateMainStreetMap();
        List<BlockModel> mainBlocks = blockService.getMainBlocks();

        // Use default navId if none provided
        Long navId = (navigationId != null) ? navigationId : 1L;

        // SECONDARY STREET (REAL DATA)
        List<MainStreetSlot> secondaryBlocks = blockService.generateSecondaryStreetMap(navId);

        List<NavigationBlockModel> secondaryStreets =
                blockService.getSecondaryBlocksByNavigationId(null)
                        .stream()
                        .map(b -> (NavigationBlockModel) b)
                        .collect(Collectors.toList());

        // TERTIARY STREET - now mirrors secondary street format
        List<MainStreetSlot> tertiaryBlocks = blockService.generateTertiaryStreetMap(navId);

        List<BlockDTO> tertiaryStreets = blockService.getAllTertiaryStreets(); // for dropdown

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

