package com.cardiff.comm.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Base class for all user models
 * Defines common properties and behaviors for all users
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserModel {
    private Long userId; //User Unique ID
    private String accessCode; //User access code (Different for each User Type and/or User)
    private String role; // 3 Types: Resident, Organiser, Admin
}