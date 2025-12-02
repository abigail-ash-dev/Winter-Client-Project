package com.cardiff.comm.service;

import com.cardiff.comm.dto.BlockDTO;
import com.cardiff.comm.dto.BlockHierarchyDTO;
import com.cardiff.comm.model.BlockHierarchyModel;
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
        //fetch secondary blocks(DTOs) from DB and create a list of BlockModels
        List<BlockDTO> dtos = blockRepository.findSecondaryStreetBlocksByNavigationId(navigationId);
        List<BlockModel> blocks = new ArrayList<>();

        //For NR="00" manually build a NavigationBlockModel for it:
        for (BlockDTO dto : dtos) {
            if ("00".equals(dto.getNr())) {
                // Create NavigationBlockModel for NR=00
                NavigationBlockModel backBlock = new NavigationBlockModel();
                backBlock.setBlockId(dto.getBlockId());
                backBlock.setBlockType("Label");
                backBlock.setLevel("SECONDARY");

                // Set name explicitly: show name of street/category else display "Back to Main Street"
                String name = dto.getMainCategory() != null ? dto.getMainCategory() : dto.getSubCategory();
                backBlock.setName(name != null ? name : "Back to Main Street");

                // Set Description
                backBlock.setDescription(dto.getDescription());

                // targetNavigationId null → getNavigationUrl() returns "/"-back to main street
                backBlock.setTargetNavigationId(null);

                //copy promos and links
                backBlock.setLinks(dto.getLinks() != null ? dto.getLinks() : List.of());
                backBlock.setPromos(dto.getPromos() != null ? dto.getPromos() : List.of());

                //add to result
                blocks.add(backBlock);
            }
            //Build NavigationBlockModel using a helper method (fromDTO) and add it to the result
            else if ("Navigation".equals(dto.getBlockType())) {
                blocks.add(NavigationBlockModel.fromDTO(dto));
            }
            //Build OrganisationBlockModel using a helper method (fromDTO) and add it to the result
            else if ("Organisation".equals(dto.getBlockType())) {
                blocks.add(OrganisationBlockModel.fromDTO(dto));
            }
        }

        //list of what front end uses
        return blocks;
    }

    /**
     * Fetch an organisation block (DTO) from the database
     * Convert it into an OrganisationBlockModel
     * Return it for use in the info panel when the user clicks on an organisation block.*/
    public OrganisationBlockModel getOrganisationByBlockId(Long blockId) {
        BlockDTO dto = blockRepository.findOrganisationByBlockId(blockId);

        //If the block ID does not match any organisation,return null
        if (dto == null) {
            return null; // or throw custom exception
        }

        //Convert DTO to OrganisationBlockModel
        return OrganisationBlockModel.fromDTO(dto);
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

    /**
     * Fetches block hierarchy data for location selection dropdowns
     * Returns SECONDARY and TERTIARY level navigations with their parent relationships
     */
    public List<BlockHierarchyModel> getBlockHierarchyList() {
        List<BlockHierarchyDTO> mainDTOs = blockRepository.retrieveBlockHierarchy();
        return mainDTOs.stream()
                .map(BlockHierarchyModel::fromDTO)
                .collect(Collectors.toList());
    }

}
