package com.orlandroid.shopping;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.orlandroid.shopping.adapter.in.web.dto.CreateListRequest;
import com.orlandroid.shopping.adapter.in.web.dto.JoinListRequest;
import com.orlandroid.shopping.adapter.out.persistence.UserJpaRepository;
import com.orlandroid.shopping.adapter.out.persistence.entity.UserJpaEntity;
import com.orlandroid.shopping.domain.ShoppingList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@org.springframework.context.annotation.Import(TestMqttConfig.class)
class JoinListIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserJpaRepository userJpaRepository;

    @BeforeEach
    void setUp() {
        createTestUser("test-owner", "Owner", "User");
        createTestUser("test-joiner", "Joiner", "User");
    }
    
    private void createTestUser(String email, String name, String lastName) {
        if (userJpaRepository.findByEmail(email).isEmpty()) {
            var user = new UserJpaEntity();
            user.setId(UUID.randomUUID());
            user.setEmail(email);
            user.setName(name);
            user.setLastName(lastName);
            user.setPassword("password");
            user.setCreatedAt(LocalDateTime.now());
            userJpaRepository.save(user);
        }
    }

    @Test
    void shouldJoinListWithInvitationCode() throws Exception {
        // 1. Owner creates a List
        CreateListRequest createListRequest = new CreateListRequest("Owner List");
        MvcResult createResult = mockMvc.perform(post("/api/lists")
                        .with(jwt().jwt(builder -> builder.subject("test-owner")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createListRequest)))
                .andExpect(status().isCreated())
                .andReturn();
        
        ShoppingList createdList = objectMapper.readValue(createResult.getResponse().getContentAsString(), ShoppingList.class);
        String invitationCode = createdList.getInvitationCode();

        // 2. Joiner joins the List
        JoinListRequest joinRequest = new JoinListRequest(invitationCode);
        
        mockMvc.perform(post("/api/lists/join")
                        .with(jwt().jwt(builder -> builder.subject("test-joiner")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(joinRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(createdList.getId().toString()))
                .andExpect(jsonPath("$.members[?(@.email == 'test-joiner')]").exists())
                .andExpect(jsonPath("$.members[?(@.email == 'test-joiner')].role").value("MEMBER"));
    }
}
