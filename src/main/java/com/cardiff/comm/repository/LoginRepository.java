package com.cardiff.comm.repository;

import com.cardiff.comm.model.UserModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class LoginRepository {

    @Autowired
    private JdbcTemplate jdbc;

    /**
     * method getRoleByAccessCode
     *
     * Uses the access code to determine the role of the current user.
     *
     * @param accessCode Code used by users to enter the webpage
     * @return The role of the user
     */
    public String getRoleByAccessCode(String accessCode) {
        String sql = "SELECT role FROM users WHERE access_code = ?";
        try {
            return jdbc.queryForObject(sql, String.class, accessCode);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    /* Validates the enter Access code (by the user) exists in the customer_login table
        Returns True if I found an entry and otherwise false if not
     */
    public Boolean checkAccessCode(String enteredAccessCode){
        String sql = """
                Select COUNT(*) access_code From customer_login where access_code = ?;
        """;
        try {
            Integer Check = jdbc.queryForObject(sql, Integer.class, enteredAccessCode);
            return Check != null && Check > 0;
        } catch (EmptyResultDataAccessException e) {
            return false;
        }
    }


    /**
     * method findByAccessCode
     *
     * Uses the access code to find all the attributes of a user
     *
     * @param accessCode Code used by users to enter the webpage
     * @return The user information
     */
    public UserModel findByAccessCode(String accessCode) {
        String sql = """
        SELECT user_id, access_code, role 
        FROM users 
        WHERE access_code = ?
    """;

        try {
            return jdbc.queryForObject(sql, (rs, rowNum) ->
                    new UserModel(
                            rs.getLong("user_id"),
                            rs.getString("access_code"),
                            rs.getString("role")
                    ), accessCode
            );
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public Boolean checkOrgAcessCode(String enteredUsername,String enteredAccessCode, String role){
        String sql = """
                Select COUNT(*) From users where username =? and access_code = ? and role = ?;
        """;
        try{
            Integer Check = jdbc.queryForObject(sql, Integer.class,enteredUsername, enteredAccessCode, role);
            return Check !=null && Check>0;

        } catch (EmptyResultDataAccessException e) {
            return false;
        }
    }
}
