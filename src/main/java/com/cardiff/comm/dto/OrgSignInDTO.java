package com.cardiff.comm.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Organister and Admin Sign-In Object
 *  Stores the Usernames and Access-codes required to enter the Logical Map as certain 'higher up' users
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrgSignInDTO {
    @NotBlank(message = "Username is required")
    public String organiser_username;
    @NotBlank(message = "Access Code is required")
    public String organiser_access_code;
}
