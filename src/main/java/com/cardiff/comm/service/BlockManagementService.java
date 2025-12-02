package com.cardiff.comm.service;

import com.cardiff.comm.dto.BlockHierarchyDTO;
import com.cardiff.comm.dto.BlockPositionDTO;
import com.cardiff.comm.exception.BlockCreationException;
import com.cardiff.comm.model.BlockHierarchyModel;
import com.cardiff.comm.repository.BlockManagementRepository;
import com.cardiff.comm.repository.BlockRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

import static com.cardiff.comm.utils.OperationUtils.executeIfPresent;
import static com.cardiff.comm.utils.OperationUtils.executeOrThrow;

/**
 * Service for managing block lifecycle
 * Handles creation, updates, and deletion of blocks and associated panel data
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BlockManagementService {
    private final BlockManagementRepository blockRepository;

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
