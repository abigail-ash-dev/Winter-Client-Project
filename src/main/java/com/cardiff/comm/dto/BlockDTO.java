package com.cardiff.comm.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BlockDTO {
    private Long blockId;
    private String address;  // "02", "0201", "020101"

    private String ns;
    private String nr;
    private String nl;

    private String mainCategory;
    private String subCategory;
    private String level;  // MAIN, SECONDARY, TERTIARY

    private String title;
    private String description;
    private String infoText;
    private String svgData;

    private List<LinkDTO> links;
    private List<PromoDTO> promos;

    public boolean isOrganisation() {
        return svgData == null && svgData.isEmpty();
    }

    public boolean isCategory() {
        return svgData != null && !svgData.isEmpty();
    }
}