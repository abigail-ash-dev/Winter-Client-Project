package com.cardiff.comm.service;

import com.cardiff.comm.dto.BlockHierarchyDTO;
import com.cardiff.comm.dto.BlockPositionDTO;
import com.cardiff.comm.dto.NavigationBlockDTO;
import com.cardiff.comm.dto.OrganisationBlockDTO;
import com.cardiff.comm.exception.BlockCreationException;
import com.cardiff.comm.model.BlockHierarchyModel;
import com.cardiff.comm.repository.BlockManagementRepository;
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
     * Creates a new Navigation block with its Label block
     *
     * @param dto   navigation block data (title, description, svgData)
     * @param navId parent street's navigation ID where this block will be placed
     * @return created navigation's ID (used as street ID for child blocks)
     */
    public String createNavigationBlock(NavigationBlockDTO dto, String navId) {
        String title = dto.getTitle();
        String description = dto.getDescription();
        String svgData = dto.getSvgData();

        // insert into nav table
        executeOrThrow(() -> blockRepository.insertNavigationBlock(title, description, svgData), "insert navigation");
        String targetId = blockRepository.retrieveLastInsertId().orElseThrow(() -> new BlockCreationException("Failed to retrieve navigation ID"));

        // create navigation block in parent street
        BlockPositionDTO navigationPos = calculateNextBlockPosition(navId);
        executeOrThrow(() -> blockRepository.insertMapBlock("Navigation", navId, targetId, navigationPos.getNs(), navigationPos.getNr(), navigationPos.getNl(), navigationPos.getPosition(), null), "insert map block");

        // create label block in the new street
        BlockPositionDTO labelPos = calculateLabelPosition(targetId);
        executeOrThrow(() -> blockRepository.insertMapBlock("Label", targetId, null, labelPos.getNs(), labelPos.getNr(), labelPos.getNl(), labelPos.getPosition(), null), "insert map block");
        return targetId;
    }

    /**
     * Creates a new organisation block with associated panel data
     * All inserts are wrapped in a transaction - if any fails, all changes are rolled back
     * @param dto       organisation block's data
     * @param navId     navigation ID determining street placement
     * @throws BlockCreationException if any database insert fails
     */
    @Transactional
    public void createOrganisationBlock(OrganisationBlockDTO dto, String navId, Long userId) {
        String title = dto.getTitle();
        String description = dto.getDescription();
        String svgData = dto.getSvgData();
        String instagram = dto.getInstagram();
        String facebook = dto.getFacebook();
        String address = dto.getAddress();
        String weeklyPromo = dto.getWeeklyPromo();
        String dailyPromo = dto.getDailyPromo();

        BlockPositionDTO pos = calculateNextBlockPosition(navId);
        String position = pos.getPosition();
        String businessId = position + "-" + title.toLowerCase().replace(" ", "_");

        // core data INSERT
        executeOrThrow(() -> blockRepository.insertOrganisationBlock(businessId, title, description, userId), "insert organisation");
        String orgId = blockRepository.retrieveLastInsertId().orElseThrow(() -> new BlockCreationException("Failed to retrieve organisation ID"));

        executeOrThrow(() -> blockRepository.insertMapBlock("Organisation", navId, null, pos.getNs(), pos.getNr(), pos.getNl(), position, orgId), "insert map block");
        executeOrThrow(() -> blockRepository.insertPanelContent(svgData, title, description, orgId), "insert panel content");
        executeOrThrow(() -> blockRepository.insertPanelInfo(address, orgId), "insert panel info");

        // selected data INSERT
        executeIfPresent(instagram, () -> blockRepository.insertPanelLink("Instagram", instagram, orgId), "insert Instagram link");
        executeIfPresent(facebook, () -> blockRepository.insertPanelLink("Facebook", facebook, orgId), "insert Facebook link");
        executeIfPresent(weeklyPromo, () -> blockRepository.insertPanelPromo("weekly", weeklyPromo, orgId), "insert weekly promo");
        executeIfPresent(dailyPromo, () -> blockRepository.insertPanelPromo("daily", dailyPromo, orgId), "insert daily promo");
    }

    /**
     * Calculates the next available position for a new block in a street
     * Position starts from 01 (00 is reserved for Label blocks)
     * @param navId street's navigation ID
     * @return next available position (NS/NR/NL)
     */
    private BlockPositionDTO calculateNextBlockPosition(String navId) {
        BlockPositionDTO last = blockRepository.findLastBlockPosition(navId);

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

    /**
     * Calculates the Label block position for a new street
     * Label position is based on parent Navigation block's position with 00 suffix
     *
     * @param targetNavId the new street's navigation ID
     * @return Label block position (ends with 00)
     */
    private BlockPositionDTO calculateLabelPosition(String targetNavId) {
        BlockPositionDTO last = blockRepository.findNavigationBlockPosition(targetNavId);

        String ns = last.getNs();
        String nr = last.getNr();

        if (nr != null) {
            return createPosition(ns, nr, "00");
        } else {
            return createPosition(ns, "00", null);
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

    /**
     * Update Organisation's Details
     *
     * Updates the Organisation's Details based on the new information inputted by the user at the edit page.
     *
     * @param orgId Organisation ID
     * @param title Organisation Name
     * @param description Organisation Description
     * @param address Organisation Address
     * @param instagram Organisation Instagram
     * @param facebook Organisation Facebook
     * @param weeklyPromo Organisation Weekly Promo
     * @param dailyPromo Organisation Daily Promo
     */
    @Transactional
    public void updateOrganisationBlock(Long orgId, String title, String description, String address,
                                         String instagram, String facebook,
                                        String weeklyPromo, String dailyPromo) {

        blockRepository.updateOrganisation(orgId, title, description);
        blockRepository.updatePanelContent(orgId, title, description);
        blockRepository.updatePanelInfo(orgId, address);

        blockRepository.deletePanelLinks(orgId);
        executeIfPresent(instagram, () -> blockRepository.insertPanelLink("Instagram", instagram, String.valueOf(orgId)), "update Instagram");
        executeIfPresent(facebook, () -> blockRepository.insertPanelLink("Facebook", facebook, String.valueOf(orgId)), "update Facebook");

        blockRepository.deletePanelPromos(orgId);
        executeIfPresent(weeklyPromo, () -> blockRepository.insertPanelPromo("weekly", weeklyPromo, String.valueOf(orgId)), "update Weekly");
        executeIfPresent(dailyPromo, () -> blockRepository.insertPanelPromo("daily", dailyPromo, String.valueOf(orgId)), "update Daily");
    }
}
