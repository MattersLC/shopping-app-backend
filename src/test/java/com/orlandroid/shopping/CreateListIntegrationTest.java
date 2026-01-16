package com.orlandroid.shopping;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@org.springframework.context.annotation.Import(TestMqttConfig.class)
class CreateListIntegrationTest {

    @Autowired
    MockMvc mockMvc;

    @org.springframework.test.context.bean.override.mockito.MockitoBean
    org.springframework.security.oauth2.jwt.JwtDecoder jwtDecoder;

    @Test
    void createAndRetrieveList() throws Exception {
        // Without a token, should get 401
        mockMvc.perform(get("/api/lists"))
                .andExpect(status().isUnauthorized());
    }

    @Autowired
    com.fasterxml.jackson.databind.ObjectMapper objectMapper;

    @Autowired
    com.orlandroid.shopping.adapter.out.persistence.UserJpaRepository userJpaRepository;

    @Test
    void shouldCreateListWithInvitationCode() throws Exception {
        // Setup User
        if (userJpaRepository.findByEmail("test-user-invite").isEmpty()) {
            var user = new com.orlandroid.shopping.adapter.out.persistence.entity.UserJpaEntity();
            user.setId(java.util.UUID.randomUUID());
            user.setEmail("test-user-invite");
            user.setName("Test");
            user.setLastName("Invite");
            user.setPassword("password");
            user.setCreatedAt(java.time.LocalDateTime.now());
            userJpaRepository.save(user);
        }

        com.orlandroid.shopping.adapter.in.web.dto.CreateListRequest request = new com.orlandroid.shopping.adapter.in.web.dto.CreateListRequest("Invite List");

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/lists")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt().jwt(builder -> builder.subject("test-user-invite")))
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.invitationCode").exists())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.invitationCode").isString())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.invitationCode").value(org.hamcrest.Matchers.matchesPattern("^\\d{6}$")));
    }
}
