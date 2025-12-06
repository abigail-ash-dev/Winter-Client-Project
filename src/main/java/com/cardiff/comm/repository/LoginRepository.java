package com.cardiff.comm.repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class LoginRepository {

    @Autowired
    private JdbcTemplate jdbc;
    /* Validates the enter Access code (by the user) exists in the customer_login table
        Returns True if I found an entry and otherwise false if not
     */
    public Boolean checkUserAccessCode(String enteredAccessCode, String role){
        String sql = """
                Select COUNT(*) From users where access_code = ? and role = ?;
        """;
        {
            Integer Check = jdbc.queryForObject(sql, Integer.class, enteredAccessCode, role);
            return Check > 0;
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
