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