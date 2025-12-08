/**
 * Login Repository Testing
 * This class tests the LoginRepository using JUnit 5 and Mockito.
 * It verifies the repository's interaction with the database by mocking the JdbcTemplate,
 * ensuring that data retrieval (roles, user details) and exception handling
 * (e.g., when a user is not found) work as expected without requiring a real database connection.
 */
package com.cardiff.comm;

import com.cardiff.comm.model.UserModel;
import com.cardiff.comm.repository.LoginRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoginRepoTest {

    @Mock
    private JdbcTemplate jdbc;

    @InjectMocks
    private LoginRepository loginRepository;

    @Test
    @DisplayName("getRole: Should return role when code exists")
    void getRoleByAccessCode_Success() {
        String code = "12345";
        String expectedRole = "RESIDENT";

        when(jdbc.queryForObject(anyString(), eq(String.class), eq(code)))
                .thenReturn(expectedRole);

        String actualRole = loginRepository.getRoleByAccessCode(code);

        System.out.println("--- Test: getRoleByAccessCode_Success ---");
        System.out.println("Expected: " + expectedRole);
        System.out.println("Actual:   " + actualRole);
        System.out.println("-----------------------------------------");

        assertEquals(expectedRole, actualRole);
    }

    @Test
    @DisplayName("getRole: Should return null when code is not found")
    void getRoleByAccessCode_NotFound() {
        String code = "99999";

        when(jdbc.queryForObject(anyString(), eq(String.class), eq(code)))
                .thenThrow(new EmptyResultDataAccessException(1));

        String actualRole = loginRepository.getRoleByAccessCode(code);

        System.out.println("--- Test: getRoleByAccessCode_NotFound ---");
        System.out.println("Expected: null");
        System.out.println("Actual:   " + actualRole);
        System.out.println("------------------------------------------");

        assertNull(actualRole, "Should return null if the database finds nothing");
    }

    @Test
    @DisplayName("findByAccessCode: Should return UserModel when found")
    void findByAccessCode_Success() {
        String code = "access123";
        UserModel mockUser = new UserModel(1L, code, "RESIDENT");

        when(jdbc.queryForObject(anyString(), any(RowMapper.class), eq(code)))
                .thenReturn(mockUser);

        UserModel result = loginRepository.findByAccessCode(code);

        System.out.println("--- Test: findByAccessCode_Success ---");
        System.out.println("Expected Role: RESIDENT");
        System.out.println("Actual Role:   " + (result != null ? result.getRole() : "null"));
        System.out.println("Expected Code: " + code);
        System.out.println("Actual Code:   " + (result != null ? result.getAccessCode() : "null"));
        System.out.println("--------------------------------------");

        assertNotNull(result);
        assertEquals("RESIDENT", result.getRole());
        assertEquals(code, result.getAccessCode());
    }

    @Test
    @DisplayName("findByAccessCode: Should return null when exception thrown")
    void findByAccessCode_NotFound() {
        String code = "unknown";

        when(jdbc.queryForObject(anyString(), any(RowMapper.class), eq(code)))
                .thenThrow(new EmptyResultDataAccessException(1));

        UserModel result = loginRepository.findByAccessCode(code);

        System.out.println("--- Test: findByAccessCode_NotFound ---");
        System.out.println("Expected: null");
        System.out.println("Actual:   " + result);
        System.out.println("---------------------------------------");

        assertNull(result);
    }
}