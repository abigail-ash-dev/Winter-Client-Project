package com.cardiff.comm.model;

import com.cardiff.comm.dto.BlockDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InfoPanelModel {
    private String address;
    private String category;
    private String level;

    private List<InfoItem> items;

    @Data
    @AllArgsConstructor
    public static class InfoItem {
        private String label;
        private String value;
    }

    public static InfoPanelModel fromBlockDTO(BlockDTO dto) {
        List<InfoItem> items = new ArrayList<>();

        // Address
        items.add(new InfoItem(
                "Address",
                dto.getAddress()
        ));

        // Category
        if (dto.getSubCategory() != null) {
            items.add(new InfoItem(
                    "Category",
                    dto.getSubCategory()
            ));
        }

        // Info text (e.g., opening hours, address)
        if (dto.getInfoText() != null) {
            items.add(new InfoItem(
                    "Information",
                    dto.getInfoText()
            ));
        }

        return InfoPanelModel.builder()
                .address(dto.getAddress())
                .category(dto.getSubCategory())
                .level(dto.getLevel())
                .items(items)
                .build();
    }
}