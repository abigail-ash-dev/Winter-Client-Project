package com.cardiff.comm;

import com.cardiff.comm.dto.BlockDTO;
import com.cardiff.comm.repository.BlockRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ViewAllOrgsTest {

    @Mock
    private JdbcTemplate jdbc;

    @Mock
    private ResultSet resultSet;

    @InjectMocks
    private BlockRepository blockRepository;

    @Test
    @DisplayName("findAllOrganisations: Should return mapped list of BlockDTOs")
    void findAllOrganisations_Success() throws SQLException {
        when(resultSet.getLong("organisation_id")).thenReturn(10L);
        when(resultSet.getString("name")).thenReturn("Test Org");
        when(resultSet.getString("description")).thenReturn("Test Desc");
        when(resultSet.getString("address")).thenReturn("123 Test St");
        when(resultSet.getString("street_name")).thenReturn("Main Street");
        when(resultSet.getString("full_code")).thenReturn("010101");

        when(jdbc.query(anyString(), any(RowMapper.class))).thenAnswer(invocation -> {
            RowMapper<BlockDTO> mapper = invocation.getArgument(1);
            BlockDTO mappedDto = mapper.mapRow(resultSet, 1);
            return List.of(mappedDto);
        });

        List<BlockDTO> results = blockRepository.findAllOrganisations();

        assertNotNull(results);
        assertEquals(1, results.size());

        BlockDTO result = results.get(0);

        System.out.println("--- Test: findAllOrganisations ---");
        System.out.println("Mapped Title: " + result.getTitle());
        System.out.println("Mapped Code:  " + result.getAddress());

        assertEquals(10L, result.getBlockId());
        assertEquals("Test Org", result.getTitle());
        assertEquals("Test Desc", result.getDescription());
        assertEquals("123 Test St", result.getInfoText());
        assertEquals("Main Street", result.getMainCategory());
        assertEquals("010101", result.getAddress());
    }

    @Test
    @DisplayName("deleteOrganisationById: Should execute correct SQL delete")
    void deleteOrganisationById_Success() {
        Long idToDelete = 5L;
        String expectedSql = "DELETE FROM organisations WHERE organisation_id = ?";

        blockRepository.deleteOrganisationById(idToDelete);

        verify(jdbc, times(1)).update(eq(expectedSql), eq(idToDelete));

        System.out.println("--- Test: deleteOrganisationById ---");
        System.out.println("Verified execution of DELETE for ID: " + idToDelete);
    }
}
