package com.cardiff.comm.service;

import com.cardiff.comm.repository.LoginRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Login Service Class
 *
 * The service layer for the User business logic
 */
@Service
@RequiredArgsConstructor
public class LoginService {

    private final LoginRepository loginRepository;

    /**
     * authenticate method
     *
     * Uses the access code to authenticate the current user role
     *
     * @param accessCode Code used by users to enter the webpage
     * @return The user role
     */
    public String authenticate(String accessCode) {
        return loginRepository.getRoleByAccessCode(accessCode);
    }
}
