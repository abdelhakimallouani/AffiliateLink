package ma.youcode.affiliatelink.offer.controller;

import ma.youcode.affiliatelink.offer.dto.CreateOfferRequest;
import ma.youcode.affiliatelink.offer.dto.OfferResponse;
import ma.youcode.affiliatelink.offer.dto.UpdateOfferRequest;
import ma.youcode.affiliatelink.offer.enums.Niche;
import ma.youcode.affiliatelink.offer.service.OfferService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.data.domain.Page;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Set;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OfferController.class)
@AutoConfigureMockMvc(addFilters = false)
class OfferControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OfferService offerService;

    // CREATE OFFER

    @Test
    void shouldCreateOffer() throws Exception {

        when(offerService.craeteOffer(any(CreateOfferRequest.class)))
                .thenReturn(null);

        mockMvc.perform(post("/api/offres")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "advertiserId": 1,
                            "title": "Spring Boot Course",
                            "description": "Online programming course",
                            "targetUrl": "https://example.com",
                            "niche": "TECH",
                            "tags": ["Java", "Spring"]
                        }
                        """))
                .andExpect(status().isCreated());

        verify(offerService).craeteOffer(any(CreateOfferRequest.class));
    }

    @Test
    void shouldRejectOfferWithInvalidData() throws Exception {

        mockMvc.perform(post("/api/offres")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "advertiserId": null,
                            "title": "",
                            "description": "",
                            "targetUrl": "",
                            "niche": null,
                            "tags": []
                        }
                        """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(offerService);
    }

    // GET OFFERS

    @Test
    void shouldGetOffers() throws Exception {

        when(offerService.getOffers(
                any(), any(), any(), any(), any()))
                .thenReturn(Page.empty());

        mockMvc.perform(get("/api/offres"))
                .andExpect(status().isOk());

        verify(offerService).getOffers(
                any(), any(), any(), any(), any());
    }

    // GET OFFER BY ID

    @Test
    void shouldGetOfferById() throws Exception {

        when(offerService.getOfferById(1L))
                .thenReturn(null);

        mockMvc.perform(get("/api/offres/1"))
                .andExpect(status().isOk());

        verify(offerService).getOfferById(1L);
    }

    // UPDATE OFFER
    @Test
    void shouldUpdateOffer() throws Exception {

        when(offerService.updateOffer(
                eq(1L),
                any(UpdateOfferRequest.class))).thenReturn(null);

        mockMvc.perform(put("/api/offres/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "title": "Updated offer",
                            "description": "Updated description",
                            "targetUrl": "https://example.com",
                            "niche": "TECH",
                            "tags": ["Java", "Spring Boot"]
                        }
                        """))
                .andExpect(status().isOk());

        verify(offerService).updateOffer(
                eq(1L),
                any(UpdateOfferRequest.class));
    }
}
