package com.cardiff.comm.model;

import com.cardiff.comm.dto.BlockDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class OrganisationBlockModel extends BlockModel {
    private String title;
    private String description;
    private String infoText;
    private String svgData;

    private InfoPanelModel infoPanel;

    @Override
    public String getDisplayName() {
        return title != null ? title : address;
    }

    @Override
    public String getBlockType() {
        return "ORGANISATION";
    }

    public boolean hasDetailedInfo() {
        return title != null || description != null;
    }

    // Factory method
    public static OrganisationBlockModel fromDTO(BlockDTO dto) {
        OrganisationBlockModel model = new OrganisationBlockModel();

        // address info
        model.setBlockId(dto.getBlockId());
        model.setAddress(dto.getAddress());
        model.setNs(dto.getNs());
        model.setNr(dto.getNr());
        model.setNl(dto.getNl());

        // category info
        model.setMainCategory(dto.getMainCategory());
        model.setSubCategory(dto.getSubCategory());
        model.setLevel(dto.getLevel());

        // basic info
        model.setTitle(dto.getTitle());
        model.setDescription(dto.getDescription());
        model.setInfoText(dto.getInfoText());
        model.setSvgData(dto.getSvgData());
        model.setLinks(dto.getLinks());
        model.setPromos(dto.getPromos());

        // create info panel
        model.setInfoPanel(InfoPanelModel.fromBlockDTO(dto));

        return model;
    }
}