package com.cardiff.comm.dto;


import lombok.Data;

/**
 * JSON body for move requests
 */
@Data
public class MoveRequest {

    private int from; // source address (1..99)
    private int to;   // target address (1..99)
    private String blockName;
    private Long navigationId;


    public int getFrom() { return from; }
    public void setFrom(int from) { this.from = from; }

    public int getTo() { return to; }
    public void setTo(int to) { this.to = to; }

    public String getBlockName() { return blockName; }
    public void setBlockName(String blockName) { this.blockName = blockName; }

    public Long getNavigationId() { return navigationId; }
    public void setNavigationId(Long navigationId) { this.navigationId = navigationId; }

}