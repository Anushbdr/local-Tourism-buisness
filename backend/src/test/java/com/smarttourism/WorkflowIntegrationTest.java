package com.smarttourism;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class WorkflowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private MockHttpSession login(String email, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("email", email, "password", password))))
                .andExpect(status().isOk())
                .andReturn();
        return (MockHttpSession) result.getRequest().getSession(false);
    }

    @Test
    void testUnauthorizedAccessIsBlocked() throws Exception {
        mockMvc.perform(get("/api/admin/stats")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/bookings/my")).andExpect(status().isUnauthorized());

        MockHttpSession touristSession = login("tourist@smarttourism.in", "Tourist@123");
        mockMvc.perform(get("/api/admin/stats").session(touristSession))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/businesses/my").session(touristSession))
                .andExpect(status().isForbidden());
    }

    @Test
    void testAdminCannotBeRegisteredPublicly() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "fullName", "Bad Actor",
                                "email", "hacker@example.com",
                                "password", "Password@123",
                                "role", "ADMIN"
                        ))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testFullEndToEndTourismLifecycle() throws Exception {
        // 1. Register & login new tourist
        mockMvc.perform(post("/api/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "fullName", "Sneha Pai",
                                "email", "sneha.test@smarttourism.in",
                                "password", "Tourist@123",
                                "phone", "+91 98450 99887",
                                "role", "TOURIST",
                                "city", "Udupi",
                                "state", "Karnataka"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("TOURIST"));
        MockHttpSession touristSession = login("sneha.test@smarttourism.in", "Tourist@123");

        // 2. Register & login new business owner
        mockMvc.perform(post("/api/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "fullName", "Vikram Hegde",
                                "email", "vikram.test@smarttourism.in",
                                "password", "Owner@123",
                                "phone", "+91 99001 55443",
                                "role", "BUSINESS_OWNER",
                                "city", "Hampi",
                                "state", "Karnataka"
                        ))))
                .andExpect(status().isCreated());
        MockHttpSession ownerSession = login("vikram.test@smarttourism.in", "Owner@123");

        // 3. Admin login & fetch categories + destinations
        MockHttpSession adminSession = login("admin@smarttourism.in", "Admin@123");
        JsonNode cats = objectMapper.readTree(mockMvc.perform(get("/api/businesses/categories"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
        JsonNode dests = objectMapper.readTree(mockMvc.perform(get("/api/destinations"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
        long categoryId = cats.get(0).get("id").asLong();
        long destinationId = dests.get(0).get("id").asLong();

        // 4. Owner registers a business (starts PENDING)
        MvcResult bizRes = mockMvc.perform(post("/api/businesses")
                        .session(ownerSession).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Hampi Golden Dawn Stay",
                                "categoryId", categoryId,
                                "destinationId", destinationId,
                                "description", "Charming heritage courtyard stay near the Tungabhadra River with guided sunrise walks.",
                                "address", "Bazaar Road, Hampi, Vijayanagara",
                                "contactNumber", "+91 98800 11223",
                                "email", "stay@goldendawn.in",
                                "basePrice", 3200,
                                "priceUnit", "per night"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.approvalStatus").value("PENDING"))
                .andReturn();
        long businessId = objectMapper.readTree(bizRes.getResponse().getContentAsString()).get("id").asLong();

        // 5. Verify pending business is NOT in public search
        String publicSearchBefore = mockMvc.perform(get("/api/businesses").param("q", "Golden Dawn"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertThat(publicSearchBefore).doesNotContain("Hampi Golden Dawn Stay");

        // 6. Another owner cannot edit Vikram's business
        MockHttpSession otherOwner = login("coastal@smarttourism.in", "Owner@123");
        mockMvc.perform(delete("/api/businesses/" + businessId).session(otherOwner).with(csrf()))
                .andExpect(status().isForbidden());

        // 7. Admin approves the business
        mockMvc.perform(patch("/api/admin/businesses/" + businessId + "/approval")
                        .session(adminSession).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("status", "APPROVED", "featured", false))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.approvalStatus").value("APPROVED"));

        // 8. Owner adds a service
        MvcResult svcRes = mockMvc.perform(post("/api/services/business/" + businessId)
                        .session(ownerSession).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Sunrise Courtyard Room",
                                "description", "Spacious double room with breakfast.",
                                "price", 3200,
                                "priceUnit", "per night",
                                "duration", "1 Night",
                                "maxCapacity", 4,
                                "available", true
                        ))))
                .andExpect(status().isCreated()).andReturn();
        long serviceId = objectMapper.readTree(svcRes.getResponse().getContentAsString()).get("id").asLong();

        // 9. Tourist favorites business and creates booking
        mockMvc.perform(post("/api/favorites/" + businessId).session(touristSession).with(csrf()))
                .andExpect(status().isOk());

        MvcResult bookRes = mockMvc.perform(post("/api/bookings")
                        .session(touristSession).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "businessId", businessId,
                                "serviceId", serviceId,
                                "bookingDate", LocalDate.now().plusDays(5).toString(),
                                "guests", 2,
                                "specialRequests", "Early check-in if possible."
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.totalAmount").value(6400.0))
                .andReturn();
        long bookingId = objectMapper.readTree(bookRes.getResponse().getContentAsString()).get("id").asLong();

        // 10. Cannot review before COMPLETED
        mockMvc.perform(post("/api/reviews")
                        .session(touristSession).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "bookingId", bookingId, "rating", 5, "comment", "Trying to review too early!"
                        ))))
                .andExpect(status().isBadRequest());

        // 11. Owner confirms then completes the booking
        mockMvc.perform(patch("/api/bookings/" + bookingId + "/status")
                        .session(ownerSession).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("status", "CONFIRMED", "ownerNote", "See you soon"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));

        mockMvc.perform(patch("/api/bookings/" + bookingId + "/status")
                        .session(ownerSession).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("status", "COMPLETED", "ownerNote", "Thank you!"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        // 12. Tourist submits review & duplicate is rejected
        mockMvc.perform(post("/api/reviews")
                        .session(touristSession).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "bookingId", bookingId, "rating", 5,
                                "title", "Lovely stay", "comment", "Warm hospitality and peaceful courtyard near the ruins."
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rating").value(5));

        mockMvc.perform(post("/api/reviews")
                        .session(touristSession).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "bookingId", bookingId, "rating", 4, "comment", "Duplicate review attempt should fail."
                        ))))
                .andExpect(status().isConflict());

        // 13. Average rating updated on business
        mockMvc.perform(get("/api/businesses/" + businessId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.averageRating").value(5.0))
                .andExpect(jsonPath("$.reviewCount").value(1));
    }

    @Test
    void publicPagesAndCatalogFilters() throws Exception {
        mockMvc.perform(get("/index.html")).andExpect(status().isOk());
        mockMvc.perform(get("/assets/hampi.jpg")).andExpect(status().isOk());
        mockMvc.perform(get("/api/destinations").param("q", "Coorg"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].district").value("Kodagu"));
        mockMvc.perform(get("/api/businesses").param("district","Kodagu").param("maxPrice","4200"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content[0].name").value("Kaveri Estate Sanctuary"));
        mockMvc.perform(get("/api/businesses").param("district","Kodagu").param("maxPrice","400"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    void roleDashboardDataLoads() throws Exception {
        var tourist = login("tourist@smarttourism.in","Tourist@123");
        var admin = login("admin@smarttourism.in","Admin@123");
        var owner = login("owner@smarttourism.in","Owner@123");
        for (String path : new String[]{"users/me/stats","favorites","bookings/my","notifications","reviews/my"}) {
            mockMvc.perform(get("/api/" + path).session(tourist)).andExpect(status().isOk());
        }
        for (String path : new String[]{"businesses/owner/stats","businesses/my","bookings/owner","notifications"}) {
            mockMvc.perform(get("/api/" + path).session(owner)).andExpect(status().isOk());
        }
        for (String path : new String[]{"stats","users","bookings","categories","businesses","reviews"}) {
            mockMvc.perform(get("/api/admin/" + path).session(admin)).andExpect(status().isOk());
        }
    }

    @Test
    void deactivationEndsActiveLogin() throws Exception {
        String email = "account.status@example.org";
        var registration = mockMvc.perform(post("/api/auth/register").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("fullName","Status Test", "email",email,
                        "password","Tourist@123","role","TOURIST"))))
                .andExpect(status().isCreated()).andReturn();
        long id = objectMapper.readTree(registration.getResponse().getContentAsString()).get("id").asLong();
        var user = login(email,"Tourist@123");
        var admin = login("admin@smarttourism.in","Admin@123");
        mockMvc.perform(patch("/api/admin/users/" + id + "/status").session(admin).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content("{\"active\":false}")).andExpect(status().isOk());
        mockMvc.perform(get("/api/users/me").session(user)).andExpect(status().isUnauthorized());
    }

    @Test
    void serviceAvailabilityAndCancellation() throws Exception {
        var owner = login("owner@smarttourism.in","Owner@123");
        var tourist = login("tourist@smarttourism.in","Tourist@123");
        var result = mockMvc.perform(get("/api/businesses").param("q", "Kaveri Estate Sanctuary"))
                .andExpect(status().isOk()).andReturn();
        var first = objectMapper.readTree(result.getResponse().getContentAsString()).get("content").get(0);
        long businessId = first.get("id").asLong();
        String service = objectMapper.writeValueAsString(Map.of("name","Coffee tasting","price",120,
                "priceUnit","per person","maxCapacity",3,"available",false));
        var created = mockMvc.perform(post("/api/services/business/" + businessId).session(owner).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(service)).andExpect(status().isCreated()).andReturn();
        long serviceId = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asLong();
        String booking = objectMapper.writeValueAsString(Map.of("businessId",businessId,"serviceId",serviceId,
                "guests",2,"bookingDate",LocalDate.now().plusDays(2).toString()));
        mockMvc.perform(post("/api/bookings").session(tourist).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(booking)).andExpect(status().isBadRequest());
        mockMvc.perform(put("/api/services/" + serviceId).session(owner).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(service.replace("false","true")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.available").value(true));
        var request = mockMvc.perform(post("/api/bookings").session(tourist).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(booking)).andExpect(status().isCreated()).andReturn();
        long bookingId = objectMapper.readTree(request.getResponse().getContentAsString()).get("id").asLong();
        mockMvc.perform(patch("/api/bookings/" + bookingId + "/cancel").session(tourist).with(csrf()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("CANCELLED"));
    }
}
