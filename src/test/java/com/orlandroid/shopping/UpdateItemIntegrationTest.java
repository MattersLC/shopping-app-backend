package com.orlandroid.shopping;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.orlandroid.shopping.adapter.in.web.dto.AddItemRequest;
import com.orlandroid.shopping.adapter.in.web.dto.CreateListRequest;
import com.orlandroid.shopping.adapter.in.web.dto.UpdateItemRequest;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@org.springframework.context.annotation.Import(TestMqttConfig.class)
class UpdateItemIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserJpaRepository userJpaRepository;

    @BeforeEach
    void setUp() {
        if (userJpaRepository.findByEmail("test-user").isEmpty()) {
            UserJpaEntity user = new UserJpaEntity();
            user.setId(UUID.randomUUID());
            user.setEmail("test-user");
            user.setName("Test");
            user.setLastName("User");
            user.setPassword("password");
            user.setCreatedAt(LocalDateTime.now());
            userJpaRepository.save(user);
        }
    }

    @Test
    void shouldUpdateItem() throws Exception {
        // 1. Create a List
        CreateListRequest createListRequest = new CreateListRequest("My List");
        MvcResult createResult = mockMvc.perform(post("/api/lists")
                        .with(jwt().jwt(builder -> builder.subject("test-user")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createListRequest)))
                .andExpect(status().isCreated())
                .andReturn();
        
        ShoppingList createdList = objectMapper.readValue(createResult.getResponse().getContentAsString(), ShoppingList.class);

        // 2. Add an Item
        AddItemRequest addItemRequest = new AddItemRequest("Apples", 5, "Initial notes", null, null, null);
        
        MvcResult addResult = mockMvc.perform(post("/api/lists/" + createdList.getId() + "/items")
                        .with(jwt().jwt(builder -> builder.subject("test-user")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(addItemRequest)))
                .andExpect(status().isOk())
                .andReturn();
        
        ShoppingList listWithItem = objectMapper.readValue(addResult.getResponse().getContentAsString(), ShoppingList.class);
        UUID itemId = listWithItem.getItems().get(0).getId();

        // 3. Update the Item
        UpdateItemRequest updateRequest = new UpdateItemRequest(
            "Green Apples", 
            10, 
            "Better notes", 
            "Test Store", 
            "store-123", 
            "buyer-uuid"
        );

        mockMvc.perform(put("/api/lists/" + createdList.getId() + "/items/" + itemId)
                        .with(jwt().jwt(builder -> builder.subject("test-user")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].title").value("Green Apples"))
                .andExpect(jsonPath("$.items[0].quantity").value(10))
                .andExpect(jsonPath("$.items[0].notes").value("Better notes"))
                .andExpect(jsonPath("$.items[0].preferredStoreLabel").value("Test Store"));
    }
}
