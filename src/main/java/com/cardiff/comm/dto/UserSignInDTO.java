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
public class UserSignInDTO {
    @NotBlank(message = "Access Code is required")
    public String access_code;

}
