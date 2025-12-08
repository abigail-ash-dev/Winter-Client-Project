package com.cardiff.comm.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrganisationBlockDTO {
    private String title;
    private String description;
    private String svgData;
    private String address;

    private String instagram;
    private String facebook;
    private String weeklyPromo;
    private String dailyPromo;
}
