package com.cardiff.comm.service;

import com.cardiff.comm.dto.BlockDTO;
import com.cardiff.comm.model.BlockModel;
import com.cardiff.comm.model.NavigationBlockModel;
import com.cardiff.comm.model.OrganisationBlockModel;
import com.cardiff.comm.repository.BlockMovementRepository;
import com.cardiff.comm.repository.BlockRepository;
import com.cardiff.comm.model.MainStreetSlot;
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
    private final BlockMovementRepository blockMovementRepository;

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
                backBlock.setBlockType("Label"); //Changed to "Label" because it's the first block of the street
                backBlock.setLevel("TERTIARY");

                // Set name explicitly: show subCategory
                String name = dto.getSubCategory() != null ? dto.getSubCategory() : dto.getMainCategory();
                backBlock.setName(name != null ? name : "Back to Secondary Street");

                // targetNavigationId null → getNavigationUrl() returns "/"
                backBlock.setTargetNavigationId(null);
                backBlock.setDescription(dto.getDescription());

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
        int maxAddress = blockMovementRepository.getMaxMainAddress();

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
    public void moveBlock(int fromAddress, int toAddress, String blockName) {
        if (fromAddress == toAddress)
            throw new IllegalArgumentException("Source and target addresses are the same");

        // --- FIND SOURCE BLOCK ---
        BlockDTO source = blockMovementRepository.getBlockByMainAddress(fromAddress);
        if (source == null)
            throw new IllegalStateException("No block found at address: " + fromAddress);

        // Check if target address is occupied
        BlockDTO targetOccupant = blockMovementRepository.getBlockByMainAddress(toAddress);
        if (targetOccupant != null)
            throw new IllegalStateException("Target address is occupied: " + toAddress);

        // Validate allowed range
        int maxAddress = blockMovementRepository.getMaxMainAddress();
        int allowedAfter = maxAddress + 1;
        if (!(toAddress <= maxAddress || toAddress == allowedAfter))
            throw new IllegalStateException("Invalid move: cannot move to address " + toAddress);

        // --- PREPARE VALUES FOR UPDATE ---
        String ns = String.format("%02d", toAddress); // NS = main address formatted
        String nr = null;                              // NR not used for Main
        String nl = null;                              // NL not used for Main
        String position = ns;                          // Position = NS (as string)

        // --- DEBUG BEFORE UPDATE ---
        System.out.println("=== MOVE DEBUG BEFORE UPDATE ===");
        System.out.println("Block ID: " + source.getBlockId());
        System.out.println("Block Name: " + blockName);
        System.out.println("Previous NS: " + source.getNs());
        System.out.println("Previous NR: " + source.getNr());
        System.out.println("Previous NL: " + source.getNl());
        System.out.println("Previous Position: " + source.getAddress());
        System.out.println("===============================");

        // Perform update
        int rows = blockMovementRepository.updateFullNavigation(
                source.getBlockId(),
                ns,
                nr,
                nl,
                position
        );

        if (rows != 1)
            throw new IllegalStateException("Failed to update main block address");

        // --- DEBUG AFTER UPDATE ---
        System.out.println("=== MOVE DEBUG AFTER UPDATE ===");
        System.out.println("Block ID: " + source.getBlockId());
        System.out.println("Block Name: " + blockName);
        System.out.println("Updated NS: " + ns);
        System.out.println("Updated NR: " + nr);
        System.out.println("Updated NL: " + nl);
        System.out.println("Updated Position: " + position + " (NS = " + ns + ")");
        System.out.println("================================");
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

    @Transactional
    public void moveSecondaryBlock(int fromAddress, int toAddress, Long navigationId, String blockName) {
        if (fromAddress == toAddress)
            throw new IllegalArgumentException("Source and target addresses are the same");

        // Get the source block by secondary address and navigationId
        BlockDTO source = blockMovementRepository.getBlockBySecondaryAddress(fromAddress, navigationId);
        if (source == null)
            throw new IllegalStateException("No block found at address: " + fromAddress);

        // Prevent moving label blocks
        if ("Label".equals(source.getBlockType()))
            throw new IllegalStateException("Cannot move label blocks");

        // Check if destination is occupied
        if (blockMovementRepository.isSecondaryAddressOccupied(toAddress, navigationId))
            throw new IllegalStateException("Target address is occupied: " + toAddress);

        // Validate address within allowed range
        int maxAddress = blockMovementRepository.getMaxSecondaryAddress(navigationId);
        int allowedAfter = maxAddress + 1;
        if (!(toAddress <= maxAddress || toAddress == allowedAfter))
            throw new IllegalStateException("Invalid move: cannot move to address " + toAddress);

        // Prepare values for updateFullNavigation
        String ns = source.getNs();  // Secondary street id
        String nr = String.format("%02d", toAddress);    // New secondary number
        String nl = null;                                // Reset tertiary (NL) to null
        String position = ns + nr;                       // Position = new address

        // --- DEBUG BEFORE UPDATE ---
        System.out.println("=== MOVE DEBUG BEFORE UPDATE ===");
        System.out.println("Block ID: " + source.getBlockId());
        System.out.println("Block Name: " + blockName);
        System.out.println("Previous NS: " + source.getNs());
        System.out.println("Previous NR: " + source.getNr());
        System.out.println("Previous NL: " + source.getNl());
        System.out.println("Previous Position: " + source.getAddress());
        System.out.println("===============================");

        // Perform update
        int rows = blockMovementRepository.updateFullNavigation(
                source.getBlockId(),
                ns,
                nr,
                nl,
                position
        );

        if (rows != 1)
            throw new IllegalStateException("Failed to update block address");

        // --- DEBUG AFTER UPDATE ---
        System.out.println("=== MOVE DEBUG AFTER UPDATE ===");
        System.out.println("Block ID: " + source.getBlockId());
        System.out.println("Block Name: " + blockName);
        System.out.println("Updated NS: " + ns);
        System.out.println("Updated NR: " + nr);
        System.out.println("Updated NL: " + nl);
        System.out.println("Updated Position: " + position + " (NS+NR = " + ns + nr + ")");


        System.out.println("================================");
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

        for (int i = 1; i <= 99; i++) {
            final int address = i;
            MainStreetSlot slot = new MainStreetSlot();
            slot.setAddress(address);

            // Find the block that belongs to this tertiary address
            BlockDTO occupant = tertiaryBlocks.stream()
                    .filter(b -> {
                        try { return Integer.parseInt(b.getNl()) == address; }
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


    @Transactional
    public void moveTertiaryBlock(int fromAddress, int toAddress, Long navigationId, String blockName) {
        if (fromAddress == toAddress)
            throw new IllegalArgumentException("Source and target addresses are the same");

        // Get the source block by NL (tertiary) and navigationId
        BlockDTO source = blockMovementRepository.getBlockByTertiaryAddress(fromAddress, navigationId);
        if (source == null)
            throw new IllegalStateException("No block found at tertiary address: " + fromAddress);

        // Prevent moving label blocks
        if ("Label".equals(source.getBlockType()))
            throw new IllegalStateException("Cannot move label blocks");

        // Check if target tertiary address is occupied
        if (blockMovementRepository.isTertiaryAddressOccupied(toAddress, navigationId))
            throw new IllegalStateException("Target tertiary address is occupied: " + toAddress);

        // Validate allowed ranges
        int maxAddress = blockMovementRepository.getMaxTertiaryAddress(navigationId);
        int allowedAfter = maxAddress + 1;
        if (!(toAddress <= maxAddress || toAddress == allowedAfter))
            throw new IllegalStateException("Invalid move: cannot move to address " + toAddress);

        // Prepare navigation values
        String ns = source.getNs();                               // Keep NS the same
        String nr = source.getNr();                               // Keep NR the same
        String nl = String.format("%02d", toAddress);            // Update NL only
        String position = ns + nr + nl;                          // Position = NS + NR + NL

        // --- DEBUG BEFORE UPDATE ---
        System.out.println("=== MOVE DEBUG BEFORE UPDATE ===");
        System.out.println("Block ID: " + source.getBlockId());
        System.out.println("Block Name: " + blockName);
        System.out.println("Previous NS: " + source.getNs());
        System.out.println("Previous NR: " + source.getNr());
        System.out.println("Previous NL: " + source.getNl());
        System.out.println("Previous Position: " + source.getAddress());
        System.out.println("===============================");

        // Perform update
        int rows = blockMovementRepository.updateFullNavigation(
                source.getBlockId(),
                ns,
                nr,
                nl,
                position
        );

        if (rows != 1)
            throw new IllegalStateException("Failed to update tertiary block address");

        // --- DEBUG AFTER UPDATE ---
        System.out.println("=== MOVE DEBUG AFTER UPDATE ===");
        System.out.println("Block ID: " + source.getBlockId());
        System.out.println("Block Name: " + blockName);
        System.out.println("Updated NS: " + ns);
        System.out.println("Updated NR: " + nr);
        System.out.println("Updated NL: " + nl);
        System.out.println("Updated Position: " + position + " (NS+NR+NL = " + ns + nr + nl + ")");
        System.out.println("================================");
    }



    /**===========MOVE BLOCKS ACROSS STREET =======*/
    @Transactional
    public void moveBlockToStreet(Long blockId, String fromStreet, int fromAddress,
                                  String toStreet, int toAddress, Long navigationId, String blockName) {

        System.out.println("======= SERVICE: MOVE BLOCK DEBUG =======");
        System.out.println("Block ID: " + blockId);
        System.out.println("From Street: " + fromStreet);
        System.out.println("From Address: " + fromAddress);
        System.out.println("To Street: " + toStreet);
        System.out.println("To Address: " + toAddress);
        System.out.println("Navigation ID (TARGET street): " + navigationId);
        System.out.println("Block Name: " + blockName);
        System.out.println("=========================================");

        switch (toStreet.toUpperCase()) {
            case "MAIN":
                // For Main Street, no navigationId is needed
                moveBlock(fromAddress, toAddress,blockName);
                break;

            case "SECONDARY":
                if (navigationId == null) {
                    System.out.println(" ERROR: navigationId missing for SECONDARY move");
                    throw new IllegalArgumentException("navigationId is required for Secondary Street");
                }
                System.out.println(" MOVING TO SECONDARY STREET, NavID = " + navigationId);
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
        System.out.println(" MOVE COMPLETE (SERVICE LAYER)");
    }

    public List<BlockDTO> getAllSecondaryStreets() {
        return blockMovementRepository.findAllSecondaryStreets();
    }

    public List<BlockDTO> getAllTertiaryStreets() {
        return blockMovementRepository.findAllTertiaryStreets();
    }

}
