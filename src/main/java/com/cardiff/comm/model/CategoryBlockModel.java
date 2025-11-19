package com.cardiff.comm.model;

import com.cardiff.comm.dto.BlockDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class CategoryBlockModel extends BlockModel {
    private String name;
    private String description;

    private int childCount;

    @Override
    public String getDisplayName() {
        return name != null ? name : (subCategory != null ? subCategory : mainCategory);
    }

    @Override
    public String getBlockType() {
        return "CATEGORY";
    }

    public boolean isMainCategory() {
        return "MAIN".equals(level);
    }

    public boolean isSubCategory() {
        return "SECONDARY".equals(level);
    }

    public String getNavigationUrl() {
        if (nl != null) {
            return String.format("/blocks/secondary-road?ns=%s&nr=%s", ns, nr);
        } else if (nr != null) {
            return String.format("/blocks/category/%s/%s", ns, nr);
        } else {
            return String.format("/blocks/category/%s", ns);
        }
    }

    public static CategoryBlockModel fromDTO(BlockDTO dto) {
        CategoryBlockModel model = new CategoryBlockModel();

        model.setBlockId(dto.getBlockId());
        model.setAddress(dto.getAddress());
        model.setNs(dto.getNs());
        model.setNr(dto.getNr());
        model.setNl(dto.getNl());

        model.setMainCategory(dto.getMainCategory());
        model.setSubCategory(dto.getSubCategory());
        model.setLevel(dto.getLevel());

        // set category name
        if ("SECONDARY".equals(dto.getLevel())) {
            model.setName(dto.getSubCategory());
        } else {
            model.setName(dto.getMainCategory());
        }

        model.setLinks(dto.getLinks());
        model.setPromos(dto.getPromos());

        return model;
    }
}