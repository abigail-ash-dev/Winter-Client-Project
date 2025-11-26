package com.cardiff.comm.model;

import com.cardiff.comm.dto.BlockDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * Information panel model for displaying organisation details
 * Data structure for info panel shown when clicking organisation blocks
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InfoPanelModel {
    private String address;     // "010101"
    private String category;    // Main Category "Food & Drinks"
    private String level;// "TERTIARY"
    private String title;

    private List<InfoItem> items;

    /**
     * Individual item in the info panel
     * TODO: Need to clarify or define the label > TEMP code (20/11/25)
     * Example:
     * - label: "Address", value: "10 Church St, CF10 1BG"
     * - label: "Category", value: "Restaurant"
     */
    @Data
    @AllArgsConstructor
    public static class InfoItem {
        private String label;   // Item label
        private String value;   // Item value
    }

    /**
     * Creates InfoPanelModel from BlockDTO
     * Automatically converts available information into InfoItem list
     * @param dto DTO retrieved from database
     * @return converted InfoPanelModel
     */
    public static InfoPanelModel fromBlockDTO(BlockDTO dto) {
        List<InfoItem> items = new ArrayList<>();

        // Address
        if (dto.getInfoText() != null) {
            items.add(new InfoItem(
                    "Address",      // TODO: Need to clarify(distinguish) this label name
                    dto.getInfoText()
            ));
        }

        // Category
        if (dto.getSubCategory() != null) {
            items.add(new InfoItem(
                    "Category",
                    dto.getSubCategory()
            ));
        }

        return InfoPanelModel.builder()
                .address(dto.getAddress())
                .category(dto.getMainCategory())
                .level(dto.getLevel())
                .items(items)
                .build();
    }
}