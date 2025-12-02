package com.cardiff.comm.repository;

import com.cardiff.comm.dto.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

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
     * - Blocks belonging to Main Street (navigation_id = 1)
     * - Includes Label block and Navigation blocks
     *
     * @return List of Main Street Block DTOs
     */
    public List<BlockDTO> findMainStreetBlocks() {
        String sql = """
                SELECT
                    b.block_id,
                    b.position AS address,
                    b.NS, b.NR, b.NL,
                    b.block_type,
                    b.target_navigation_id,
                    CASE
                            WHEN b.block_type = 'Label' THEN n_current.name
                            ELSE n_target.name
                        END AS main_category,
                    NULL AS sub_category,
                    'MAIN' AS level,
                    pc.main_text_title AS title,
                    CASE
                            WHEN b.block_type = 'Label' THEN n_current.description
                            WHEN b.block_type = 'Navigation' THEN n_target.description
                            WHEN b.block_type = 'Organisation' THEN o.description
                            ELSE NULL
                        END AS description,
                    pi.info_text,
                    CASE
                            WHEN b.block_type = 'Label' THEN n_current.svg_data
                            WHEN b.block_type = 'Navigation' THEN n_target.svg_data
                            WHEN b.block_type = 'Organisation' THEN pc.svg_data
                            ELSE NULL
                        END AS svg_data,                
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
                LEFT JOIN navigations n_current
                    ON b.current_navigation_id = n_current.navigation_id
                LEFT JOIN navigations n_target 
                    ON b.target_navigation_id = n_target.navigation_id
                LEFT JOIN organisations o 
                    ON b.organisation_id = o.organisation_id
                LEFT JOIN panel_content pc 
                    ON o.organisation_id = pc.organisation_id
                LEFT JOIN panel_info pi 
                    ON o.organisation_id = pi.organisation_id
                WHERE b.current_navigation_id = 1
                ORDER BY b.NS
                """;

        return jdbc.query(sql, new BlockRowMapper());
    }


    /**
     * Retrieves all Secondary Street blocks for a given navigation level.
     * Uses the navigationId (current_navigation_id) to load only the blocks
     * * belonging to the selected secondary category. Returns all blocks where:
     * * - NR is not null (secondary row)
     * * - NL is null (not a tertiary block)
     * Join navigation,organisation and panel tables
     * Build JSON arrays for links/promos
     * Convert beach row into BlockDTO
     * Applies rules for display:
     * NR 00 → Label
     * Labels show NS
     * Navigation blocks show category name
     * Organisation blocks show title
     * Parses JSON into Java objects.
     */
    public List<BlockDTO> findSecondaryStreetBlocksByNavigationId(Long navigationId) {
        String sql = """
                    SELECT
                        b.block_id,
                        b.position AS address,
                        b.NS,
                        b.NR,
                        b.NL,
                        b.block_type,
                        b.target_navigation_id,
                        CASE
                                WHEN n_target.name IS NOT NULL THEN n_target.name
                                WHEN o.name IS NOT NULL THEN o.name
                                WHEN b.block_type = 'Label' THEN n_current.name
                                ELSE 'Unnamed Block'
                            END AS main_category,
                        NULL AS sub_category,
                        'SECONDARY' AS level,
                        pc.main_text_title AS title,
                        CASE
                                WHEN b.block_type = 'Label' THEN n_current.description
                                WHEN b.block_type = 'Navigation' THEN n_target.description
                                WHEN b.block_type = 'Organisation' THEN o.description
                                ELSE NULL
                            END AS description,
                        pi.info_text,
                        CASE
                                WHEN b.block_type = 'Label' THEN n_current.svg_data
                                WHEN b.block_type = 'Navigation' THEN n_target.svg_data
                                WHEN b.block_type = 'Organisation' THEN pc.svg_data
                                ELSE NULL
                            END AS svg_data,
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
                    LEFT JOIN navigations n_current
                        ON b.current_navigation_id = n_current.navigation_id
                    LEFT JOIN navigations n_target
                        ON b.target_navigation_id = n_target.navigation_id
                    LEFT JOIN organisations o
                        ON b.organisation_id = o.organisation_id
                    LEFT JOIN panel_content pc
                        ON o.organisation_id = pc.organisation_id
                    LEFT JOIN panel_info pi
                        ON o.organisation_id = pi.organisation_id
                    LEFT JOIN block_labels bl
                        ON b.NS = bl.NS
                        AND b.NR = bl.NR
                        AND bl.NL IS NULL
                    WHERE b.current_navigation_id = ?
                      AND b.NL IS NULL
                    ORDER BY CASE WHEN b.NR = '00' THEN 0 ELSE 1 END, b.NR;
                """;

        //Extract NR and blockType
        return jdbc.query(sql, (rs, rowNum) -> {
            String nr = rs.getString("NR");
            String blockType = rs.getString("block_type");

            // Force Label for NR='00'-ensure first secondary block is treated as label
            if ("00".equals(nr)) {
                blockType = "Label";
            }

            //Build blockDTO
            BlockDTO dto = BlockDTO.builder()
                    .blockId(rs.getLong("block_id"))
                    .address(rs.getString("address"))
                    .ns(rs.getString("NS"))
                    .nr(nr)
                    .nl(rs.getString("NL"))
                    .blockType(blockType)
                    .mainCategory(rs.getString("main_category"))
                    .subCategory(rs.getString("sub_category"))
                    .level("SECONDARY")
                    .title(rs.getString("title"))
                    .description(rs.getString("description"))
                    .infoText(rs.getString("info_text"))
                    .svgData(rs.getString("svg_data"))
                    .build();

            // Set targetNavigationId(ID of the destination block for a navigation block) if available-Prevents DTO from getting an invalid ID
            long targetNavId = rs.getLong("target_navigation_id");
            if (!rs.wasNull()) {
                dto.setTargetNavigationId(targetNavId);
            }

            // Set displayName based on block type
            if ("Label".equals(dto.getBlockType())) {
                // Label shows NS (street number) or a default
                dto.setDisplayName(dto.getNs() != null ? dto.getNs() : "Street");
            } else if ("Navigation".equals(dto.getBlockType())) {
                // Navigation shows mainCategory
                dto.setDisplayName(dto.getMainCategory() != null ? dto.getMainCategory() : "Subcategory");
            } else if ("Organisation".equals(dto.getBlockType())) {
                // Organisation shows title
                dto.setDisplayName(dto.getTitle() != null ? dto.getTitle() : "Organisation");
            }

            // Parse JSON arrays for links and promos
            try {
                String linksJson = rs.getString("links");
                if (linksJson != null && !linksJson.equals("null")) {
                    dto.setLinks(objectMapper.readValue(linksJson, new TypeReference<List<LinkDTO>>() {
                    }));
                }

                String promosJson = rs.getString("promos");
                if (promosJson != null && !promosJson.equals("null")) {
                    dto.setPromos(objectMapper.readValue(promosJson, new TypeReference<List<PromoDTO>>() {
                    }));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            // DEBUG: show block info
            System.out.printf("DEBUG: blockType=%s | name=%s | NR=%s%n",
                    dto.getBlockType(),
                    dto.getDisplayName(),
                    dto.getNr() != null ? dto.getNr() : "N/A"
            );

            return dto;
        }, navigationId);
    }

    /**
     * Takes a block ID
     * Fetches one organisation block
     * Combines data from organisations, panel_content, panel_info, panel_promos, panel_link
     * Returns a BlockDTO ready for the info panel.
     */
    public BlockDTO findOrganisationByBlockId(Long blockId) {
        String sql = """
                    SELECT
                        b.block_id,
                        b.position AS address,
                        b.NS, b.NR, b.NL,
                        b.block_type,
                        o.description,
                        pc.main_text_title AS title,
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
                    LEFT JOIN organisations o ON b.organisation_id = o.organisation_id
                    LEFT JOIN panel_content pc ON o.organisation_id = pc.organisation_id
                    LEFT JOIN panel_info pi ON o.organisation_id = pi.organisation_id
                    WHERE b.block_id = ?
                """;

        return jdbc.queryForObject(sql, (rs, rowNum) -> {
            BlockDTO dto = new BlockDTO();
            dto.setBlockId(rs.getLong("block_id"));
            dto.setAddress(rs.getString("address"));
            dto.setNs(rs.getString("NS"));
            dto.setNr(rs.getString("NR"));
            dto.setNl(rs.getString("NL"));
            dto.setBlockType(rs.getString("block_type"));
            dto.setTitle(rs.getString("title"));
            dto.setDescription(rs.getString("description"));
            dto.setInfoText(rs.getString("info_text"));
            dto.setSvgData(rs.getString("svg_data"));

            // Parse JSON arrays for links and promos
            try {
                String linksJson = rs.getString("links");
                if (linksJson != null && !linksJson.equals("null")) {
                    dto.setLinks(objectMapper.readValue(linksJson, new TypeReference<List<LinkDTO>>() {
                    }));
                }

                String promosJson = rs.getString("promos");
                if (promosJson != null && !promosJson.equals("null")) {
                    dto.setPromos(objectMapper.readValue(promosJson, new TypeReference<List<PromoDTO>>() {
                    }));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            return dto;
        }, blockId);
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
        return jdbc.query(
                sql, (rs, rowNum) -> {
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
                }, navigationId
        );
    }

    /**
     * Retrieves navigation hierarchy
     */
    public List<BlockHierarchyDTO> retrieveBlockHierarchy() {
        String sql = """
            SELECT
                b.position,
                n.navigation_id,
                n.name AS category,
                n.description,
                CASE
                    WHEN n.description LIKE '%category%' THEN 'SECONDARY'
                    WHEN n.description LIKE '%under%' THEN 'TERTIARY'
                END AS level,
                parent.name AS parent
            FROM navigations n
            LEFT JOIN map_blocks b ON b.target_navigation_id = n.navigation_id
            LEFT JOIN navigations parent ON b.current_navigation_id = parent.navigation_id
            WHERE n.description LIKE '%category%'
               OR n.description LIKE '%under%'
    """;

        return jdbc.query(sql, (rs, rowNum) -> {
            return BlockHierarchyDTO.builder()
                    .position(rs.getString("position"))
                    .navigationId(rs.getString("navigation_id"))
                    .category(rs.getString("category"))
                    .description(rs.getString("description"))
                    .level(rs.getString("level"))
                    .parentCategory(rs.getString("parent"))
                    .build();
        });
    }


    /**
     * Retrieves the last auto-generated ID from the database
     * @return Optional containing the ID, or empty if retrieval fails
     */
    public Optional<String> retrieveLastInsertId() {
        try {
            String id = jdbc.queryForObject("SELECT LAST_INSERT_ID()", String.class);
            return Optional.ofNullable(id);
        } catch (DataAccessException e) {
            return Optional.empty();
        }
    }

    /**
     * Inserts a new organisation record
     * @param businessId unique business identifier (position + name)
     * @param name       organisation display name
     * @param description brief description
     * @return true if insert succeeds, false otherwise
     */
    public boolean insertOrganisationBlock(String businessId, String name, String description) {
        String sql = """
            INSERT INTO organisations (business_id, name, description)
            VALUES (?, ?, ?)
            """;
        try {
            jdbc.update(sql, businessId, name, description);
            return true;
        } catch (DataAccessException e) {
            return false;
        }
    }

    /**
     * Retrieves the last block position for a given navigation street
     * Used to calculate the next available position
     * @param navId navigation(street) ID
     * @return BlockPositionDTO with NS/NR/NL values, or null if street is empty
     */
    public BlockPositionDTO retrieveLastPosition(String navId) {
        String sql = """
            SELECT NS, NR, NL 
            FROM map_blocks 
            WHERE current_navigation_id = ?
            ORDER BY position DESC
            LIMIT 1
            """;
        try {
            Map<String, Object> last = jdbc.queryForMap(sql, navId);
            BlockPositionDTO dto = new BlockPositionDTO();
            dto.setNs((String) last.get("NS"));
            dto.setNr((String) last.get("NR"));
            dto.setNl((String) last.get("NL"));
            return dto;
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    /**
     * Inserts a new map block linking an organisation to a street position
     * @param navId    current navigation/street ID
     * @param ns       Main Street position
     * @param nr       Secondary Road position (nullable)
     * @param nl       Tertiary Lane position (nullable)
     * @param position full position code
     * @param orgId    organisation ID to link
     * @return true if insert succeeds, false otherwise
     */
    public boolean insertMapBlock(String navId, String ns, String nr, String nl, String position, String orgId) {
        String sql = """
            INSERT INTO map_blocks (block_type, current_navigation_id, organisation_id, NS, NR, NL, position)
            VALUES ('Organisation', ?, ?, ?, ?, ?, ?)
            """;
        try {
            jdbc.update(sql, navId, orgId, ns, nr, nl, position);
            return true;
        } catch (DataAccessException e) {
            return false;
        }
    }

    /**
     * Inserts panel content (SVG icon and main text) for an organisation
     * @param svgData     SVG markup for the block icon
     * @param title       main text title
     * @param description main text content
     * @param orgId       organisation ID
     * @return true if insert succeeds, false otherwise
     */
    public boolean insertPanelContent(String svgData, String title, String description, String orgId) {
        String sql = """
            INSERT INTO panel_content (organisation_id, svg_data, main_text_title, main_text_content)
            VALUES (?, ?, ?, ?)
            """;
        try {
            jdbc.update(sql, orgId, svgData, title, description);
            return true;
        } catch (DataAccessException e) {
            return false;
        }
    }

    /**
     * Inserts panel info (address) for an organisation
     * @param content address text
     * @param orgId   organisation ID
     * @return true if insert succeeds, false otherwise
     */
    public boolean insertPanelInfo(String content, String orgId) {
        String sql = """
            INSERT INTO panel_info (organisation_id, info_text, info_category)
            VALUES (?, ?, 'address')
            """;
        try {
            jdbc.update(sql, orgId, content);
            return true;
        } catch (DataAccessException e) {
            return false;
        }
    }

    /**
     * Inserts a social media link for an organisation
     * @param type    link type (e.g., "Instagram", "Facebook")
     * @param content link content
     * @param orgId   organisation ID
     * @return true if insert succeeds, false otherwise
     */
    public boolean insertPanelLink(String type, String content, String orgId) {
        String sql = """
            INSERT INTO panel_link (organisation_id, link_type, link_description)
            VALUES (?, ?, ?)
            """;
        try {
            jdbc.update(sql, orgId, type, content);
            return true;
        } catch (DataAccessException e) {
            return false;
        }
    }

    /**
     * Inserts a promotional text for an organisation
     * @param type    promo type ("weekly" or "daily")
     * @param content promotional text
     * @param orgId   organisation ID
     * @return true if insert succeeds, false otherwise
     */
    public boolean insertPanelPromo(String type, String content, String orgId) {
        String sql = """
            INSERT INTO panel_promos (organisation_id, promo_type, promo_text)
            VALUES (?, ?, ?)
            """;
        try {
            jdbc.update(sql, orgId, type, content);
            return true;
        } catch (DataAccessException e) {
            return false;
        }
    }

    /**
     * Converts database ResultSet to BlockDTO
     * Mapping & JSON arrays parsing (links, promos)
     */
    private class BlockRowMapper implements RowMapper<BlockDTO> {
        @Override
        public BlockDTO mapRow(ResultSet rs, int rowNum) throws SQLException {
            BlockDTO dto = BlockDTO.builder()
                    .blockId(rs.getLong("block_id"))
                    .address(rs.getString("address"))
                    .ns(rs.getString("NS"))
                    .nr(rs.getString("NR"))
                    .nl(rs.getString("NL"))
                    .blockType(rs.getString("block_type"))
                    .mainCategory(rs.getString("main_category"))
                    .subCategory(rs.getString("sub_category"))
                    .level(rs.getString("level"))
                    .title(rs.getString("title"))
                    .description(rs.getString("description"))
                    .infoText(rs.getString("info_text"))
                    .svgData(rs.getString("svg_data"))
                    .build();

            // add target_navigation_id
            try {
                long targetNavId = rs.getLong("target_navigation_id");
                if (!rs.wasNull()) {
                    dto.setTargetNavigationId(targetNavId);
                }
            } catch (Exception e) {
                // column not exists - ignore
            }

            // Parse JSON arrays for links and promos
            try {
                String linksJson = rs.getString("links");
                if (linksJson != null && !linksJson.equals("null")) {
                    List<LinkDTO> links = objectMapper.readValue(
                            linksJson,
                            new TypeReference<List<LinkDTO>>() {
                            }
                    );
                    dto.setLinks(links);
                }

                String promosJson = rs.getString("promos");
                if (promosJson != null && !promosJson.equals("null")) {
                    List<PromoDTO> promos = objectMapper.readValue(
                            promosJson,
                            new TypeReference<List<PromoDTO>>() {
                            }
                    );
                    dto.setPromos(promos);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            return dto;
        }
    }
}