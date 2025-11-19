package com.cardiff.comm.model;

import com.cardiff.comm.dto.LinkDTO;
import com.cardiff.comm.dto.PromoDTO;
import lombok.Data;

import java.util.List;

@Data
public abstract class BlockModel {
    protected Long blockId;
    protected String address;
    protected String ns;
    protected String nr;
    protected String nl;

    protected String mainCategory;
    protected String subCategory;
    protected String level;

    protected List<LinkDTO> links;
    protected List<PromoDTO> promos;

    // common business logic
    public abstract String getDisplayName();
    public abstract String getBlockType();
}