package com.cardiff.comm.repository;

import com.cardiff.comm.dto.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Repository for block data access
 * Responsible for querying block information from database
 */
@Repository
@RequiredArgsConstructor
public class BlockManagementRepository {
    private final JdbcTemplate jdbc;
    private final ObjectMapper objectMapper;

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
     *
     * @return Optional containing the ID, or empty if retrieval fails
     */
    public Optional<String> retrieveLastInsertId() {
        try {
            String id = jdbc.queryForObject("SELECT LAST_INSERT_ID()", String.class);
            return Optional.ofNullable(id);
        } catch (DataAccessException e) {
            e.printStackTrace(); // print exception
            return Optional.empty();
        }
    }

    /**fetch the most recent block ID from the blocks table as a fallback if the last-inserted ID isn’t available.*/
    public Optional<String> getLatestBlockIdFallback() {
        try {
            String id = jdbc.queryForObject(
                    "SELECT block_id FROM blocks ORDER BY block_id DESC LIMIT 1",
                    String.class
            );
            System.out.println("DEBUG: Fallback latest block_id -> " + id);
            return Optional.ofNullable(id);
        } catch (Exception e) {
            e.printStackTrace();
            return Optional.empty();
        }
    }
    /**
     * Inserts a new navigation record
     *
     * @param name        organisation display name
     * @param description brief description
     * @return true if insert succeeds, false otherwise
     */
    public boolean insertNavigationBlock(String name, String description, String svg) {
        String sql = """
                INSERT INTO navigations (name, description, svg_data)
                VALUES (?, ?, ?)
                """;
        try {
            jdbc.update(sql, name, description, svg);
            return true;
        } catch (DataAccessException e) {
            return false;
        }
    }

    /**
     * Inserts a new organisation record
     *
     * @param businessId  unique business identifier (position + name)
     * @param name        organisation display name
     * @param description brief description
     * @param organiserId
     * @return true if insert succeeds, false otherwise
     */
    public boolean insertOrganisationBlock(String businessId, String name, String description, Long organiserId) {
        String sql = """
                INSERT INTO organisations (business_id, name, description, organiser_id)
                VALUES (?, ?, ?,?)
                """;
        try {
            jdbc.update(sql, businessId, name, description, organiserId);
            return true;
        } catch (DataAccessException e) {
            return false;
        }
    }

    /**
     * Finds the last block position in a specific street
     * Used to calculate the next block's position
     *
     * @param navId current street's navigation ID
     * @return last block's NS/NR/NL values, null if street is empty
     */
    public BlockPositionDTO findLastBlockPosition(String navId) {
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
     * Finds the position of a Navigation block in its parent street
     * Used when creating Label block to inherit parent's position info
     *
     * @param navId the Navigation block's ID to look up
     * @return NS/NR/NL values of the Navigation block, null if not found
     */
    public BlockPositionDTO findNavigationBlockPosition(String navId) {
        String sql = """
                SELECT NS, NR, NL 
                FROM map_blocks 
                WHERE target_navigation_id = ?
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
     * Inserts a new map_block record
     *
     * @param blockType    block type (Label, Navigation, Organisation)
     * @param navId        current street's navigation ID
     * @param targetNavId  target navigation ID (only for Navigation type, null otherwise)
     * @param ns           Main Street position (00-99)
     * @param nr           Secondary Road position (00-99, nullable)
     * @param nl           Tertiary Lane position (00-99, nullable)
     * @param position     full position code (NS + NR + NL)
     * @param orgId        organisation ID (only for Organisation type, null otherwise)
     * @return true if insert succeeds, false otherwise
     */
    public boolean insertMapBlock(String blockType, String navId, String targetNavId, String ns, String nr, String nl, String position, String orgId) {
        String sql = """
                INSERT INTO map_blocks (block_type, current_navigation_id, target_navigation_id, organisation_id, NS, NR, NL, position)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try {
            jdbc.update(sql, blockType, navId, targetNavId, orgId, ns, nr, nl, position);
            return true;
        } catch (DataAccessException e) {
            return false;
        }
    }

    /**
     * Inserts panel content (SVG icon and main text) for an organisation
     *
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
     *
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
     *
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
     *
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
     * Updates Organisation Details (Name, Description)
     *
     * @param orgId Organisation ID
     * @param name Organisation Name
     * @param description Organisation Description
     */
    public void updateOrganisation(Long orgId, String name, String description) {
        String sql = "UPDATE organisations SET name = ?, description = ? WHERE organisation_id = ?";
        jdbc.update(sql, name, description, orgId);
    }

    /**
     * Updates Organisation's Panel Content Details
     *
     * @param orgId Organisation ID
     * @param title Organisation Name
     * @param content Organisation Info Panel Contents
     */
    public void updatePanelContent(Long orgId, String title, String content) {
        String sql = "UPDATE panel_content SET main_text_title = ?, main_text_content = ? WHERE organisation_id = ?";
        int updated = jdbc.update(sql,title, content, orgId);

        if (updated == 0) {
            String currentSvg = jdbc.queryForObject(
                    "SELECT svg_data FROM blocks WHERE id = ?",
                    String.class,
                    orgId
            );
            insertPanelContent(title, currentSvg, content, String.valueOf(orgId));
        }
    }

    /**
     * Updates Organisation's Text Field
     *
     * @param orgId Organisation ID
     * @param infoText Organisation Info Text Field
     */
    public void updatePanelInfo(Long orgId, String infoText) {
        String sql = "UPDATE panel_info SET info_text = ? WHERE organisation_id = ?";
        int updated = jdbc.update(sql, infoText, orgId);

        if (updated == 0) {
            insertPanelInfo(infoText, String.valueOf(orgId));
        }
    }

    /**
     * Deletes the Organisation's Links
     *
     * @param orgId Organisation ID
     */
    public void deletePanelLinks(Long orgId) {
        jdbc.update("DELETE FROM panel_link WHERE organisation_id = ?", orgId);
    }

    /**
     * Deletes the Organisation's Promos
     *
     * @param orgId Organisation ID
     */
    public void deletePanelPromos(Long orgId) {
        jdbc.update("DELETE FROM panel_promos WHERE organisation_id = ?", orgId);
    }
}