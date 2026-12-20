// package ma.youcode.affiliatelink.profile.controller;

// import static org.mockito.ArgumentMatchers.any;
// import static org.mockito.Mockito.*;
// import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
// import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// import java.util.List;

// import org.junit.jupiter.api.Test;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
// import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
// import org.springframework.http.MediaType;
// import org.springframework.test.context.bean.override.mockito.MockitoBean;
// import org.springframework.test.web.servlet.MockMvc;

// import ma.youcode.affiliatelink.profile.dto.CreateAdvertiserRequest;
// import ma.youcode.affiliatelink.profile.service.AdvertiserService;
// import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

// @WebMvcTest(AdvertiserController.class)
// @AutoConfigureMockMvc(addFilters = false)
// class AdvertiserControllerTest {

//     @Autowired
//     private MockMvc mockMvc;

//     @MockitoBean
//     private AdvertiserService advertiserService;

//     // 1. Create advertiser successfully
//     @Test
//     void createAdvertiser_shouldReturn201_whenDataIsValid() throws Exception {

//         when(advertiserService.createAdvertiser(any(CreateAdvertiserRequest.class)))
//                 .thenReturn(null);

//         mockMvc.perform(post("/api/advertisers")
//                 .contentType(MediaType.APPLICATION_JSON)
//                 .content("""
//                         {
//                             "email": "advertiser@example.com",
//                             "companyName": "Tech Company",
//                             "sector": "Technology",
//                             "website": "https://example.com"
//                         }
//                         """))
//                 .andDo(print())
//                 .andExpect(status().isCreated());

//         verify(advertiserService).createAdvertiser(any(CreateAdvertiserRequest.class));
//     }

//     // 2. Invalid advertiser request
//     @Test
//     void createAdvertiser_shouldReturn400_whenRequestIsInvalid() throws Exception {

//         mockMvc.perform(post("/api/advertisers")
//                 .contentType(MediaType.APPLICATION_JSON)
//                 .content("""
//                         {
//                             "email": "invalid-email",
//                             "companyName": "",
//                             "sector": "",
//                             "website": "https://example.com"
//                         }
//                         """))
//                 .andExpect(status().isBadRequest());

//         verifyNoInteractions(advertiserService);
//     }

//     // 3. Get all advertisers
//     @Test
//     void showAdvertisers_shouldReturn200_whenAdvertisersExist() throws Exception {

//         when(advertiserService.showAdvertiser()).thenReturn(List.of());

//         mockMvc.perform(get("/api/advertisers"))
//                 .andExpect(status().isOk())
//                 .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
//                 .andExpect(jsonPath("$").isArray())
//                 .andExpect(jsonPath("$.length()").value(0));

//         verify(advertiserService).showAdvertiser();
//     }

//     // 4. Find advertiser by ID
//     @Test
//     void findAdvertiser_shouldReturn200_whenAdvertiserExists() throws Exception {

//         when(advertiserService.findAdvertiser(1L)).thenReturn(null);

//         mockMvc.perform(get("/api/advertisers/{id}", 1L))
//                 .andExpect(status().isOk());

//         verify(advertiserService).findAdvertiser(1L);
//     }
// }
