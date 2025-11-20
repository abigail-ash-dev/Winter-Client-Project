package com.cardiff.comm.repository;

import com.cardiff.comm.dto.BlockDTO;
import com.cardiff.comm.dto.LinkDTO;
import com.cardiff.comm.dto.PromoDTO;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * Repository for block data access
 * Responsible for querying block information from database
 */
@Repository
@RequiredArgsConstructor
public class BlockRepository {
    private final JdbcTemplate jdbc;
    private final ObjectMapper objectMapper;

    /**
     * Fetches all blocks on Main Street
     * Query Condition:
     * - Blocks where NR and NL are NULL (only Main Street)
     * - Join with the block_labels table to retrieve main category names
     * @return List of Main Street Block DTOs
     */
    public List<BlockDTO> findMainStreetBlocks() {
        String sql = """
                        SELECT
                            b.block_id,
                            b.NS AS address,
                            b.NS, b.NR, b.NL,
                            bl.name AS main_category,
                            NULL AS sub_category,
                            'MAIN' AS level,
                            NULL AS title,
                            NULL AS description,
                            NULL AS info_text,
                            NULL AS svg_data,
                            NULL AS links,
                            NULL AS promos
                        FROM blocks b
                        INNER JOIN block_labels bl
                            ON b.NS = bl.NS
                            AND bl.NR IS NULL
                            AND bl.NL IS NULL
                        WHERE b.NR IS NULL AND b.NL IS NULL
                        ORDER BY b.NS
                """;

        return jdbc.query(sql, new BlockRowMapper());
    }

    /**
     * Converts database ResultSet to BlockDTO
     * Mapping & JSON arrays parsing (links, promos)
     */
    private class BlockRowMapper implements RowMapper<BlockDTO> {
        @Override
        public BlockDTO mapRow(ResultSet rs, int rowNum) throws SQLException {
            // Map basic fields
            BlockDTO dto = BlockDTO.builder()
                    .blockId(rs.getLong("block_id"))
                    .address(rs.getString("address"))
                    .ns(rs.getString("NS"))
                    .nr(rs.getString("NR"))
                    .nl(rs.getString("NL"))
                    .mainCategory(rs.getString("main_category"))
                    .subCategory(rs.getString("sub_category"))
                    .level(rs.getString("level"))
                    .title(rs.getString("title"))
                    .description(rs.getString("description"))
                    .infoText(rs.getString("info_text"))
                    .svgData(rs.getString("svg_data"))
                    .build();

            // Parse JSON arrays for links and promos
            try {
                String linksJson = rs.getString("links");
                if (linksJson != null) {
                    List<LinkDTO> links = objectMapper.readValue(
                            linksJson,
                            new TypeReference<List<LinkDTO>>() {}
                    );
                    dto.setLinks(links);
                }

                String promosJson = rs.getString("promos");
                if (promosJson != null) {
                    List<PromoDTO> promos = objectMapper.readValue(
                            promosJson,
                            new TypeReference<List<PromoDTO>>() {}
                    );
                    dto.setPromos(promos);
                }
            } catch (Exception e) {
                // Log error and continue
                e.printStackTrace();
            }

            return dto;
        }
    }
}
