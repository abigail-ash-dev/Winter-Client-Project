package com.cardiff.comm.model;

import com.cardiff.comm.dto.BlockDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;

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

        // Navigation blocks go to their target
        if (targetNavigationId != null) {
            // If target is 2-6, it's Secondary
            if (targetNavigationId >= 2 && targetNavigationId <= 6) {
                return String.format("/secondary?navigationId=%d", targetNavigationId);
            }
            // If target is 7-16, it's Tertiary
            else if (targetNavigationId >= 7 && targetNavigationId <= 16) {
                return String.format("/tertiary?navigationId=%d", targetNavigationId);
            }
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

        // force secondary level for NR='00' blocks
        // force Label for NR='00' blocks
        if ("Label".equals(dto.getBlockType()) || "00".equals(dto.getNr())) {
            model.setBlockType("Label");  // << force this
            model.setLevel("SECONDARY");
            model.setName(dto.getMainCategory() != null ? dto.getMainCategory() : dto.getSubCategory());
        } else {
            model.setLevel(dto.getLevel());
            if ("SECONDARY".equals(dto.getLevel())) {
                model.setName(dto.getSubCategory());
            } else {
                model.setName(dto.getMainCategory());
            }
        }

        model.setLinks(dto.getLinks());
        model.setPromos(dto.getPromos());

        return model;
    }
}