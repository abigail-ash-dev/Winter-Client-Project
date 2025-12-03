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

    public int getFrom() { return from; }
    public void setFrom(int from) { this.from = from; }
    public int getTo() { return to; }
    public void setTo(int to) { this.to = to; }
}