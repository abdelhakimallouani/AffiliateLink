package ma.youcode.affiliatelink.offer.controller;

import ma.youcode.affiliatelink.offer.dto.CampaignResponse;
import ma.youcode.affiliatelink.offer.dto.CreateCampaignRequest;
import ma.youcode.affiliatelink.offer.dto.UpdateCampaignStatusRequest;
import ma.youcode.affiliatelink.offer.enums.CampaignStatus;
import ma.youcode.affiliatelink.offer.service.CampaignService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest({ CampaignController.class, CampaignQueryController.class })
@AutoConfigureMockMvc(addFilters = false)
class CampaignControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CampaignService campaignService;

    // CREATE CAMPAIGN

    @Test
    void shouldCreateCampaign() throws Exception {

        when(campaignService.createCampaign(
                eq(1L), any(CreateCampaignRequest.class)))
                .thenReturn(null);

        mockMvc.perform(post("/api/offres/1/campaigns")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "name": "Summer Campaign",
                            "startDate": "2026-12-01T09:00:00",
                            "endDate": "2026-12-31T18:00:00",
                            "budget": 1000.00,
                            "payoutModel": "CPC",
                            "payoutValue": 5.00
                        }
                        """))
                .andExpect(status().isCreated());

        verify(campaignService).createCampaign(
                eq(1L), any(CreateCampaignRequest.class));
    }

    @Test
    void shouldRejectCampaignWithInvalidData() throws Exception {

        mockMvc.perform(post("/api/offres/1/campaigns")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "name": "",
                            "startDate": null,
                            "endDate": null,
                            "budget": null,
                            "payoutModel": null,
                            "payoutValue": null
                        }
                        """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(campaignService);
    }

    // GET CAMPAIGNS BY STATUS

    @Test
    void shouldGetCampaignsByStatus() throws Exception {

        when(campaignService.getCampaigns(CampaignStatus.ACTIVE))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/campaigns")
                .param("status", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(campaignService).getCampaigns(CampaignStatus.ACTIVE);
    }

    @Test
    void shouldRejectCampaignSearchWithoutStatus() throws Exception {

        mockMvc.perform(get("/api/campaigns"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(campaignService);
    }

    // UPDATE CAMPAIGN STATUS

    @Test
    void shouldUpdateCampaignStatus() throws Exception {

        mockMvc.perform(patch("/api/campaigns/1/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "status": "ACTIVE"
                        }
                        """))
                .andExpect(status().isOk());

        verify(campaignService).updateCampaignStatus(
                eq(1L), any(UpdateCampaignStatusRequest.class));
    }

    @Test
    void shouldRejectInvalidCampaignStatus() throws Exception {

        mockMvc.perform(patch("/api/campaigns/1/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "status": null
                        }
                        """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(campaignService);
    }
}
