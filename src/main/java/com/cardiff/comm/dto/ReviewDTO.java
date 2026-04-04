package com.cardiff.comm.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**the Review's Objects
 * Store a reviewers Name, Email, and message to the Administrator (either as a Resident or Organiser)
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReviewDTO {
    @NotBlank (message = "Name is required")
    private String reviewName;
    @NotBlank (message = "Email is required")
    @Email (message = "A valid Email is required")
    private String reviewEmail;
    @NotBlank (message = "Comment is required")
    @Size(min = 20, message = "Please enter at least 20 words in your review")
    private String reviewComment;
}
