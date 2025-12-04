package com.cardiff.comm.service;

import com.cardiff.comm.dto.BlockDTO;
import com.cardiff.comm.model.BlockModel;
import com.cardiff.comm.model.NavigationBlockModel;
import com.cardiff.comm.model.OrganisationBlockModel;
import com.cardiff.comm.repository.BlockRepository;
import com.cardiff.comm.model.MainStreetSlot;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BlockService {

    private final BlockRepository blockRepository;

    public List<BlockModel> getMainBlocks() {
        List<BlockDTO> mainDTOs = blockRepository.findMainStreetBlocks();
        return mainDTOs.stream()
                .map(dto -> "Organisation".equals(dto.getBlockType()) ?
                        OrganisationBlockModel.fromDTO(dto) :
                        NavigationBlockModel.fromDTO(dto))
                .collect(Collectors.toList());
    }

    public List<BlockModel> getSecondaryBlocksByNavigationId(Long navigationId) {
        List<BlockDTO> dtos = blockRepository.findSecondaryStreetBlocksByNavigationId(navigationId);
        List<BlockModel> blocks = new ArrayList<>();

        for (BlockDTO dto : dtos) {
            if ("00".equals(dto.getNr())) {
                NavigationBlockModel backBlock = new NavigationBlockModel();
                backBlock.setBlockId(dto.getBlockId());
                backBlock.setBlockType("Label");
                backBlock.setLevel("SECONDARY");
                String name = dto.getMainCategory() != null ? dto.getMainCategory() : dto.getSubCategory();
                backBlock.setName(name != null ? name : "Back to Main Street");
                backBlock.setDescription(dto.getDescription());
                backBlock.setTargetNavigationId(null);
                backBlock.setLinks(dto.getLinks() != null ? dto.getLinks() : List.of());
                backBlock.setPromos(dto.getPromos() != null ? dto.getPromos() : List.of());
                blocks.add(backBlock);
            } else if ("Navigation".equals(dto.getBlockType())) {
                blocks.add(NavigationBlockModel.fromDTO(dto));
            } else if ("Organisation".equals(dto.getBlockType())) {
                blocks.add(OrganisationBlockModel.fromDTO(dto));
            }
        }
        return blocks;
    }

    public OrganisationBlockModel getOrganisationByBlockId(Long blockId) {
        BlockDTO dto = blockRepository.findOrganisationByBlockId(blockId);
        return dto != null ? OrganisationBlockModel.fromDTO(dto) : null;
    }

    public List<BlockModel> getNavigationTertiaryBlocks(Long navigationId) {
        List<BlockDTO> tertiaryDTOs = blockRepository.findTertiaryLaneBlocksByNavigationId(navigationId);
        List<BlockModel> blocks = new ArrayList<>();

        for (BlockDTO dto : tertiaryDTOs) {
            if ("00".equals(dto.getNl())) {
                NavigationBlockModel backBlock = new NavigationBlockModel();
                backBlock.setBlockId(dto.getBlockId());
                backBlock.setBlockType("Navigation");
                backBlock.setLevel("TERTIARY");
                String name = dto.getMainCategory() != null ? dto.getMainCategory() : dto.getSubCategory();
                backBlock.setMainCategory(name != null ? name : "N/A");
                backBlock.setName(name != null ? name : "Back to Secondary Street");
                backBlock.setTargetNavigationId(null);
                backBlock.setLinks(dto.getLinks() != null ? dto.getLinks() : List.of());
                backBlock.setPromos(dto.getPromos() != null ? dto.getPromos() : List.of());
                blocks.add(backBlock);
            } else if ("Navigation".equals(dto.getBlockType())) {
                blocks.add(NavigationBlockModel.fromDTO(dto));
            } else if ("Organisation".equals(dto.getBlockType())) {
                blocks.add(OrganisationBlockModel.fromDTO(dto));
            }
        }
        return blocks;
    }

    public List<MainStreetSlot> generateMainStreetMap() {
        List<BlockDTO> mainBlocks = blockRepository.findMainStreetBlocks();
        int maxAddress = blockRepository.getMaxMainAddress();

        // Ensure Organisation and Navigation blocks have displayName set
        for (BlockDTO b : mainBlocks) {
            if ("Organisation".equals(b.getBlockType())) {
                // Use title or fallback to "Organisation"
                String name = b.getTitle();
                b.setDisplayName(name != null && !name.isBlank() ? name : "Organisation");
            } else if ("Navigation".equals(b.getBlockType())) {
                // Use mainCategory or fallback to "Navigation"
                String name = b.getMainCategory();
                b.setDisplayName(name != null && !name.isBlank() ? name : "Navigation");
            } else if ("Label".equals(b.getBlockType())) {
                // For labels, use NS or fallback
                b.setDisplayName(b.getNs() != null ? b.getNs() : "Street");
            }
        }

        List<MainStreetSlot> map = new ArrayList<>();

        for (int i = 1; i <= 99; i++) {
            final int address = i;
            MainStreetSlot slot = new MainStreetSlot();
            slot.setAddress(address);

            BlockDTO occupant = null;
            for (BlockDTO b : mainBlocks) {
                try {
                    if (b.getNs() != null && Integer.parseInt(b.getNs()) == address) {
                        occupant = b;
                        break;
                    }
                } catch (NumberFormatException ignored) {}
            }

            slot.setBlock(occupant);

            boolean isEmpty = (occupant == null);
            boolean validMove = isEmpty && (address <= maxAddress || address == maxAddress + 1);

            slot.setValidMove(validMove);
            map.add(slot);
        }

        return map;
    }

    @Transactional
    public void moveBlock(int fromAddress, int toAddress) {
        if (fromAddress == toAddress)
            throw new IllegalArgumentException("Source and target addresses are the same");

        BlockDTO source = blockRepository.getBlockByMainAddress(fromAddress);
        if (source == null)
            throw new IllegalStateException("No block found at address: " + fromAddress);

        BlockDTO targetOccupant = blockRepository.getBlockByMainAddress(toAddress);
        if (targetOccupant != null)
            throw new IllegalStateException("Target address is occupied: " + toAddress);

        int maxAddress = blockRepository.getMaxMainAddress();
        int allowedAfter = maxAddress + 1;

        if (!(toAddress <= maxAddress || toAddress == allowedAfter))
            throw new IllegalStateException("Invalid move: cannot move to address " + toAddress);

        int rows = blockRepository.updateMainAddress(source.getBlockId(), toAddress);
        if (rows != 1)
            throw new IllegalStateException("Failed to update block address");
    }

    /**====================MOVE SECONDARY STREET BLOCKS======*/
    public List<MainStreetSlot> generateSecondaryStreetMap(Long navigationId) {
        List<BlockDTO> secondaryBlocks = blockRepository.findSecondaryStreetBlocksByNavigationId(navigationId);

        int maxAddress = secondaryBlocks.stream()
                .map(b -> {
                    try { return Integer.parseInt(b.getNr()); }
                    catch (Exception e) { return 0; }
                })
                .max(Integer::compare)
                .orElse(0);

        List<MainStreetSlot> map = new ArrayList<>();

        for (int i = 1; i <= 99; i++) {
            final int address = i;
            MainStreetSlot slot = new MainStreetSlot();
            slot.setAddress(address);

            BlockDTO occupant = secondaryBlocks.stream()
                    .filter(b -> {
                        try { return Integer.parseInt(b.getNr()) == address; }
                        catch (Exception e) { return false; }
                    })
                    .findFirst()
                    .orElse(null);

            slot.setBlock(occupant);
            boolean isEmpty = (occupant == null);
            slot.setValidMove(isEmpty && (address <= maxAddress + 1));
            map.add(slot);
        }

        return map;
    }

    //deal with secondary street
    @Transactional
    public void moveSecondaryBlock(int from, int to, Long navigationId, String blockName) {
        try {
            System.out.println("DEBUG: moveSecondaryBlock called with from=" + from + ", to=" + to + ", navigationId=" + navigationId + ", blockName=" + blockName);

            int maxAddress = blockRepository.getMaxSecondaryAddress(navigationId);
            System.out.println("DEBUG: Max secondary address for navigationId " + navigationId + " = " + maxAddress);

            if (to > maxAddress + 1) {
                System.out.println("DEBUG: Target address " + to + " exceeds max allowed " + (maxAddress + 1));
                throw new IllegalStateException("Cannot move to address beyond allowed range");
            }

            BlockDTO fromBlock = blockRepository.getBlockBySecondaryAddress(from, navigationId);
            if (fromBlock == null) {
                System.out.println("DEBUG: From block not found at address " + from + " for navigationId " + navigationId);
                throw new IllegalArgumentException("From block not found");
            }

            if ("Label".equals(fromBlock.getBlockType())) {
                System.out.println("DEBUG: Cannot move Label block");
                throw new IllegalStateException("Cannot move label blocks");
            }

            BlockDTO toBlock = blockRepository.getBlockBySecondaryAddress(to, navigationId);
            if (toBlock != null && !"Label".equals(toBlock.getBlockType())) {
                System.out.println("DEBUG: Destination block is not empty");
                throw new IllegalStateException("Destination block is not empty");
            }

            int updated = blockRepository.updateSecondaryAddress(fromBlock.getBlockId(), to);
            System.out.println("DEBUG: Rows updated: " + updated);

            // Confirm DB
            BlockDTO updatedBlock = blockRepository.getBlockBySecondaryAddress(to, navigationId);
            System.out.println("DEBUG: Updated block at address " + to + ": " + (updatedBlock != null ? updatedBlock.getNr() : "null"));

        } catch (Exception e) {
            System.out.println("DEBUG: Exception caught: " + e.getMessage());
            e.printStackTrace();
        }
    }





}
