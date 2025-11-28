package com.cardiff.comm.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * External link information object
 * Stores organisation's social media and website links
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LinkDTO {
    private Long linkId;

    private String linkType;       // "Instagram", "Facebook"
    private String description;    // "@cardiffcastle"
    private String url;            // optional, can be null or added later
}