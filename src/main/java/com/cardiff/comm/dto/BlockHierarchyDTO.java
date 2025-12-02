package com.cardiff.comm.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Block location selection information object
 * Transfers hierarchy relationships between repository and service layer
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BlockHierarchyDTO {
    private String position;        // Position in DB "00", "0101"
    private String navigationId;    // Navigation location that exists on the street
    private String category;        // "Food and Drink", "Retail", "Bar" ...
    private String description;     // "Food and Drink Category", "Under Nightlife" ...
    private String level;           // "SECONDARY", "TERTIARY"
    private String parentCategory;  // Parent navigation name: "Main Street", "Food and Drink"...
}
