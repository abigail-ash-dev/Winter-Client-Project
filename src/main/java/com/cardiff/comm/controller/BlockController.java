package com.cardiff.comm.controller;

import com.cardiff.comm.dto.*;
import com.cardiff.comm.dto.BlockDTO;
import com.cardiff.comm.dto.NavigationBlockDTO;
import com.cardiff.comm.dto.OrganisationBlockDTO;
import com.cardiff.comm.exception.BlockCreationException;
import com.cardiff.comm.model.BlockHierarchyModel;
import com.cardiff.comm.dto.BlockDTO;
import com.cardiff.comm.dto.MoveRequest;
import com.cardiff.comm.model.BlockModel;
import com.cardiff.comm.model.MainStreetSlot;
import com.cardiff.comm.model.NavigationBlockModel;
import com.cardiff.comm.model.OrganisationBlockModel;
import com.cardiff.comm.repository.BlockManagementRepository;
import com.cardiff.comm.repository.BlockRepository;
import com.cardiff.comm.service.BlockManagementService;
import com.cardiff.comm.service.BlockMovementService;
import com.cardiff.comm.service.BlockService;
import com.cardiff.comm.utils.BlockValidationUtils;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import java.util.ArrayList;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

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
    private final BlockRepository blockRepository;
    private final BlockManagementRepository blockManagementRepository;

    private final BlockManagementService blockManagementService;
    private final BlockMovementService blockMovementService;

    private final BlockValidationUtils blockValidation;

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
     * View All Organisation (Organiser Version)
     *
     * Retrieves all organisations of an organiser
     *
     * @param session Used to get the ID and the Role
     * @return All Organisation of an organiser
     */
    @GetMapping("/viewOrgBlocks_Organiser")
    public ModelAndView viewOrgBlocksOrganiser(HttpSession session) {
        ModelAndView mav = new ModelAndView("viewOrgBlocks_Organiser"); // Points to the simplified HTML file
        Long userId = (Long) session.getAttribute("userId");
        String role = (String) session.getAttribute("role");

        if (userId != null && "ORGANISER".equals(role)) {
            mav.addObject("organisations", blockRepository.findOrganisationsByOrganiserId(userId));
        } else {
            return new ModelAndView("redirect:/organiserLogin");
        }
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

            RedirectAttributes redirectAttributes,
            HttpSession session
    ) {
        List<String> allErrors = new ArrayList<>();

        String navDescription = (subNavId == null || subNavId.isEmpty())
                ? navTitle + " category"
                : "Under " + mainCategory;

        List<String> navErrors = blockValidation.validateNavigationBlock(navTitle, navDescription, navSvgData);
        if (!navErrors.isEmpty()) {
            navErrors.forEach(e -> allErrors.add("[Navigation] " + e));
        }

        // Validate first organisation block
        List<String> firstOrgErrors = blockValidation.validateOrganisationBlock(
                firstOrgTitle, firstOrgDescription, firstOrgSvgData, firstOrgAddress,
                firstOrgInstagram, firstOrgFacebook, firstOrgWeeklyPromo, firstOrgDailyPromo
        );
        if (!firstOrgErrors.isEmpty()) {
            firstOrgErrors.forEach(e -> allErrors.add("[First Organisation] " + e));
        }

        // Validate second organisation block
        List<String> secondOrgErrors = blockValidation.validateOrganisationBlock(
                secondOrgTitle, secondOrgDescription, secondOrgSvgData, secondOrgAddress,
                secondOrgInstagram, secondOrgFacebook, secondOrgWeeklyPromo, secondOrgDailyPromo
        );
        if (!secondOrgErrors.isEmpty()) {
            secondOrgErrors.forEach(e -> allErrors.add("[Second Organisation] " + e));
        }

        // Validate navigation ID
        String currentNavId = (subNavId == null || subNavId.isEmpty()) ? mainNavId : subNavId;
        List<String> navIdErrors = blockValidation.validateNavigationId(currentNavId);
        if (!navIdErrors.isEmpty()) {
            navIdErrors.forEach(e -> allErrors.add("[Location] " + e));
        }

        // If there are validation errors, return to the form with error messages
        if (!allErrors.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessages", allErrors);
            redirectAttributes.addFlashAttribute("errorMessage", "Validation failed. Please correct the errors below.");
            return new ModelAndView("redirect:/block-editor");
        }

        // Sanitize and normalize inputs
        navTitle = blockValidation.normalizeText(navTitle);
        navSvgData = navSvgData.trim();

        NavigationBlockDTO navDto = NavigationBlockDTO.builder()
                .title(navTitle)
                .description(navDescription)
                .svgData(navSvgData)
                .build();

        String targetId;
        Long userId = (Long) session.getAttribute("userId");

        try {
            targetId = blockManagementService.createNavigationBlock(navDto, currentNavId);
        } catch (BlockCreationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to create navigation block: " + e.getMessage());
            return new ModelAndView("redirect:/block-editor");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "An unexpected error occurred while creating navigation block.");
            return new ModelAndView("redirect:/block-editor");
        }

        // Create first organisation block
        OrganisationBlockDTO firstOrg = OrganisationBlockDTO.builder()
                .title(blockValidation.normalizeText(firstOrgTitle))
                .description(blockValidation.normalizeText(firstOrgDescription))
                .svgData(firstOrgSvgData.trim())
                .address(blockValidation.normalizeText(firstOrgAddress))
                .instagram(firstOrgInstagram != null ? firstOrgInstagram.trim() : null)
                .facebook(firstOrgFacebook != null ? firstOrgFacebook.trim() : null)
                .weeklyPromo(firstOrgWeeklyPromo != null ? blockValidation.normalizeText(firstOrgWeeklyPromo) : null)
                .dailyPromo(firstOrgDailyPromo != null ? blockValidation.normalizeText(firstOrgDailyPromo) : null)
                .build();

        try {
            blockManagementService.createOrganisationBlock(firstOrg, targetId, userId);
            redirectAttributes.addFlashAttribute("successMessage", "First Organisation Block created successfully!");
        } catch (BlockCreationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to create first organisation block: " + e.getMessage());
            return new ModelAndView("redirect:/block-editor");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "An unexpected error occurred while creating first organisation block.");
            return new ModelAndView("redirect:/block-editor");
        }

        // Create second organisation block
        OrganisationBlockDTO secondOrg = OrganisationBlockDTO.builder()
                .title(blockValidation.normalizeText(secondOrgTitle))
                .description(blockValidation.normalizeText(secondOrgDescription))
                .svgData(secondOrgSvgData.trim())
                .address(blockValidation.normalizeText(secondOrgAddress))
                .instagram(secondOrgInstagram != null ? secondOrgInstagram.trim() : null)
                .facebook(secondOrgFacebook != null ? secondOrgFacebook.trim() : null)
                .weeklyPromo(secondOrgWeeklyPromo != null ? blockValidation.normalizeText(secondOrgWeeklyPromo) : null)
                .dailyPromo(secondOrgDailyPromo != null ? blockValidation.normalizeText(secondOrgDailyPromo) : null)
                .build();

        try {
            blockManagementService.createOrganisationBlock(secondOrg, targetId, userId);
            redirectAttributes.addFlashAttribute("successMessage", "Second Organisation Block created successfully!");
        } catch (BlockCreationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to create second organisation block: " + e.getMessage());
            return new ModelAndView("redirect:/block-editor");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "An unexpected error occurred while creating second organisation block.");
            return new ModelAndView("redirect:/block-editor");
        }

        redirectAttributes.addFlashAttribute("successMessage", "All blocks created successfully!");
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
            RedirectAttributes redirectAttributes,
            HttpSession session
    ) {
        List<String> allErrors = new ArrayList<>();

        List<String> orgErrors = blockValidation.validateOrganisationBlock(
                title, description, svgData, address,
                instagram, facebook, weeklyPromo, dailyPromo
        );
        allErrors.addAll(orgErrors);

        // Validate navigation ID
        String finalNavId = (subNavId == null || subNavId.isEmpty()) ? mainNavId : subNavId;
        Long userId = (Long) session.getAttribute("userId");

        List<String> navIdErrors = blockValidation.validateNavigationId(finalNavId);
        if (!navIdErrors.isEmpty()) {
            navIdErrors.forEach(e -> allErrors.add("[Location] " + e));
        }

        // If there are validation errors, return to the form with error messages
        if (!allErrors.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessages", allErrors);
            redirectAttributes.addFlashAttribute("errorMessage", "Validation failed. Please correct the errors below.");
            return new ModelAndView("redirect:/block-editor");
        }

        // Sanitize and normalize inputs
        OrganisationBlockDTO orgData = OrganisationBlockDTO.builder()
                .title(blockValidation.normalizeText(title))
                .description(blockValidation.normalizeText(description))
                .svgData(svgData.trim())
                .address(blockValidation.normalizeText(address))
                .instagram(instagram != null ? instagram.trim() : null)
                .facebook(facebook != null ? facebook.trim() : null)
                .weeklyPromo(weeklyPromo != null ? blockValidation.normalizeText(weeklyPromo) : null)
                .dailyPromo(dailyPromo != null ? blockValidation.normalizeText(dailyPromo) : null)
                .build();

        try {
            blockManagementService.createOrganisationBlock(orgData, finalNavId,userId);
            redirectAttributes.addFlashAttribute("successMessage", "Organisation block created successfully!");
        } catch (BlockCreationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to create block: " + e.getMessage());
            return new ModelAndView("redirect:/block-editor");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "An unexpected error occurred.");
            return new ModelAndView("redirect:/block-editor");
        }

        return new ModelAndView("redirect:/main");
    }

    /**
     * View organisation
     *
     * Shows the organisation details on a page based on the block ID
     *
     * @param id Block ID
     * @return Organisation Details based on an id
     */
    @GetMapping("/organisation/view/{id}")
    public ModelAndView viewOrganisation(@PathVariable("id") Long id) {
        ModelAndView mav = new ModelAndView("viewOrgDetails");
        BlockDTO block = blockRepository.findOrganisationDetailsById(id);
        mav.addObject("block", block);
        return mav;
    }

    /**
     * edit Organisation
     *
     * Retrieves the organisation block information and returns it so they get displayed in the edit page
     *
     * @param id Organisation Block ID
     * @return Organisation Details
     */
    @GetMapping("/organisation/edit/{id}")
    public ModelAndView editOrganisation(@PathVariable("id") Long id) {
        ModelAndView mav = new ModelAndView("editOrgDetails");
        BlockDTO block = blockRepository.findOrganisationDetailsById(id);
        mav.addObject("block", block);

        String instagram = "";
        String facebook = "";

        if (block.getLinks() != null) {
            instagram = block.getLinks().stream()
                    .filter(l -> "Instagram".equalsIgnoreCase(l.getLinkType()))
                    .map(l -> (l.getUrl() != null && !l.getUrl().isEmpty()) ? l.getUrl() : l.getDescription())
                    .findFirst().orElse("");
            facebook = block.getLinks().stream()
                    .filter(l -> "Facebook".equalsIgnoreCase(l.getLinkType()))
                    .map(l -> (l.getUrl() != null && !l.getUrl().isEmpty()) ? l.getUrl() : l.getDescription())
                    .findFirst().orElse("");
        }
        mav.addObject("instagramVal", instagram);
        mav.addObject("facebookVal", facebook);

        String weekly = "";
        String daily = "";
        if (block.getPromos() != null) {
            weekly = block.getPromos().stream()
                    .filter(p -> "weekly".equalsIgnoreCase(p.getType()))
                    .map(PromoDTO::getText).findFirst().orElse("");
            daily = block.getPromos().stream()
                    .filter(p -> "daily".equalsIgnoreCase(p.getType()))
                    .map(PromoDTO::getText).findFirst().orElse("");
        }
        mav.addObject("weeklyVal", weekly);
        mav.addObject("dailyVal", daily);

        return mav;
    }

    /**
     * Update Organisation Details
     *
     * Updates Organisation Details based on the User's new input. The change happens only if it
     * passes the validation.
     */
    @PostMapping("/organisation/update")
    public ModelAndView updateOrganisation(
            @RequestParam("blockId") Long blockId,
            @RequestParam("title") String title,
            @RequestParam("description") String description,
            @RequestParam("address") String address,
            @RequestParam(value = "instagram", required = false) String instagram,
            @RequestParam(value = "facebook", required = false) String facebook,
            @RequestParam(value = "weeklyPromo", required = false) String weeklyPromo,
            @RequestParam(value = "dailyPromo", required = false) String dailyPromo,
            RedirectAttributes redirectAttributes
    ) {
        if (title == null || title.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: Organisation Name is required.");
            return new ModelAndView("redirect:/organisation/edit/" + blockId);
        }
        if (title.length() < 2 || title.length() > 100) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: Name must be between 2 and 100 characters.");
            return new ModelAndView("redirect:/organisation/edit/" + blockId);
        }

        if (description == null || description.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: Description is required.");
            return new ModelAndView("redirect:/organisation/edit/" + blockId);
        }
        if (description.length() < 10) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: Description must be at least 10 characters.");
            return new ModelAndView("redirect:/organisation/edit/" + blockId);
        }

        if (address == null || address.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: Address is required.");
            return new ModelAndView("redirect:/organisation/edit/" + blockId);
        }

        try {
            blockManagementService.updateOrganisationBlock(
                    blockId, title, description, address,
                    instagram, facebook, weeklyPromo, dailyPromo
            );

            redirectAttributes.addFlashAttribute("successMessage", "Organisation updated successfully!");
            return new ModelAndView("redirect:/organisation/view/" + blockId);

        } catch (Exception e) {
            log.error("Update failed", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Database Error: " + e.getMessage());
            return new ModelAndView("redirect:/organisation/edit/" + blockId);
        }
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

