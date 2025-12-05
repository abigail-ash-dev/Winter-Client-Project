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

    /**==================== SECONDARY STREET BLOCKS======*/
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
    public void moveSecondaryBlock(int fromAddress, int toAddress, Long navigationId, String blockName) {
        if (fromAddress == toAddress)
            throw new IllegalArgumentException("Source and target addresses are the same");

        BlockDTO source = blockRepository.getBlockBySecondaryAddress(fromAddress, navigationId);
        if (source == null)
            throw new IllegalStateException("No block found at address: " + fromAddress);

        if ("Label".equals(source.getBlockType()))
            throw new IllegalStateException("Cannot move label blocks");

        if (blockRepository.isSecondaryAddressOccupied(toAddress, navigationId))
            throw new IllegalStateException("Target address is occupied: " + toAddress);

        int maxAddress = blockRepository.getMaxSecondaryAddress(navigationId);
        int allowedAfter = maxAddress + 1;

        if (!(toAddress <= maxAddress || toAddress == allowedAfter))
            throw new IllegalStateException("Invalid move: cannot move to address " + toAddress);

        int rows = blockRepository.updateSecondaryAddress(source.getBlockId(), toAddress);
        if (rows != 1)
            throw new IllegalStateException("Failed to update block address");
        System.out.println("DEBUG: " + blockName + " moved from " + fromAddress + " to " + toAddress);
    }



    /**====================== TERTIARY STREET BLOCKS ============*/
    public List<MainStreetSlot> generateTertiaryStreetMap(Long navigationId) {
        // Fetch all tertiary blocks for the given navigation
        List<BlockDTO> tertiaryBlocks = blockRepository.findTertiaryLaneBlocksByNavigationId(navigationId);

        // Determine the maximum tertiary address (NL)
        int maxAddress = tertiaryBlocks.stream()
                .map(b -> {
                    try { return Integer.parseInt(b.getNl()); }
                    catch (Exception e) { return 0; }
                })
                .max(Integer::compare)
                .orElse(0);

        List<MainStreetSlot> map = new ArrayList<>();

        // Generate map slots for addresses 1 to 99
        for (int i = 1; i <= 99; i++) {
            final int address = i;
            MainStreetSlot slot = new MainStreetSlot();
            slot.setAddress(address);

            // Find block occupying this tertiary address
            BlockDTO occupant = tertiaryBlocks.stream()
                    .filter(b -> {
                        try { return Integer.parseInt(b.getNl()) == address; }
                        catch (Exception e) { return false; }
                    })
                    .findFirst()
                    .orElse(null);

            slot.setBlock(occupant);

            // Determine if this address can be a valid move
            boolean isEmpty = (occupant == null);
            slot.setValidMove(isEmpty && (address <= maxAddress + 1));

            map.add(slot);
        }

        return map;
    }

    @Transactional
    public void moveTertiaryBlock(int fromAddress, int toAddress, Long navigationId, String blockName) {

        if (fromAddress == toAddress)
            throw new IllegalArgumentException("Source and target addresses are the same");

        // Get the source block by NL and navigationId
        BlockDTO source = blockRepository.getBlockByTertiaryAddress(fromAddress, navigationId);
        if (source == null)
            throw new IllegalStateException("No block found at tertiary address: " + fromAddress);

        // Prevent moving label blocks
        if ("Label".equals(source.getBlockType()))
            throw new IllegalStateException("Cannot move label blocks");

        // Check if destination is occupied
        if (blockRepository.isTertiaryAddressOccupied(toAddress, navigationId))
            throw new IllegalStateException("Target tertiary address is occupied: " + toAddress);

        // Determine maximum current tertiary address
        int maxAddress = blockRepository.getMaxTertiaryAddress(navigationId);
        int allowedAfter = maxAddress + 1;

        // Validate move
        if (!(toAddress <= maxAddress || toAddress == allowedAfter))
            throw new IllegalStateException("Invalid move: cannot move to address " + toAddress);

        // Update the block address
        int rows = blockRepository.updateTertiaryAddress(source.getBlockId(), toAddress);
        if (rows != 1)
            throw new IllegalStateException("Failed to update tertiary block address");

        System.out.println("DEBUG: " + blockName + " moved from " + fromAddress + " to " + toAddress);
    }

    /**===========MOVE BLOCKS ACROSS STREET =======*/
    @Transactional
    public void moveBlockToStreet(Long blockId, String fromStreet, int fromAddress,
                                  String toStreet, int toAddress, Long navigationId, String blockName) {

        switch (toStreet.toUpperCase()) {
            case "MAIN":
                // For Main Street, no navigationId is needed
                moveBlock(fromAddress, toAddress);
                break;

            case "SECONDARY":
                if (navigationId == null)
                    throw new IllegalArgumentException("navigationId is required for Secondary Street");
                moveSecondaryBlock(fromAddress, toAddress, navigationId, blockName);
                break;

            case "TERTIARY":
                if (navigationId == null)
                    throw new IllegalArgumentException("navigationId is required for Tertiary Street");
                moveTertiaryBlock(fromAddress, toAddress, navigationId, blockName);
                break;

            default:
                throw new IllegalArgumentException("Unknown target street: " + toStreet);
        }
    }



}
