package com.cardiff.comm.model;

import com.cardiff.comm.dto.LinkDTO;
import com.cardiff.comm.dto.PromoDTO;
import lombok.Data;

import java.util.List;

/**
 * Abstract base class for all block models
 * Defines common properties and behaviors for all block types
 *
 * subclasses:
 * - CategoryBlockModel: Navigate to the block or location
 * - OrganisationBlockModel: Show Info panel
 */
@Data
public abstract class BlockModel {
    protected Long blockId;
    protected String address;

    // Address components
    protected String ns;
    protected String nr;
    protected String nl;

    // Block Type
    protected String blockType;  // "Label", "Navigation", "Organisation"
    protected Long targetNavigationId;  // For Navigation blocks

    // Classification
    protected String mainCategory;
    protected String subCategory;
    protected String level;     // Street level (MAIN, SECONDARY, TERTIARY)

    protected String svgData;
    protected List<LinkDTO> links;
    protected List<PromoDTO> promos;

    // common business logic
    /**
     * Returns display name for UI (implemented by subclasses)
     */
    public abstract String getDisplayName();

    /**
     * Returns block type identifier
     */
    public String getBlockType() {
        return blockType;
    }
    public boolean isLabel() {
        return "Label".equalsIgnoreCase(this.blockType);
    }

    public boolean isNavigation() {
        return "Navigation".equalsIgnoreCase(this.blockType);
    }

    public boolean isOrganisation() {
        return "Organisation".equalsIgnoreCase(this.blockType);
    }
}