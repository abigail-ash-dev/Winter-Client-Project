package com.cardiff.comm;

import com.cardiff.comm.controller.LoginController;
import com.cardiff.comm.dto.ReviewDTO;
import com.cardiff.comm.repository.ReviewRespository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.servlet.ModelAndView;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ReviewControllerTest {
    @Mock
    private ReviewRespository reviewRespository;

    @Mock
    private BindingResult bindingResult;

    @Mock
    private Model model;

    @InjectMocks
    private LoginController loginController;

    @Test
    @DisplayName("ReviewSubmission: should save and redirect the user when valid")
    void reviewSubmission() {
        ReviewDTO review = new ReviewDTO("Cassandra", "cassandratest@gmail.com", "This is a comment, Please enter at least 20 words in your review");
        when(bindingResult.hasErrors()).thenReturn(false);

        ModelAndView mav = loginController.ReviewFormSubmission(review, bindingResult, model);

        verify(reviewRespository, times(1)).saveReview(review);
        assertEquals("redirect:/main", mav.getViewName());
    }

    @Test
    @DisplayName("ReviewSubmission: should return the user back to the form when error occur")
    void reviewSubmission_error() {
        ReviewDTO review = new ReviewDTO("Cassandra", "cassandratest", "This is a comment, Please enter at least 20 words in your review");
        when(bindingResult.hasErrors()).thenReturn(true);

        ModelAndView mav = loginController.ReviewFormSubmission(review, bindingResult, model);

        verify(reviewRespository, never()).saveReview(any());
        assertEquals("residentContactForm",mav.getViewName() );
    }

    @Test
    @DisplayName("ReviewSubmission: inserting null data and seeing if the Controller redirects the user back to the form")
    void reviewSubmission_null_data() {
        ReviewDTO review = new ReviewDTO("Cassandra", "cassandratest@gmail.com", null);
        when(bindingResult.hasErrors()).thenReturn(true);

        ModelAndView mav = loginController.ReviewFormSubmission(review, bindingResult, model);

        verify(reviewRespository, never()).saveReview(any());
        assertEquals("residentContactForm",mav.getViewName() );
    }
}
