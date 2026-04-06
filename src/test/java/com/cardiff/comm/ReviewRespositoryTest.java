package com.cardiff.comm;

import com.cardiff.comm.controller.LoginController;
import com.cardiff.comm.dto.ReviewDTO;
import com.cardiff.comm.repository.ReviewRespository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;


import org.springframework.jdbc.core.RowMapper;

import java.util.Arrays;
import java.util.List;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ReviewRespositoryTest {

    @Mock
    private JdbcTemplate jdbc;

    @InjectMocks
    private ReviewRespository reviewRespository;


    @Test
    @DisplayName("SaveReview: should use the jdbc.update and insert it into the database ")
    void saveReview() {
        ReviewDTO review4 = new ReviewDTO();
        review4.setReviewName("Abbey");
        review4.setReviewEmail("abbey@test.com");
        review4.setReviewComment("This is a comment, Please enter at least 20 words in your review");

    String sql = "INSERT INTO review_table (review_name,review_email,review_comment ) VALUES (?, ?, ?)";

    reviewRespository.saveReview(review4);

    verify(jdbc, times(1)).update(
            eq(sql),
                eq(review4.getReviewName()),
                eq(review4.getReviewEmail()),
                eq(review4.getReviewComment())
        );
    }


    @Test
    @DisplayName("getAllReviews: should return a list of All Reviews")
    void getAllReviewsTest(){

        ReviewDTO review1 = new ReviewDTO();
        ReviewDTO review2 = new ReviewDTO();
        ReviewDTO review3 = new ReviewDTO();

        review1.setReviewName("Millie");
        review2.setReviewName("Bob");
        review3.setReviewName("Liz");

        review1.setReviewEmail("millie@test.com");
        review2.setReviewEmail("bob@test.com");
        review3.setReviewEmail("liz@test.com");

        review1.setReviewComment("This is a comment, Please enter at least 20 words in your review");
        review2.setReviewComment("This is a comment, Please enter at least 20 words in your review");
        review3.setReviewComment("This is a comment, Please enter at least 20 words in your review");

        List<ReviewDTO> Expected_Reviews = Arrays.asList(review1, review2, review3);

        when(jdbc.query(anyString(), any(RowMapper.class))).thenReturn(Expected_Reviews);

        List<ReviewDTO> Actual_Reviews = reviewRespository.getAllReviews();

        assertEquals(Expected_Reviews.size(), Actual_Reviews.size());
    }

    @Test
    @DisplayName("getAllReviews: should return an empty list where no reviews are in the database")
    void getAllReviewsEmptyTest(){

        when(jdbc.query(anyString(), any(RowMapper.class))).thenReturn(Arrays.asList());

        List<ReviewDTO> noReviews = reviewRespository.getAllReviews();

        assertTrue(noReviews.isEmpty());
        assertEquals(0, noReviews.size());
    }


}
