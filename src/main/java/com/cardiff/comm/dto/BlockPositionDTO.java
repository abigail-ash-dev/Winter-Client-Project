package com.cardiff.comm.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for block position on the street map
 * Uses NS/NR/NL coordinate system for Main Street, Secondary Road, and Tertiary Lane
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BlockPositionDTO {
    private String ns;
    private String nr;
    private String nl;
    private String position;
}
