package com.cardiff.comm.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 *  EditOrgForm File
 *
 *  Sets the Springboot validation Criteria for the Edit Organisation Details Form.
 *
 */
@Data
public class EditOrgForm {

    @NotNull
    private Long blockId;

    @NotBlank(message = "Organisation Name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String title;

    @NotBlank(message = "Description is required")
    @Size(min = 10, message = "Description must be at least 10 characters")
    private String description;

    @NotBlank(message = "Address is required")
    private String address;

    private String instagram;
    private String facebook;
    private String weeklyPromo;
    private String dailyPromo;
}