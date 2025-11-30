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
                            s.data AS svg_data,
                            NULL AS links,
                            NULL AS promos
                        FROM blocks b
                        INNER JOIN block_labels bl
                            ON b.NS = bl.NS
                            AND bl.NR IS NULL
                            AND bl.NL IS NULL
                        LEFT JOIN svgs s
                            ON b.block_id = s.block_id
                        WHERE b.NR IS NULL AND b.NL IS NULL
                        ORDER BY b.NS
                """;

        return jdbc.query(sql, new BlockRowMapper());//returns Block ID, Address(NS),Main category name,hardcoded values frontend expects but main doesn't use,Sorted by NS
    }

    /**
     * Fetches all blocks on Secondary Street
     * Query Condition:
     * - Blocks where  NL is NULL (only Secondary Street)
     * - Join with the block_labels table to retrieve main category names
     * @return List of Secondary Street Block DTOs
     */
    public List<BlockDTO> findSecondaryStreetBlocks(String ns) {
        String sql = """
            SELECT 
                b.block_id,
                b.NR AS address,
                b.NS, b.NR, b.NL,
                NULL AS main_category,
                bl.name AS sub_category,
                'SECONDARY' AS level,
                NULL AS title,
                NULL AS description,
                NULL AS info_text,
                NULL AS svg_data,
                NULL AS links,
                NULL AS promos
            FROM blocks b
            LEFT JOIN block_labels bl
                ON b.NS = bl.NS
                AND b.NR = bl.NR
                AND bl.NL IS NULL
            WHERE b.NS = ?
              AND b.NR IS NOT NULL
              AND b.NL IS NULL
            ORDER BY b.NR
        """;

        return jdbc.query(sql, new BlockRowMapper(), ns);
    }
    public List<BlockDTO> findTertiaryLaneBlocksByNavigationId(Long navigationId) {
        String sql = """
                        SELECT
                            b.block_id,
                            b.position AS address,
                            b.NS, b.NR, b.NL, b.block_type, b.target_navigation_id,
                            n_target.name AS main_category,
                            NULL AS sub_category,
                            'TERTIARY' AS level,
                            pc.main_text_title AS title,
                            o.description,
                            pi.info_text,
                            pc.svg_data,
                            (
                                SELECT JSON_ARRAYAGG(
                                       JSON_OBJECT(
                                           'linkType', pl.link_type,
                                           'description', pl.link_description,
                                           'url', pl.link_url
                                       )
                                )
                                FROM panel_link pl 
                                WHERE pl.organisation_id = o.organisation_id
                            ) AS links,
                            (
                                SELECT JSON_ARRAYAGG(
                                       JSON_OBJECT(
                                           'text', pp.promo_text,
                                           'type', pp.promo_type
                                       )
                                    )
                                    FROM panel_promos pp
                                    WHERE pp.organisation_id = o.organisation_id
                            ) AS promos
                        FROM map_blocks b
                        LEFT JOIN navigations n_target
                            ON b.target_navigation_id = n_target.navigation_id
                        LEFT JOIN organisations o
                            ON b.organisation_id = o.organisation_id
                        LEFT JOIN panel_content pc
                            ON o.organisation_id = pc.organisation_id
                        LEFT JOIN panel_info pi
                            ON o.organisation_id = pi.organisation_id
                        WHERE b.current_navigation_id = ?
                            AND b.NL IS NOT NULL
                        ORDER BY CASE WHEN b.NL = '00' THEN 0 ELSE 1 END, b.NL;
                        """;
                        return jdbc.query(sql, (rs, rowNum) -> {
                            ;
                            String nl = rs.getString("NL");
                            String blockType = rs.getString("block_type");
                            //Forcing the Label for NL='00'
                            if ("00".equals(nl)) {
                                blockType = "Label";
                            }
                            BlockDTO dto = BlockDTO.builder()
                                    .blockId(rs.getLong("block_id"))
                                    .address(rs.getString("address"))
                                    .ns(rs.getString("NS"))
                                    .nr(rs.getString("NR"))
                                    .nl(nl)
                                    .blockType(blockType)
                                    .mainCategory(rs.getString("main_category"))
                                    .subCategory(rs.getString("sub_category"))
                                    .level("TERTIARY")
                                    .title(rs.getString("title"))
                                    .description(rs.getString("description"))
                                    .infoText(rs.getString("info_text"))
                                    .svgData(rs.getString("svg_data"))
                                    .build();

                            //setting target navigation if available
                            long targetNavId = rs.getLong("target_navigation_id");
                            if (!rs.wasNull()) {
                                dto.setTargetNavigationId(targetNavId);
                            }
                            //Setting displayName based on block type within Tertiary
                            if ("Label".equals(dto.getBlockType())) {
                                dto.setDisplayName(dto.getTitle() != null ? dto.getTitle() : "Road");
                            } else if ("Organisation".equals(dto.getBlockType())) {
                                dto.setDisplayName(dto.getTitle() != null ? dto.getTitle() : "Organisation");
                            }
                            // Parse JSON arrays for links and promos
                            try {
                                String linksJson = rs.getString("links");
                                if (linksJson != null && !linksJson.equals("null")) {
                                    dto.setLinks(objectMapper.readValue(linksJson, new TypeReference<List<LinkDTO>>() {}));
                                }

                                String promosJson = rs.getString("promos");
                                if (promosJson != null && !promosJson.equals("null")) {
                                    dto.setPromos(objectMapper.readValue(promosJson, new TypeReference<List<PromoDTO>>() {}));
                                }
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                            return dto;
                        }, navigationId);


    /**
     * Converts database ResultSet to BlockDTO
     * Mapping & JSON arrays parsing (links, promos)
     */
    /*For my Understanding -Kelly
    BlockRowMapper:
    Reads each row of SQL result
    Creates BlockDTO object
    Maps simple fields(ns,nr,categories...)
    Parses JSON fields (links,promos-stored as strings) into Java lists
    returns a complete Block DTO ready for use by service layer
    * */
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
