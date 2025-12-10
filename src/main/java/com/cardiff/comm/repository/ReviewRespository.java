package com.cardiff.comm.repository;

import com.cardiff.comm.dto.ReviewDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ReviewRespository {

    @Autowired
    private JdbcTemplate jdbc;

    private RowMapper<ReviewDTO> rowMapper = ((rs, rowNum) ->{
        ReviewDTO dto = new ReviewDTO();
        dto.setReviewName(rs.getString("review_name"));
        dto.setReviewEmail(rs.getString("review_email"));
        dto.setReviewComment(rs.getString("review_comment"));
        return dto;
    });

// Retrieving All reviews from the table in the database
    public List<ReviewDTO> getAllReviews() {
        String sql = "SELECT review_name, review_email, review_comment FROM review_table";
        return jdbc.query(sql, rowMapper);
    }
//    Saving a review inputted by a user into the database
    public void saveReview(ReviewDTO reviewDTO) {
        String sql = "INSERT INTO review_table (review_name,review_email,review_comment ) VALUES (?, ?, ?)";
        jdbc.update(sql, reviewDTO.getReviewName(), reviewDTO.getReviewEmail(), reviewDTO.getReviewComment());
    }

}
