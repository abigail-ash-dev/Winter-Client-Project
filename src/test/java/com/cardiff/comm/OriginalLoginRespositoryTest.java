package com.cardiff.comm;


import com.cardiff.comm.repository.LoginRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OriginalLoginRespositoryTest {


    @Mock
    private JdbcTemplate jdbc;

    @InjectMocks
    private LoginRepository loginRepository;

    @Test
    @DisplayName("checkUserAccessCode:  accesscode match")
    void checkUserAccessCode_Success(){
        String username = "MainOrg";
        String accessCode = "Org12345";

        when(jdbc.queryForObject(anyString(),eq(Integer.class),eq(username),eq(accessCode))).thenReturn(1);

        Boolean result = loginRepository.checkOrgAcessCode(username,accessCode);

        assertEquals(true,result);
    }
}
