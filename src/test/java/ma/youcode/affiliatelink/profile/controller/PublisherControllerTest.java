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

// import ma.youcode.affiliatelink.profile.dto.CreatePublisherRequest;
// import ma.youcode.affiliatelink.profile.enums.Niche;
// import ma.youcode.affiliatelink.profile.service.PublisherService;

// @WebMvcTest(PublisherController.class)
// @AutoConfigureMockMvc(addFilters = false)
// class PublisherControllerTest {

//     @Autowired
//     private MockMvc mockMvc;

//     @MockitoBean
//     private PublisherService publisherService;

//     // 1. Create publisher successfully
//     @Test
//     void createPublisher_shouldReturn201_whenDataIsValid() throws Exception {

//         when(publisherService.createPublisher(any(CreatePublisherRequest.class)))
//                 .thenReturn(null);

//         mockMvc.perform(post("/api/publishers")
//                 .contentType(MediaType.APPLICATION_JSON)
//                 .content(String.format("""
//                         {
//                             "email": "publisher@example.com",
//                             "firstName": "Ahmed",
//                             "lastName": "Ali",
//                             "niche": "%s",
//                             "bio": "Technology content creator",
//                             "country": "Morocco"
//                         }
//                         """, Niche.values()[0].name())))
//                 .andExpect(status().isCreated());

//         verify(publisherService).createPublisher(any(CreatePublisherRequest.class));
//     }

//     // 2. Invalid publisher request
//     @Test
//     void createPublisher_shouldReturn400_whenRequestIsInvalid() throws Exception {

//         mockMvc.perform(post("/api/publishers")
//                 .contentType(MediaType.APPLICATION_JSON)
//                 .content("""
//                         {
//                             "email": "invalid-email",
//                             "firstName": "",
//                             "lastName": "",
//                             "niche": null,
//                             "country": ""
//                         }
//                         """))
//                 .andExpect(status().isBadRequest());

//         verifyNoInteractions(publisherService);
//     }

//     // 3. Get all publishers
//     @Test
//     void showPublishers_shouldReturn200_whenPublishersExist() throws Exception {

//         when(publisherService.showPublishers()).thenReturn(List.of());

//         mockMvc.perform(get("/api/publishers"))
//                 .andExpect(status().isOk())
//                 .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
//                 .andExpect(jsonPath("$").isArray())
//                 .andExpect(jsonPath("$.length()").value(0));

//         verify(publisherService).showPublishers();
//     }

//     // 4. Find publisher by ID
//     @Test
//     void showPublisher_shouldReturn200_whenPublisherExists() throws Exception {

//         when(publisherService.findPublisher(1L)).thenReturn(null);

//         mockMvc.perform(get("/api/publishers/{id}", 1L))
//                 .andExpect(status().isOk());

//         verify(publisherService).findPublisher(1L);
//     }
// }
