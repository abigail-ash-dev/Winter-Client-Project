package com.cardiff.comm.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * BlockDTO (Data Transfer Object)
 * Transfers data between database and application layer
 * Represents each "block" in the logical map
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BlockDTO {
    private Long blockId;
    private String address;     // "02", "0201", "020101"

    // Address components
    private String ns;          // Position on Main Street
    private String nr;          // Position on Secondary Road
    private String nl;          // Position on Tertiary Lane

    // Block Type
    private String blockType;   // "Label", "Navigation", "Organisation"
    private Long targetNavigationId;  // For Navigation blocks - where they lead to

    // Category Information
    private String mainCategory;    // "Food & Drinks"
    private String subCategory;     // "Restaurant"
    private String level;       // MAIN, SECONDARY, TERTIARY

    // Organisation Information
    private String title;           // Organisation name
    private String description;
    private String infoText;        // Additional info (e.g., address)
    private String svgData;         // SVG Icons
    private List<LinkDTO> links;    // Social Media info
    private List<PromoDTO> promos;
    private String displayName;

    public Long getTargetNavigationId() {
        return targetNavigationId;
    }

    public void setTargetNavigationId(Long targetNavigationId) {
        this.targetNavigationId = targetNavigationId;
    }
    /**
     * Checks if this is an organisation block
     * @return true if it is an organisation block
     */
    public boolean isOrganisation() {
        return "Organisation".equals(blockType);
    }

    /**
     * Checks if this is a navigation block
     * @return true if it is a navigation block
     */
    public boolean isNavigation() {
        return "Navigation".equals(blockType);
    }

    /**
     * Checks if this is a label block
     * @return true if it is a label block
     */
    public boolean isLabel() {
        return "Label".equals(blockType);
    }

}