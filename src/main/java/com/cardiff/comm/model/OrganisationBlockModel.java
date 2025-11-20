package com.cardiff.comm.model;

import com.cardiff.comm.dto.BlockDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Organisation block model - represents actual organisations
 * Blocks representing actual organisations (shows info panel when clicked)
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class OrganisationBlockModel extends BlockModel {
    private String title;
    private String description;
    private String infoText;
    private String svgData;

    private InfoPanelModel infoPanel;

    /**
     * Returns organisation name for display
     */
    @Override
    public String getDisplayName() {
        return title != null ? title : address;
    }

    @Override
    public String getBlockType() {
        return "ORGANISATION";
    }

    /**
     * Checks if detailed information is available
     * @return true if title or description exists
     */
    public boolean hasDetailedInfo() {
        return title != null || description != null;
    }

    /**
     * Factory method to convert DTO to Model
     * Convert all information in BlockDTO to OrganizationBlockModel and also create InfoPanelModel
     * @param dto DTO retrieved from database
     * @return converted OrganisationBlockModel
     */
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