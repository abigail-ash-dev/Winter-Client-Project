package com.cardiff.comm.service;

import com.cardiff.comm.dto.BlockDTO;
import com.cardiff.comm.dto.BlockHierarchyDTO;
import com.cardiff.comm.dto.BlockPositionDTO;
import com.cardiff.comm.exception.BlockCreationException;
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

import static com.cardiff.comm.utils.OperationUtils.*;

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

    /**
     * Creates a new organisation block with associated panel data
     * All inserts are wrapped in a transaction - if any fails, all changes are rolled back
     * @param title       organisation name displayed on the block
     * @param description brief description of the organisation
     * @param navId       navigation ID determining street placement
     * @param svgData     SVG markup for the block's visual icon
     * @param instagram   Instagram handle (optional)
     * @param facebook    Facebook page name (optional)
     * @param address     physical address shown in info panel
     * @param weeklyPromo weekly promotion text (optional)
     * @param dailyPromo  daily promotion text (optional)
     * @throws BlockCreationException if any database insert fails
     */
    @Transactional
    public void createOrganisationBlock(String title, String description, String navId, String svgData, String instagram, String facebook, String address, String weeklyPromo, String dailyPromo) {
        BlockPositionDTO pos = updateLastPosition(navId);
        String position = pos.getPosition();
        String businessId = position + "-" + title.toLowerCase().replace(" ", "_");

        // core data INSERT
        executeOrThrow(() -> blockRepository.insertOrganisationBlock(businessId, title, description), "insert organisation");
        String orgId = blockRepository.retrieveLastInsertId().orElseThrow(() -> new BlockCreationException("Failed to retrieve organisation ID"));

        executeOrThrow(() -> blockRepository.insertMapBlock(navId, pos.getNs(), pos.getNr(), pos.getNl(), position, orgId), "insert map block");
        executeOrThrow(() -> blockRepository.insertPanelContent(svgData, title, description, orgId), "insert panel content");
        executeOrThrow(() -> blockRepository.insertPanelInfo(address, orgId), "insert panel info");

        // selected data INSERT
        executeIfPresent(instagram, () -> blockRepository.insertPanelLink("Instagram", instagram, orgId), "insert Instagram link");
        executeIfPresent(facebook, () -> blockRepository.insertPanelLink("Facebook", facebook, orgId), "insert Facebook link");
        executeIfPresent(weeklyPromo, () -> blockRepository.insertPanelPromo("weekly", weeklyPromo, orgId), "insert weekly promo");
        executeIfPresent(dailyPromo, () -> blockRepository.insertPanelPromo("daily", dailyPromo, orgId), "insert daily promo");
    }

    /**
     * Updated unique data(ns, nr, nl, position) on the newly created organization block
     * @param navId located info
     * @return created unique data
     */
    private BlockPositionDTO updateLastPosition(String navId) {
        BlockPositionDTO last = blockRepository.retrieveLastPosition(navId);

        if (last == null) {
            return createPosition("01", null, null);
        }

        String ns = last.getNs();
        String nr = last.getNr();
        String nl = last.getNl();

        if (nl != null) {
            return createPosition(ns, nr, increment(nl));
        } else if (nr != null) {
            return createPosition(ns, increment(nr), null);
        } else {
            return createPosition(increment(ns), null, null);
        }
    }

    private BlockPositionDTO createPosition(String ns, String nr, String nl) {
        BlockPositionDTO dto = new BlockPositionDTO();
        dto.setNs(ns);
        dto.setNr(nr);
        dto.setNl(nl);
        dto.setPosition(ns + (nr != null ? nr : "") + (nl != null ? nl : ""));
        return dto;
    }

    private String increment(String value) {
        return String.format("%02d", Integer.parseInt(value) + 1);
    }

}
