package com.cardiff.comm.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class NavigationBlockDTO {
    private String title;
    private String description;
    private String svgData;
}
