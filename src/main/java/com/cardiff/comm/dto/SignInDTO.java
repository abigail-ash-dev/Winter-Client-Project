package com.cardiff.comm.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Resident Sign-In Object
 *  Stores the Access-codes required to enter the Logical Map
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SignInDTO {

    public interface ResidentValidation{}
    public interface OrganisationValidation{}

    @NotBlank(message = "Access Code is required", groups = ResidentValidation.class)
    public String access_code;
    @NotBlank(message = "Organiser Code is required")
    public String organiser_access_code;
}
