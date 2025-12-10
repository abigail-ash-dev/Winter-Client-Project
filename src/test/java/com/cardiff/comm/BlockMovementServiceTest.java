package com.cardiff.comm;

import com.cardiff.comm.dto.BlockDTO;
import com.cardiff.comm.repository.BlockMovementRepository;
import com.cardiff.comm.repository.BlockRepository;
import com.cardiff.comm.service.BlockMovementService;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class BlockMovementServiceTest {

    @Mock
    private BlockMovementRepository blockMovementRepository;

    @Mock
    private BlockRepository blockRepository;

    @InjectMocks
    private BlockMovementService service;

    // ==============================================================
    // MAIN STREET BLOCK TESTS
    // ==============================================================
    /**
     * Test: Moving a Main Street block to an empty, valid target slot.
     * Expected: No errors, update succeeds.
     */
    @Test
    @DisplayName("moveBlock: Should move block successfully to empty valid slot")
    void moveBlock_Success() {
        BlockDTO mockSource = new BlockDTO();
        mockSource.setBlockId(10L);
        mockSource.setNs("01");

        when(blockMovementRepository.getBlockByMainAddress(5))
                .thenReturn(mockSource);

        when(blockMovementRepository.getBlockByMainAddress(7))
                .thenReturn(null);  // target empty

        when(blockMovementRepository.getMaxMainAddress())
                .thenReturn(10);

        when(blockMovementRepository.updateFullNavigation(
                eq(10L), anyString(), isNull(), isNull(), anyString()))
                .thenReturn(1);

        assertDoesNotThrow(() ->
                service.moveBlock(5, 7, "TestBlock")
        );
    }

    /**
     * Test: Moving from a source address where no block exists.
     * Expected: Should throw exception "No block found".
     */
    @Test
    @DisplayName("moveBlock: Should fail when source block is missing")
    void moveBlock_SourceNotFound() {
        when(blockMovementRepository.getBlockByMainAddress(5))
                .thenReturn(null);

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> service.moveBlock(5, 7, "BlockX")
        );

        assertEquals("No block found at address: 5", ex.getMessage());
    }

    /**
     * Test: Attempting to move a block into an occupied Main Street slot.
     * Expected: Should throw target occupied exception.
     */
    @Test
    @DisplayName("moveBlock: Should fail when target slot is occupied")
    void moveBlock_TargetOccupied() {
        BlockDTO source = new BlockDTO();
        BlockDTO target = new BlockDTO();

        when(blockMovementRepository.getBlockByMainAddress(5))
                .thenReturn(source);
        when(blockMovementRepository.getBlockByMainAddress(7))
                .thenReturn(target);  // occupied

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> service.moveBlock(5, 7, "BlockX")
        );

        assertEquals("Target address is occupied: 7", ex.getMessage());
    }

    /**
     * Test: Moving to an address outside the allowed Main Street range.
     * Expected: Should fail with "Invalid move".
     */
    @Test
    @DisplayName("moveBlock: Should fail when move is outside allowed range")
    void moveBlock_InvalidAddress() {
        BlockDTO source = new BlockDTO();
        when(blockMovementRepository.getBlockByMainAddress(5))
                .thenReturn(source);

        when(blockMovementRepository.getBlockByMainAddress(20))
                .thenReturn(null);

        when(blockMovementRepository.getMaxMainAddress())
                .thenReturn(10);

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> service.moveBlock(5, 20, "BlockX")
        );

        assertTrue(ex.getMessage().contains("Invalid move"));
    }




    // ==============================================================
    // SECONDARY STREET TESTS
    // ==============================================================
    /**
     * Test: Successful movement of a Secondary Street block.
     * Expected: Should execute without throwing exceptions.
     */
    @Test
    @DisplayName("moveSecondaryBlock: Should move secondary block successfully")
    void moveSecondaryBlock_Success() {
        BlockDTO source = new BlockDTO();
        source.setBlockId(3L);
        source.setNs("02");
        source.setNr("05");

        when(blockMovementRepository.getBlockBySecondaryAddress(5, 100L))
                .thenReturn(source);

        when(blockMovementRepository.isSecondaryAddressOccupied(7, 100L))
                .thenReturn(false);

        when(blockMovementRepository.getMaxSecondaryAddress(100L))
                .thenReturn(10);

        when(blockMovementRepository.updateFullNavigation(anyLong(), any(), any(), any(), any()))
                .thenReturn(1);

        assertDoesNotThrow(() ->
                service.moveSecondaryBlock(5, 7, 100L, "SecBlock")
        );
    }

    /**
     * Test: Attempting to move a label block on Secondary Street.
     * Expected: Should fail with "Cannot move label blocks".
     */
    @Test
    @DisplayName("moveSecondaryBlock: Should fail when moving a label block")
    void moveSecondaryBlock_LabelNotAllowed() {
        BlockDTO label = new BlockDTO();
        label.setBlockType("Label");

        when(blockMovementRepository.getBlockBySecondaryAddress(5, 100L))
                .thenReturn(label);

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> service.moveSecondaryBlock(5, 7, 100L, "Test")
        );

        assertEquals("Cannot move label blocks", ex.getMessage());
    }

    /**
     * Test: Target slot on Secondary Street is already occupied.
     * Expected: Should throw an 'occupied' error.
     */
    @Test
    @DisplayName("moveSecondaryBlock: Should fail when target occupied")
    void moveSecondaryBlock_TargetOccupied() {
        BlockDTO source = new BlockDTO();
        source.setBlockId(5L);

        when(blockMovementRepository.getBlockBySecondaryAddress(5, 100L))
                .thenReturn(source);

        when(blockMovementRepository.isSecondaryAddressOccupied(7, 100L))
                .thenReturn(true);

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> service.moveSecondaryBlock(5, 7, 100L, "BlockX")
        );

        assertTrue(ex.getMessage().contains("occupied"));
    }



    // ==============================================================
    // TERTIARY STREET TESTS
    // ==============================================================
    /**
     * Test: Successful movement of a Tertiary Street block.
     * Expected: Should not throw errors.
     */
    @Test
    @DisplayName("moveTertiaryBlock: Should move tertiary block successfully")
    void moveTertiaryBlock_Success() {
        BlockDTO source = new BlockDTO();
        source.setBlockId(20L);
        source.setNs("01");
        source.setNr("03");
        source.setNl("05");

        when(blockMovementRepository.getBlockByTertiaryAddress(5, 100L))
                .thenReturn(source);

        when(blockMovementRepository.isTertiaryAddressOccupied(7, 100L))
                .thenReturn(false);

        when(blockMovementRepository.getMaxTertiaryAddress(100L))
                .thenReturn(10);

        when(blockMovementRepository.updateFullNavigation(anyLong(), any(), any(), any(), any()))
                .thenReturn(1);

        assertDoesNotThrow(() ->
                service.moveTertiaryBlock(105, 107, 100L, "TestBlock")
        );
    }

    /**
     * Test: Failing a tertiary move because target slot is occupied.
     * Expected: Should throw an exception containing "occupied".
     */
    @Test
    @DisplayName("moveTertiaryBlock: Should fail when target is occupied")
    void moveTertiaryBlock_TargetOccupied() {
        BlockDTO source = new BlockDTO();
        source.setNl("05");

        when(blockMovementRepository.getBlockByTertiaryAddress(5, 100L))
                .thenReturn(source);

        when(blockMovementRepository.isTertiaryAddressOccupied(7, 100L))
                .thenReturn(true);

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> service.moveTertiaryBlock(105, 107, 100L, "TestBlock")
        );

        assertTrue(ex.getMessage().contains("occupied"));
    }
}
