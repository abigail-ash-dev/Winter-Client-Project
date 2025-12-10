package com.cardiff.comm.repository;

import com.cardiff.comm.dto.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class BlockMovementRepository {
    private final JdbcTemplate jdbc;
    private final ObjectMapper objectMapper;

    /**============MOVING MAIN STREET BLOCKS====================*/
    /**
     * Returns the block (BlockDTO) that occupies a given main-street numeric address (NS).
     * Correctly sets displayName for Organisation, Navigation, and Label blocks.
     */
    public BlockDTO getBlockByMainAddress(int address) {
        String sql = """
    SELECT
        b.block_id,
        b.position AS address,
        b.NS, b.NR, b.NL,
        b.block_type,
        b.target_navigation_id,
        o.name AS org_name,        -- organisation name
        n_target.name AS nav_name, -- navigation block name
        n_target.name AS main_category, -- use for display
        '' AS sub_category,
        'MAIN' AS level,
        '' AS description,
        '' AS svg_data,
        '' AS links,
        '' AS promos
    FROM map_blocks b
    LEFT JOIN organisations o       ON b.organisation_id = o.organisation_id
    LEFT JOIN navigations n_target  ON b.target_navigation_id = n_target.navigation_id
    WHERE b.current_navigation_id = 1
      AND CAST(b.NS AS UNSIGNED) = ?
    LIMIT 1
    """;

        List<BlockDTO> list = jdbc.query(sql, (rs, rowNum) -> {
            BlockDTO dto = new BlockDTO();
            dto.setBlockId(rs.getLong("block_id"));
            dto.setAddress(rs.getString("address"));
            dto.setNs(rs.getString("NS"));
            dto.setNr(rs.getString("NR"));
            dto.setNl(rs.getString("NL"));
            String blockType = rs.getString("block_type");
            dto.setBlockType(blockType);
            dto.setLevel(rs.getString("level"));

            // Set displayName correctly for Main Street
            if ("Organisation".equals(blockType)) {
                dto.setDisplayName(rs.getString("org_name"));
            } else if ("Navigation".equals(blockType)) {
                String navName = rs.getString("main_category"); // use main_category from query
                dto.setDisplayName(navName != null && !navName.isBlank() ? navName : "Navigation");
            } else if ("Label".equals(blockType)) {
                dto.setDisplayName(dto.getNs() != null ? dto.getNs() : "Street");
            } else {
                dto.setDisplayName("Block");
            }

            return dto;
        }, address);

        return list.isEmpty() ? null : list.get(0);
    }

    /**
     * Max NS for main street
     */
    public int getMaxMainAddress() {
        String sql = "SELECT COALESCE(MAX(CAST(NS AS UNSIGNED)), 0) FROM map_blocks WHERE current_navigation_id = 1 AND NS IS NOT NULL";
        Integer max = jdbc.queryForObject(sql, Integer.class);
        return max == null ? 0 : max;
    }


/**============MOVING SECONDARY STREET BLOCKS====================*/
    /** Get a secondary block by NR and navigationId */
    public BlockDTO getBlockBySecondaryAddress(int address, Long navigationId) {
        String padded = String.format("%02d", address);
        String sql = "SELECT * FROM map_blocks WHERE NR = ? AND current_navigation_id = ?";

        List<BlockDTO> result = jdbc.query(sql, new Object[]{padded, navigationId}, (rs, rowNum) -> {
            BlockDTO dto = new BlockDTO();
            dto.setBlockId(rs.getLong("block_id"));
            dto.setAddress(rs.getString("position"));  // <-- FIXED
            dto.setNs(rs.getString("NS"));
            dto.setNr(rs.getString("NR"));
            dto.setNl(rs.getString("NL"));
            dto.setBlockType(rs.getString("block_type"));
            dto.setLevel("SECONDARY");
            return dto;
        });

        return result.isEmpty() ? null : result.get(0);
    }

    /**
     * Check if a secondary address (NR) is already used for a navigation lane
     */
    public boolean isSecondaryAddressOccupied(int address, Long navigationId) {
        return getBlockBySecondaryAddress(address, navigationId) != null;
    }

    /** Get max NR for a navigation lane */
    public int getMaxSecondaryAddress(Long navigationId) {
        String sql = """
            SELECT COALESCE(MAX(CAST(NR AS UNSIGNED)), 0)
            FROM map_blocks
            WHERE current_navigation_id = ? AND NR IS NOT NULL
        """;
        Integer max = jdbc.queryForObject(sql, Integer.class, navigationId);
        return max == null ? 0 : max;
    }

    /**============MOVING TERTIARY STREET BLOCKS====================*/
    /** Get a tertiary block by NL and navigationId */
    public BlockDTO getBlockByTertiaryAddress(int address, Long navigationId) {
        String padded = String.format("%02d", address);
        String sql = "SELECT * FROM map_blocks WHERE NL = ? AND current_navigation_id = ?";

        List<BlockDTO> result = jdbc.query(sql, new Object[]{padded, navigationId}, (rs, rowNum) -> {
            BlockDTO dto = new BlockDTO();
            dto.setBlockId(rs.getLong("block_id"));
            dto.setAddress(rs.getString("position"));   // same as secondary
            dto.setNs(rs.getString("NS"));
            dto.setNr(rs.getString("NR"));
            dto.setNl(rs.getString("NL"));              // <-- TERTIARY FIELD
            dto.setBlockType(rs.getString("block_type"));
            dto.setLevel("TERTIARY");
            return dto;
        });
        System.out.println("DEBUG(CONTROLLER2): repository called with navigationId=" + navigationId);
        return result.isEmpty() ? null : result.get(0);
    }


    /** Check if tertiary address is already taken */
    public boolean isTertiaryAddressOccupied(int address, Long navigationId) {
        return getBlockByTertiaryAddress(address, navigationId) != null;
    }

    public int getMaxTertiaryAddress(Long navigationId) {
        String sql = "SELECT COALESCE(MAX(NL), 0) FROM map_blocks WHERE current_navigation_id = ?";
        return jdbc.queryForObject(sql, Integer.class, navigationId);
    }
    /** Get all secondary streets (no navigation filter) */
    public List<BlockDTO> findAllSecondaryStreets() {
        String sql = """
        SELECT
            b.block_id,
            b.NS,
            b.NR,
            b.NL,
            b.block_type,
            n_target.name AS street_name
        FROM map_blocks b
        LEFT JOIN navigations n_target
            ON b.target_navigation_id = n_target.navigation_id
        WHERE b.NR IS NULL    -- secondary street, not a block
          AND b.NL IS NULL    -- ensure not tertiary
          AND b.block_type = 'Navigation'
        ORDER BY b.NS
    """;

        return jdbc.query(sql, (rs, rowNum) -> {
            BlockDTO dto = new BlockDTO();
            dto.setBlockId(rs.getLong("block_id"));
            dto.setNs(rs.getString("NS"));
            dto.setNr(rs.getString("NR"));  // should be null for secondary streets
            dto.setNl(rs.getString("NL"));  // should be null
            dto.setBlockType(rs.getString("block_type"));
            dto.setLevel("SECONDARY");
            dto.setDisplayName(rs.getString("street_name"));

            return dto;
        });
    }

    /** Get all tertiary streets (lanes under secondary streets) */
    public List<BlockDTO> findAllTertiaryStreets() {
        String sql = """
    SELECT
        b.block_id,
        b.NS,
        b.NR,
        b.NL,
        b.block_type,
          b.target_navigation_id,
        n_target.name AS street_name
    FROM map_blocks b
    LEFT JOIN navigations n_target
        ON b.target_navigation_id = n_target.navigation_id
    WHERE b.NR IS NOT NULL   -- belongs to a secondary street
      AND b.NL IS NULL       -- ensure this is a tertiary street, not a block
      AND b.block_type = 'Navigation'
    ORDER BY b.NS, b.NR
    """;

        return jdbc.query(sql, (rs, rowNum) -> {
            BlockDTO dto = new BlockDTO();
            dto.setBlockId(rs.getLong("block_id"));  // this will act as navigationId in JS
            dto.setNs(rs.getString("NS"));
            dto.setNr(rs.getString("NR"));
            dto.setNl(rs.getString("NL"));
            dto.setBlockType(rs.getString("block_type"));
            dto.setLevel("TERTIARY");
            dto.setDisplayName(rs.getString("street_name"));
            dto.setTargetNavigationId(rs.getLong("target_navigation_id"));
            if (rs.wasNull()) dto.setTargetNavigationId(null);


            return dto;
        });
    }

    public int updateFullNavigation(long blockId, String ns, String nr, String nl, String position) {
        try {
            // Debug: log block info before update
            String beforeUpdate = jdbc.queryForObject(
                    "SELECT block_id, NS, NR, NL, position FROM map_blocks WHERE block_id = ?",
                    (rs, rowNum) -> "Block ID: " + rs.getLong("block_id") +
                            ", NS: " + rs.getString("NS") +
                            ", NR: " + rs.getString("NR") +
                            ", NL: " + rs.getString("NL") +
                            ", Position: " + rs.getString("position"),
                    blockId
            );
            System.out.println("=== updateFullNavigation: MOVE DEBUG BEFORE UPDATE ===\n" + beforeUpdate);

            // Perform the update
            String sql = "UPDATE map_blocks SET NS = ?, NR = ?, NL = ?, position = ?, updated_at = NOW() WHERE block_id = ?";
            int rowsAffected = jdbc.update(sql, ns, nr, nl, position, blockId);

            // Debug: log block info after update
            String afterUpdate = jdbc.queryForObject(
                    "SELECT block_id, NS, NR, NL, position FROM map_blocks WHERE block_id = ?",
                    (rs, rowNum) -> "Block ID: " + rs.getLong("block_id") +
                            ", NS: " + rs.getString("NS") +
                            ", NR: " + rs.getString("NR") +
                            ", NL: " + rs.getString("NL") +
                            ", Position: " + rs.getString("position"),
                    blockId
            );
            System.out.println("=== updateFullNavigation: MOVE DEBUG AFTER UPDATE ===\n" + afterUpdate);

            return rowsAffected;
        } catch (DataAccessException e) {
            e.printStackTrace();
            return 0;
        }
    }
}
