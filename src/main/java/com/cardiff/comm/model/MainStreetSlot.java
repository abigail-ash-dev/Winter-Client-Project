package com.cardiff.comm.model;

import com.cardiff.comm.dto.BlockDTO;
import lombok.Data;

/**
 * Representation of an address slot on Main Street (1..99).
 * - address: 1..99
 * - block: BlockDTO if occupied, otherwise null
 * - validMove: whether user can drop a block here (empty + allowed by rules)
 */
@Data
public class MainStreetSlot {
    private int address;
    private BlockDTO block;
    private boolean validMove;
    private Long blockId;
    private String displayName;
    private Long targetNavigationId;  // For Navigation blocks - where they lead to



}