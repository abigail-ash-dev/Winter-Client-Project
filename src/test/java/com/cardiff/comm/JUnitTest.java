package com.cardiff.comm;

import com.cardiff.comm.dto.OrgSignInDTO;
import com.cardiff.comm.dto.ReviewDTO;
import com.cardiff.comm.dto.UserSignInDTO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class JUnitTest {
    @Test
    public void ReviewRespositoryTest(){
        ReviewDTO review = new ReviewDTO("Jimmy","jimmystestemail@gov.uk", "I recently used the service and was thoroughly impressed by the speed and efficiency of the response team. The platform is very intuitive and easy to navigate, making the entire process seamless from start to finish. I would highly recommend this to anyone needing a reliable solution.");
        assertEquals(review.getReviewName(), "Jimmy");
        assertEquals(review.getReviewEmail(), "jimmystestemail@gov.uk");
        assertEquals(review.getReviewComment(), "I recently used the service and was thoroughly impressed by the speed and efficiency of the response team. The platform is very intuitive and easy to navigate, making the entire process seamless from start to finish. I would highly recommend this to anyone needing a reliable solution.");
    }

    @Test
    public void UserSignInDTO(){
        UserSignInDTO code = new UserSignInDTO("Newport_is_awersome");
        assertEquals(code.getAccess_code(), "Newport_is_awersome");
    }

    @Test
    public void OrgSignInDTO(){
        OrgSignInDTO code = new OrgSignInDTO("Admin7", "Cardiff_is_better_than_newport");
        assertEquals(code.getOrganiser_username(), "Admin7");
        assertEquals(code.getOrganiser_access_code(), "Cardiff_is_better_than_newport");
    }

}
