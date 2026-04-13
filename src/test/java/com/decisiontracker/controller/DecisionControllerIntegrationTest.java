package com.decisiontracker.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DecisionControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldCreateDecisionAndFetchAnalyticsForCurrentUser() throws Exception {
        String token = authenticate();

        MvcResult createDecisionResult = mockMvc.perform(post("/api/decisions")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Join the gym",
                                  "description": "Sign up for a 6-month membership",
                                  "decisionType": "HEALTH",
                                  "expectedOutcome": "Better energy levels",
                                  "confidenceScore": 76,
                                  "mood": "MOTIVATED"
                                }
                                """.replace("MOTIVATED", "EXCITED")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Join the gym"))
                .andReturn();

        JsonNode decisionJson = objectMapper.readTree(createDecisionResult.getResponse().getContentAsString());
        long decisionId = decisionJson.get("id").asLong();

        mockMvc.perform(post("/api/outcomes")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "decisionId": %d,
                                  "actualOutcome": "Kept the routine for three months",
                                  "satisfactionScore": 88,
                                  "notes": "Worth it"
                                }
                                """.formatted(decisionId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.satisfactionScore").value(88));

        mockMvc.perform(get("/api/analytics/summary")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.averageSatisfactionScore").value(88.0))
                .andExpect(jsonPath("$.successRate").value(100.0));
    }

    private String authenticate() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "testuser",
                                  "email": "testuser@example.com",
                                  "password": "password123"
                                }
                                """))
                .andExpect(status().isCreated());

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "testuser",
                                  "password": "password123"
                                }
                                """))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode loginJson = objectMapper.readTree(loginResult.getResponse().getContentAsString());
        return loginJson.get("token").asText();
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }
}
