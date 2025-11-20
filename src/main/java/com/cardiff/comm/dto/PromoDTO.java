package com.cardiff.comm.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Promotional information object
 * Stores promotional content for organisations
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PromoDTO {
    private Long promoId;

    private String type;    // weekly, daily
    private String text;    // Promotional text content
}