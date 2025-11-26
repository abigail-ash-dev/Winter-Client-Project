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
public class CategoryBlockModel extends BlockModel {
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

    @Override
    public String getBlockType() {
        return "CATEGORY";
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
     * Generates navigation URL when clicked
     * TODO: !!!!TEMPORARY CODE, LOGIC, and COMMENT!!!!! you can change it to suit your purpose
     * Rules:
     * - have nl? Go to Tertiary Lane
     * - have nr? Go to Secondary Road
     * - have ns? Go to Main Category
     * @return Navigation URL
     */
    public String getNavigationUrl() {
        // Special case: If nr = "00", go back to main street
        if ("00".equals(nr)) {
            return "/";
        }

        //Main Street block navigate to secondary street
        if (nr == null && nl == null) {
            return String.format("/secondary?ns=%s",ns);
        }
        //Secondary Street block navigate to tertiary street
        else if (nl != null) {
            return String.format("/blocks/secondary-road?ns=%s&nr=%s", ns, nr);
        }
        //default navigation
        else {
            return String.format("/blocks/category/%s", ns);
        }
    }

    /**
     * Factory method to convert DTO to Model
     * @param dto DTO retrieved from database
     * @return converted CategoryBlockModel
     */
    public static CategoryBlockModel fromDTO(BlockDTO dto) {
        CategoryBlockModel model = new CategoryBlockModel();

        model.setBlockId(dto.getBlockId());
        model.setAddress(dto.getAddress());
        model.setNs(dto.getNs());
        model.setNr(dto.getNr());
        model.setNl(dto.getNl());

        model.setMainCategory(dto.getMainCategory());
        model.setSubCategory(dto.getSubCategory());
        model.setLevel(dto.getLevel());
        model.setTitle(dto.getTitle());

        // set category name
        if ("SECONDARY".equals(dto.getLevel())) {
            model.setName(dto.getSubCategory());
        } else if ("TERTIARY".equals(dto.getLevel())) {
            model.setName(dto.getSubCategory());
        }
        else {
            model.setName(dto.getMainCategory());
        }

        model.setLinks(dto.getLinks());
        model.setPromos(dto.getPromos());

        return model;
    }
}