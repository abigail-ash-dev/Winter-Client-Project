package com.cardiff.comm.service;

import com.cardiff.comm.dto.BlockDTO;
import com.cardiff.comm.model.BlockModel;
import com.cardiff.comm.model.NavigationBlockModel;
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
     * Main Street can have both Navigation and Organisation blocks
     */
    public List<BlockModel> getMainBlocks() {
        List<BlockDTO> mainDTOs = blockRepository.findMainStreetBlocks();

        return mainDTOs.stream()
                .map(dto -> {
                    if ("Organisation".equals(dto.getBlockType())) {
                        return OrganisationBlockModel.fromDTO(dto);
                    } else {
                        return NavigationBlockModel.fromDTO(dto);
                    }
                })
                .collect(Collectors.toList());
    }

    /**
     * Retrieves all Secondary Street blocks for a given navigationId
     * - Returns both Navigation and Organisation blocks
     */
    public List<BlockModel> getSecondaryBlocksByNavigationId(Long navigationId) {
        List<BlockDTO> dtos = blockRepository.findSecondaryStreetBlocksByNavigationId(navigationId);
        List<BlockModel> blocks = new ArrayList<>();

        for (BlockDTO dto : dtos) {
            if ("00".equals(dto.getNr())) {
                // Create NavigationBlockModel for NR=00
                NavigationBlockModel backBlock = new NavigationBlockModel();
                backBlock.setBlockId(dto.getBlockId());
                backBlock.setBlockType("Label");
                backBlock.setLevel("SECONDARY");

                // Set name explicitly: show MainCategory if present, else SubCategory
                String name = dto.getMainCategory() != null ? dto.getMainCategory() : dto.getSubCategory();
                backBlock.setMainCategory(name != null ? name : "N/A");
                backBlock.setName(name != null ? name : "Back to Main Street");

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
    public List<BlockModel> getNavigationTertiaryBlocks(Long navigationId) {
        List<BlockDTO> tertiaryDTOs = blockRepository.findTertiaryLaneBlocksByNavigationId(navigationId);
        List<BlockModel> blocks = new ArrayList<>();

//        for (BlockDTO dto : tertiaryDTOs) {
//            if ("00".equals(dto.getNl())) {
//                //Creating the NavigationBlockModel for NL = 00
//                NavigationBlockModel backBlock = new NavigationBlockModel();
//                backBlock.setBlockId(dto.getBlockId());
//                backBlock.setBlockType("Navigation");
//                backBlock.setLevel("TERTIARY");
//            }
//        }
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



    public OrganisationBlockModel getOrganisationByBlockId(Long blockId) {
        BlockDTO dto = blockRepository.findOrganisationByBlockId(blockId);

        if (dto == null) {
            return null; // or throw custom exception
        }

        return OrganisationBlockModel.fromDTO(dto);
    }
}
