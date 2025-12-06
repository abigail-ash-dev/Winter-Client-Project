package com.cardiff.comm.model;

import com.cardiff.comm.dto.BlockDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * Category block model - represents navigable category blocks
 * Blocks that represent categories (clicking navigates to sub-streets)
 *
 * Examples:
 * - "Wellness" Block of Main Street > Navigate to Secondary Road
 * - "Spa" Block of Secondary Road > Navigate to Tertiary Lane
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class NavigationBlockModel extends BlockModel {
    // Category info
    private String name;
    private String displayName;
    private String description;
    private int childCount;

    /**
     * Get display name for this category
     * @return block's name
     */
    @Override
    public String getDisplayName() {
        return name != null ? name : (subCategory != null ? subCategory : mainCategory);
    }

    /**
     * Checks if this is a Main Street category
     * @return true if it is a category block in the Main Street
     */
    public boolean isMainCategory() {

        return "MAIN".equals(level);
    }

    /**
     * Checks if this is a Secondary Road category
     * @return true if it is a category block in the Secondary Road
     */
    public boolean isSubCategory() {
        return "SECONDARY".equals(level);
    }

    /**
     * Checks if this is a Label block (back button)
     * @return true if it is a label block
     */
    public boolean isLabel() {
        return "Label".equals(blockType);
    }

    /**
     * Generates the URL to navigate when a block is clicked.
     * - Label blocks: go back to the previous page.
     * - Navigation blocks: go to the appropriate secondary or tertiary page based on targetNavigationId.
     * - Default fallback: main page ("/").
     */
    public String getNavigationUrl() {
        // Label blocks don't navigate (they go back)
        if (isLabel()) {
            return "javascript:history.back()";
        }

        // targetNavigationId null → main street
        if (targetNavigationId == null) {
            return "/"; // NR=00 goes back to Main Street
        }

        // If target is 2-6, it's Secondary
        if (targetNavigationId >= 2 && targetNavigationId <= 6) {
                return String.format("/secondary?navigationId=%d", targetNavigationId);
        }
        // If target is 7-16, it's Tertiary
        else if (targetNavigationId >= 7 && targetNavigationId <= 16) {
                return String.format("/tertiary?navigationId=%d", targetNavigationId);
        }
        // Fallback to main
        return "/";
    }

    /**
     * Factory method to convert DTO to Model
     * @param dto DTO retrieved from database
     * @return converted NavigationBlockModel
     */
    public static NavigationBlockModel fromDTO(BlockDTO dto) {
        NavigationBlockModel model = new NavigationBlockModel();

        model.setBlockId(dto.getBlockId());
        model.setAddress(dto.getAddress());
        model.setNs(dto.getNs());
        model.setNr(dto.getNr());
        model.setNl(dto.getNl());

        model.setBlockType(dto.getBlockType());
        model.setTargetNavigationId(dto.getTargetNavigationId());

        model.setMainCategory(dto.getMainCategory());
        model.setSubCategory(dto.getSubCategory());
        model.setLevel(dto.getLevel());

        model.setDescription(dto.getDescription());
        model.setSvgData(dto.getSvgData());        
        // Display name
        model.setName(dto.getMainCategory() != null ? dto.getMainCategory() : dto.getSubCategory());
      
        // set category name based on level
        if ("Label".equals(dto.getBlockType())) {
            // Label blocks show the street name
            model.setName(dto.getMainCategory() != null ? dto.getMainCategory() : dto.getSubCategory());
        } else if ("SECONDARY".equals(dto.getLevel())) {
            model.setName(dto.getSubCategory());
        } else {
            // Fallback if DTO didn't set it
            model.setName(dto.getMainCategory());
        }

        // If NR="00", force URL to main page
        if ("00".equals(dto.getNr())) {
            model.setTargetNavigationId(null); // ensures getNavigationUrl returns "/"
        } else {
            model.setTargetNavigationId(dto.getTargetNavigationId());
        }

        model.setLinks(dto.getLinks() != null ? dto.getLinks() : List.of());
        model.setPromos(dto.getPromos() != null ? dto.getPromos() : List.of());


        model.setLinks(dto.getLinks());
        model.setPromos(dto.getPromos());

        return model;
    }
}