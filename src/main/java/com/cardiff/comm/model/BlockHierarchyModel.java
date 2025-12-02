package com.cardiff.comm.model;

import com.cardiff.comm.dto.BlockHierarchyDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Model for navigation hierarchy used in block editor location dropdowns
 * Passed to Thymeleaf view for dynamic street selection (Main → Secondary → Tertiary)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BlockHierarchyModel {
    private String position;        // Position in DB "00", "0101"
    private String navigationId;    // Navigation location that exists on the street
    private String category;        // Navigation name displayed in dropdown
    private String description;     // Navigation description
    private String level;           // "SECONDARY" or "TERTIARY"
    private String parentCategory;  // Parent navigation for filtering child options

    /**
     * Factory method to convert DTO to Model
     * @param dto DTO retrieved from database
     * @return converted BlockHierarchyModel
     */
    public static BlockHierarchyModel fromDTO(BlockHierarchyDTO dto) {
        BlockHierarchyModel model = new BlockHierarchyModel();

        model.setPosition(dto.getPosition());
        model.setNavigationId(dto.getNavigationId());
        model.setCategory(dto.getCategory());
        model.setDescription(dto.getDescription());
        model.setLevel(dto.getLevel());
        model.setParentCategory(dto.getParentCategory());

        return model;
    }
}
