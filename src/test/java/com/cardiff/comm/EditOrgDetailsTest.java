package com.cardiff.comm;

import com.cardiff.comm.controller.BlockController;
import com.cardiff.comm.dto.BlockDTO;
import com.cardiff.comm.dto.LinkDTO;
import com.cardiff.comm.dto.PromoDTO;
import com.cardiff.comm.repository.BlockRepository;
import com.cardiff.comm.service.BlockManagementService;
import com.cardiff.comm.service.BlockService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.servlet.ModelAndView;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EditOrgDetailsTest {

    @Mock
    private BlockRepository blockRepository;

    @Mock
    private BlockManagementService blockManagementService;

    @Mock
    private BlockService blockService;

    @InjectMocks
    private BlockController blockController;

    private BlockDTO mockBlock;

    @BeforeEach
    void setUp() {
        mockBlock = new BlockDTO();
        mockBlock.setBlockId(1L);
        mockBlock.setTitle("Test Organisation");
    }

    @Test
    @DisplayName("Should correctly extract full data (Links & Promos)")
    void testEditOrganisation_Success_WithFullData() {
        List<LinkDTO> links = new ArrayList<>();

        LinkDTO insta = new LinkDTO();
        insta.setLinkType("Instagram");
        insta.setUrl("http://instagram.com/test");
        insta.setDescription("InstaDesc");
        links.add(insta);

        LinkDTO fb = new LinkDTO();
        fb.setLinkType("Facebook");
        fb.setUrl("http://facebook.com/test");
        fb.setDescription("FbDesc");
        links.add(fb);

        mockBlock.setLinks(links);

        List<PromoDTO> promos = new ArrayList<>();

        PromoDTO weekly = new PromoDTO();
        weekly.setType("weekly");
        weekly.setText("50% off");
        promos.add(weekly);

        PromoDTO daily = new PromoDTO();
        daily.setType("daily");
        daily.setText("Free coffee");
        promos.add(daily);

        mockBlock.setPromos(promos);

        when(blockRepository.findOrganisationDetailsById(1L)).thenReturn(mockBlock);

        ModelAndView result = blockController.editOrganisation(1L);

        assertEquals("editOrgDetails", result.getViewName());

        assertEquals("http://instagram.com/test", result.getModel().get("instagramVal"));
        assertEquals("http://facebook.com/test", result.getModel().get("facebookVal"));
        assertEquals("50% off", result.getModel().get("weeklyVal"));
        assertEquals("Free coffee", result.getModel().get("dailyVal"));
    }

    @Test
    @DisplayName("Should handle null/empty data gracefully")
    void testEditOrganisation_Success_WithNullLinksAndPromos() {
        mockBlock.setLinks(null);
        mockBlock.setPromos(null);

        when(blockRepository.findOrganisationDetailsById(1L)).thenReturn(mockBlock);

        ModelAndView result = blockController.editOrganisation(1L);

        assertEquals("", result.getModel().get("instagramVal"));
        assertEquals("", result.getModel().get("facebookVal"));
        assertEquals("", result.getModel().get("weeklyVal"));
        assertEquals("", result.getModel().get("dailyVal"));
    }
}