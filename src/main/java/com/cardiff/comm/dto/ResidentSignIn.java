package com.cardiff.comm.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResidentSignIn {
    @NotBlank(message = "Access Code is required")
    public String access_code;
}
