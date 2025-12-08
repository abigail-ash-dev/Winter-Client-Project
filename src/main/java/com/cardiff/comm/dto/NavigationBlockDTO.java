package com.cardiff.comm.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object for creating/updating Navigation blocks
 * Carries form data from Controller to Service layer
 * Navigation blocks represent street categories that lead to sub-streets
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class NavigationBlockDTO {
    private String title;
    private String description;
    private String svgData;
}
