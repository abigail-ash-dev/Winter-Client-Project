package com.cardiff.comm.service;

import com.cardiff.comm.dto.BlockDTO;
import com.cardiff.comm.model.BlockModel;
import com.cardiff.comm.model.CategoryBlockModel;
import com.cardiff.comm.model.OrganisationBlockModel;
import com.cardiff.comm.repository.BlockRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer for block business logic
 * Intermediate layer between Repository and Controller
 * - Data retrieval and transformation
 * - Business logic processing
 * - Transaction management
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BlockService {
    private final BlockRepository blockRepository;

    /**
     * Fetches and transforms all Main Street blocks
     * @return List of Main Street Block Models
     */
    public List<CategoryBlockModel> getMainBlocks() {
        List<BlockDTO> mainCategoryDTOs = blockRepository.findMainStreetBlocks();

        return mainCategoryDTOs.stream()
                .map(CategoryBlockModel::fromDTO)
                .collect(Collectors.toList());
    }

    /**
     * Fetch and transform all Secondary Street Blocks
     * @param ns the NS code of the Main Street Block
     * @return List of Secondary Street Blocks
     */
    public List <CategoryBlockModel> getSecondaryBlocks(String ns) {
        List<BlockDTO> secondaryDTOs = blockRepository.findSecondaryStreetBlocks(ns);
        return secondaryDTOs.stream()
                .map(CategoryBlockModel::fromDTO)
                .collect(Collectors.toList());
    }
    public List<BlockModel> getNavigationTertiaryBlocks(Long navigationId) {
        List<BlockDTO> tertiaryDTOs = blockRepository.findTertiaryLaneBlocksByNavigationId(navigationId);
        List<BlockModel> blocks = new ArrayList<>();
        for (BlockDTO dto : tertiaryDTOs) {
            if ("00".equals(dto.getNl())) {
                // Create NavigationBlockModel for NR=00
                NavigationBlockModel backBlock = new NavigationBlockModel();
                backBlock.setBlockId(dto.getBlockId());
                backBlock.setBlockType("Navigation");
                backBlock.setLevel("TERTIARY");

                // Set name explicitly: show MainCategory if present, else SubCategory
                String name = dto.getMainCategory() != null ? dto.getMainCategory() : dto.getSubCategory();
                backBlock.setMainCategory(name != null ? name : "N/A");
                backBlock.setName(name != null ? name : "Back to Secondary Street");

                // targetNavigationId null → getNavigationUrl() returns "/"
                backBlock.setTargetNavigationId(null);

                backBlock.setLinks(dto.getLinks() != null ? dto.getLinks() : List.of());
                backBlock.setPromos(dto.getPromos() != null ? dto.getPromos() : List.of());

                blocks.add(backBlock);
            }
            else if ("Navigation".equals(dto.getBlockType())) {
                blocks.add(NavigationBlockModel.fromDTO(dto));
            }
            else if ("Organisation".equals(dto.getBlockType())) {
                blocks.add(OrganisationBlockModel.fromDTO(dto));
            }
        }

        return blocks;
    }


}
