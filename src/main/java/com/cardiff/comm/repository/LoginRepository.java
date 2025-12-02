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


}
