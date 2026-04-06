package com.cardiff.comm;

import com.cardiff.comm.dto.ReviewDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class HTTPConnectionTest {

    @Value(value="${local.server.port}")
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    @DisplayName("Return a default message")
    public void defaultMessage(){
        assertThat(this.restTemplate.getForObject("http://localhost:" + port + "/formsubmission", String.class)).contains("Review comment");
    }

    @Test
    @DisplayName("Checks if it can connect to the database")
    public void connectToDatabase(){
        assertThat(this.restTemplate.getForObject("http://localhost:" + port + "/adminResidentForms", String.class)).contains("Zoe Edwards");
    }

    @Test
    @DisplayName("Checking the HTTP status code")
    public void statusCode(){
        ResponseEntity<String> response = this.restTemplate.getForEntity("http://localhost:" + port + "/formsubmission", String.class);
        assertThat(response.getStatusCode().value()).isEqualTo(200);
    }


    @Test
    @DisplayName("Checking the HTTP status code")
    public void statusCode_2(){
        ResponseEntity<String> response = this.restTemplate.getForEntity("http://localhost:" + port + "/adminResidentForms", String.class);

        assertThat(response.getStatusCode().value()).isEqualTo(200);
    }

    @Test
    @DisplayName("Checking if the response is HTML")
    public void htmlTest() {
        ResponseEntity<String> response = this.restTemplate.getForEntity("http://localhost:" + port + "/adminResidentForms", String.class);
        assertThat(response.getHeaders().getContentType().toString()).contains("text/html");
    }
}
