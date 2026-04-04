package com.cardiff.comm.service;

import com.cardiff.comm.dto.BlockHierarchyDTO;
import com.cardiff.comm.dto.BlockPositionDTO;
import com.cardiff.comm.dto.NavigationBlockDTO;
import com.cardiff.comm.dto.OrganisationBlockDTO;
import com.cardiff.comm.exception.BlockCreationException;
import com.cardiff.comm.model.BlockHierarchyModel;
import com.cardiff.comm.repository.BlockManagementRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

/**
 * Unit tests for BlockManagementService
 * Tests block creation, hierarchy retrieval, and error handling scenarios
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("BlockManagementService Tests")
class BlockManagementServiceTest {

    @Mock
    private BlockManagementRepository blockRepository;

    @InjectMocks
    private BlockManagementService blockManagementService;

    @Nested
    @DisplayName("getBlockHierarchyList method")
    class GetBlockHierarchyListTest {

        @Test
        @DisplayName("Success: Returns block hierarchy list correctly")
        void getBlockHierarchyList_Success() {
            BlockHierarchyDTO dto1 = BlockHierarchyDTO.builder()
                    .position("01")
                    .navigationId("2")
                    .category("Food and Drink")
                    .description("Food and Drink Category")
                    .level("SECONDARY")
                    .parentCategory("Main Street")
                    .build();

            BlockHierarchyDTO dto2 = BlockHierarchyDTO.builder()
                    .position("0101")
                    .navigationId("7")
                    .category("Restaurant")
                    .description("Under Food and Drink")
                    .level("TERTIARY")
                    .parentCategory("Food and Drink")
                    .build();

            given(blockRepository.retrieveBlockHierarchy()).willReturn(Arrays.asList(dto1, dto2));

            List<BlockHierarchyModel> result = blockManagementService.getBlockHierarchyList();

            assertThat(result).hasSize(2);
            assertThat(result.get(0).getCategory()).isEqualTo("Food and Drink");
            assertThat(result.get(0).getLevel()).isEqualTo("SECONDARY");
            assertThat(result.get(1).getCategory()).isEqualTo("Restaurant");
            assertThat(result.get(1).getParentCategory()).isEqualTo("Food and Drink");
            verify(blockRepository, times(1)).retrieveBlockHierarchy();
        }

        @Test
        @DisplayName("Success: Returns empty list when no hierarchy exists")
        void getBlockHierarchyList_EmptyList() {
            given(blockRepository.retrieveBlockHierarchy())
                    .willReturn(Collections.emptyList());

            List<BlockHierarchyModel> result = blockManagementService.getBlockHierarchyList();

            assertThat(result).isEmpty();
            verify(blockRepository, times(1)).retrieveBlockHierarchy();
        }
    }

    @Nested
    @DisplayName("createNavigationBlock method")
    class CreateNavigationBlockTest {

        private NavigationBlockDTO navigationDTO;
        private final String PARENT_NAV_ID = "1";
        private final String NEW_NAV_ID = "17";

        @BeforeEach
        void setUp() {
            navigationDTO = new NavigationBlockDTO();
            navigationDTO.setTitle("Entertainment");
            navigationDTO.setDescription("Entertainment venues and activities");
            navigationDTO.setSvgData("<g id=\"entertainment\"><rect x=\"50\" y=\"100\" fill=\"#FF5722\"/></g>");
        }

        @Test
        @DisplayName("Success: Creates Navigation block with Label block together")
        void createNavigationBlock_Success() {
            BlockPositionDTO parentLastPos = new BlockPositionDTO();
            parentLastPos.setNs("05");
            parentLastPos.setNr(null);
            parentLastPos.setNl(null);

            BlockPositionDTO navBlockPos = new BlockPositionDTO();
            navBlockPos.setNs("06");
            navBlockPos.setNr(null);
            navBlockPos.setNl(null);
            navBlockPos.setPosition("06");

            given(blockRepository.insertNavigationBlock(anyString(), anyString(), anyString())).willReturn(true);
            given(blockRepository.retrieveLastInsertId()).willReturn(Optional.of(NEW_NAV_ID));
            given(blockRepository.findLastBlockPosition(PARENT_NAV_ID)).willReturn(parentLastPos);
            given(blockRepository.findNavigationBlockPosition(NEW_NAV_ID)).willReturn(navBlockPos);
            given(blockRepository.insertMapBlock(anyString(), anyString(), any(), anyString(), any(), any(), anyString(), any())).willReturn(true);

            String result = blockManagementService.createNavigationBlock(navigationDTO, PARENT_NAV_ID);

            assertThat(result).isEqualTo(NEW_NAV_ID);

            verify(blockRepository, times(1))
                    .insertNavigationBlock(
                            eq("Entertainment"),
                            eq("Entertainment venues and activities"),
                            contains("<g id=\"entertainment\">"));

            verify(blockRepository, times(2)).insertMapBlock(anyString(), anyString(), any(), anyString(), any(), any(), anyString(), any());
        }

        @Test
        @DisplayName("Failure: Throws BlockCreationException when navigation ID retrieval fails")
        void createNavigationBlock_FailToRetrieveId_ThrowsException() {
            given(blockRepository.insertNavigationBlock(anyString(), anyString(), anyString())).willReturn(true);
            given(blockRepository.retrieveLastInsertId()).willReturn(Optional.empty());

            assertThatThrownBy(() ->
                    blockManagementService.createNavigationBlock(navigationDTO, PARENT_NAV_ID))
                    .isInstanceOf(BlockCreationException.class)
                    .hasMessageContaining("Failed to retrieve navigation ID");

            verify(blockRepository, never()).insertMapBlock(anyString(), anyString(), any(), anyString(), any(), any(), anyString(), any());
        }
    }

    @Nested
    @DisplayName("createOrganisationBlock method - All fields")
    class CreateOrganisationBlockFullTest {

        private OrganisationBlockDTO fullDTO;
        private final String NAV_ID = "7";  // Restaurant street
        private final String ORG_ID = "50";

        @BeforeEach
        void setUp() {
            fullDTO = new OrganisationBlockDTO();
            fullDTO.setTitle("Qbao");
            fullDTO.setDescription("Authentic Chinese and Asian cuisine");
            fullDTO.setSvgData("<g id=\"restaurant\"><rect fill=\"#E53935\"/></g>");
            fullDTO.setInstagram("@qbao_cardiff");
            fullDTO.setFacebook("QBAO");
            fullDTO.setAddress("25 St Mary St, Cardiff CF10 1AA");
            fullDTO.setWeeklyPromo("Dim Sum Sunday: All-you-can-eat for £20");
            fullDTO.setDailyPromo("Lunch Special: Set menu £8.99 before 3PM");
        }

        @Test
        @DisplayName("Success: Creates Organisation block with all panel data")
        void createOrganisationBlock_AllFields_Success() {
            BlockPositionDTO lastPos = new BlockPositionDTO();
            lastPos.setNs("01");
            lastPos.setNr("01");
            lastPos.setNl("05");
            lastPos.setPosition("010105");

            given(blockRepository.findLastBlockPosition(NAV_ID)).willReturn(lastPos);
            given(blockRepository.insertOrganisationBlock(anyString(), anyString(), anyString())).willReturn(true);
            given(blockRepository.retrieveLastInsertId()).willReturn(Optional.of(ORG_ID));
            given(blockRepository.insertMapBlock(anyString(), anyString(), any(), anyString(), any(), any(), anyString(), anyString())).willReturn(true);
            given(blockRepository.insertPanelContent(anyString(), anyString(), anyString(), anyString())).willReturn(true);
            given(blockRepository.insertPanelInfo(anyString(), anyString())).willReturn(true);
            given(blockRepository.insertPanelLink(anyString(), anyString(), anyString())).willReturn(true);
            given(blockRepository.insertPanelPromo(anyString(), anyString(), anyString())).willReturn(true);

            blockManagementService.createOrganisationBlock(fullDTO, NAV_ID);

            verify(blockRepository, times(1))
                    .insertOrganisationBlock(eq("010106-qbao"), eq("Qbao"), eq("Authentic Chinese and Asian cuisine"));

            verify(blockRepository, times(1))
                    .insertMapBlock(eq("Organisation"), eq(NAV_ID), isNull(), eq("01"), eq("01"), eq("06"), eq("010106"), eq(ORG_ID));

            verify(blockRepository, times(1))
                    .insertPanelContent(contains("<g id=\"restaurant\">"), eq("Qbao"), eq("Authentic Chinese and Asian cuisine"), eq(ORG_ID));

            verify(blockRepository, times(1)).insertPanelInfo(eq("25 St Mary St, Cardiff CF10 1AA"), eq(ORG_ID));

            verify(blockRepository, times(1)).insertPanelLink(eq("Instagram"), eq("@qbao_cardiff"), eq(ORG_ID));
            verify(blockRepository, times(1)).insertPanelLink(eq("Facebook"), eq("QBAO"), eq(ORG_ID));

            verify(blockRepository, times(1)).insertPanelPromo(eq("weekly"), contains("Dim Sum Sunday"), eq(ORG_ID));
            verify(blockRepository, times(1)).insertPanelPromo(eq("daily"), contains("Lunch Special"), eq(ORG_ID));
        }
    }

    @Nested
    @DisplayName("createOrganisationBlock method - Required fields only")
    class CreateOrganisationBlockMinimalTest {

        private OrganisationBlockDTO minimalDTO;
        private final String NAV_ID = "9";  // Cafe street
        private final String ORG_ID = "51";

        @BeforeEach
        void setUp() {
            minimalDTO = new OrganisationBlockDTO();
            minimalDTO.setTitle("Simple Cafe");
            minimalDTO.setDescription("A cozy local cafe");
            minimalDTO.setSvgData("<g id=\"cafe\"/>");
            minimalDTO.setAddress("1 High Street, Cardiff");
        }

        @Test
        @DisplayName("Success: Creates Organisation block without optional panel data")
        void createOrganisationBlock_OnlyRequiredFields_Success() {
            BlockPositionDTO lastPos = new BlockPositionDTO();
            lastPos.setNs("02");
            lastPos.setNr("01");
            lastPos.setNl("02");
            lastPos.setPosition("020102");

            given(blockRepository.findLastBlockPosition(NAV_ID)).willReturn(lastPos);
            given(blockRepository.insertOrganisationBlock(anyString(), anyString(), anyString())).willReturn(true);
            given(blockRepository.retrieveLastInsertId()).willReturn(Optional.of(ORG_ID));
            given(blockRepository.insertMapBlock(anyString(), anyString(), any(), anyString(), any(), any(), anyString(), anyString())).willReturn(true);
            given(blockRepository.insertPanelContent(anyString(), anyString(), anyString(), anyString())).willReturn(true);
            given(blockRepository.insertPanelInfo(anyString(), anyString())).willReturn(true);

            blockManagementService.createOrganisationBlock(minimalDTO, NAV_ID);

            verify(blockRepository, times(1)).insertOrganisationBlock(anyString(), anyString(), anyString());
            verify(blockRepository, times(1)).insertMapBlock(anyString(), anyString(), any(), anyString(), any(), any(), anyString(), anyString());
            verify(blockRepository, times(1)).insertPanelContent(anyString(), anyString(), anyString(), anyString());
            verify(blockRepository, times(1)).insertPanelInfo(anyString(), anyString());

            verify(blockRepository, never()).insertPanelLink(anyString(), anyString(), anyString());
            verify(blockRepository, never()).insertPanelPromo(anyString(), anyString(), anyString());
        }
    }

    @Nested
    @DisplayName("createOrganisationBlock method - Exception handling")
    class CreateOrganisationBlockExceptionTest {

        private OrganisationBlockDTO dto;
        private final String NAV_ID = "7";
        private final String ORG_ID = "52";

        @BeforeEach
        void setUp() {
            dto = new OrganisationBlockDTO();
            dto.setTitle("Test Restaurant");
            dto.setDescription("Test description");
            dto.setSvgData("<g/>");
            dto.setAddress("Test Address");
            dto.setInstagram("@test");
        }

        @Test
        @DisplayName("Failure: Throws BlockCreationException when panel content insert fails")
        void createOrganisationBlock_PanelContentFails_ThrowsException() {
            BlockPositionDTO lastPos = new BlockPositionDTO();
            lastPos.setNs("01");
            lastPos.setNr("01");
            lastPos.setNl("01");

            given(blockRepository.findLastBlockPosition(NAV_ID)).willReturn(lastPos);
            given(blockRepository.insertOrganisationBlock(anyString(), anyString(), anyString())).willReturn(true);
            given(blockRepository.retrieveLastInsertId()).willReturn(Optional.of(ORG_ID));
            given(blockRepository.insertMapBlock(anyString(), anyString(), any(), anyString(), any(), any(), anyString(), anyString())).willReturn(true);
            given(blockRepository.insertPanelContent(anyString(), anyString(), anyString(), anyString()))
                    .willReturn(false);

            assertThatThrownBy(() ->
                    blockManagementService.createOrganisationBlock(dto, NAV_ID))
                    .isInstanceOf(BlockCreationException.class)
                    .hasMessageContaining("insert panel content");

            verify(blockRepository, never()).insertPanelInfo(anyString(), anyString());
        }

        @Test
        @DisplayName("Failure: Throws BlockCreationException when organisation ID retrieval fails")
        void createOrganisationBlock_FailToRetrieveOrgId_ThrowsException() {
            BlockPositionDTO lastPos = new BlockPositionDTO();
            lastPos.setNs("01");
            lastPos.setNr("01");
            lastPos.setNl("01");

            given(blockRepository.findLastBlockPosition(NAV_ID)).willReturn(lastPos);
            given(blockRepository.insertOrganisationBlock(anyString(), anyString(), anyString())).willReturn(true);
            given(blockRepository.retrieveLastInsertId()).willReturn(Optional.empty());

            assertThatThrownBy(() ->
                    blockManagementService.createOrganisationBlock(dto, NAV_ID))
                    .isInstanceOf(BlockCreationException.class)
                    .hasMessageContaining("Failed to retrieve organisation ID");

            verify(blockRepository, never()).insertMapBlock(anyString(), anyString(), any(),
                    anyString(), any(), any(), anyString(), anyString());
        }
    }
}