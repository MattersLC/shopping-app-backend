package com.orlandroid.shopping;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.orlandroid.shopping.adapter.in.web.dto.AddItemRequest;
import com.orlandroid.shopping.adapter.in.web.dto.CreateListRequest;
import com.orlandroid.shopping.domain.ShoppingList;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@org.springframework.context.annotation.Import(TestMqttConfig.class)
class AddItemIntegrationTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    com.orlandroid.shopping.adapter.out.persistence.UserJpaRepository userRepository;

    @Test
    void addItemToList() throws Exception {
        // Create User
        com.orlandroid.shopping.adapter.out.persistence.entity.UserJpaEntity user = new com.orlandroid.shopping.adapter.out.persistence.entity.UserJpaEntity();
        user.setId(java.util.UUID.randomUUID());
        user.setName("Test");
        user.setLastName("User");
        user.setEmail("test-user");
        user.setPassword("password");
        userRepository.save(user);

        // 1. Create List
        CreateListRequest createRequest = new CreateListRequest("Test List");
        MvcResult createResult = mockMvc.perform(post("/api/lists")
                        .with(jwt().jwt(builder -> builder.subject("test-user")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andReturn();

        ShoppingList createdList = objectMapper.readValue(createResult.getResponse().getContentAsString(), ShoppingList.class);

        // 2. Add Item with Integer Quantity
        AddItemRequest addItemRequest = new AddItemRequest("Apples", 5, "Some notes", null, null, null);
        
        mockMvc.perform(post("/api/lists/" + createdList.getId() + "/items")
                        .with(jwt().jwt(builder -> builder.subject("test-user")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(addItemRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].title").value("Apples"))
                .andExpect(jsonPath("$.items[0].quantity").value(5));

        // 3. Get Items
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/api/lists/" + createdList.getId() + "/items")
                        .with(jwt().jwt(builder -> builder.subject("test-user"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Apples"))
                .andExpect(jsonPath("$[0].quantity").value(5));

        // 4. Verify Counts in List
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/api/lists/" + createdList.getId())
                        .with(jwt().jwt(builder -> builder.subject("test-user"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItemsCount").value(1))
                .andExpect(jsonPath("$.completedItemsCount").value(0));
    }
}
