package com.neo.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.junit4.SpringRunner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@RunWith(SpringRunner.class)
@SpringBootTest
@AutoConfigureMockMvc
public class SecurityControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    public void statusEndpointReturnsServiceHealth() throws Exception {
        mockMvc.perform(get("/security/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.algorithm").value("BCRYPT"));
    }

    @Test
    public void hashEndpointEncodesPasswordUsingBcrypt() throws Exception {
        ObjectNode request = objectMapper.createObjectNode().put("password", "s3cr3t");

        String responseBody = mockMvc.perform(post("/security/hash")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hash").exists())
                .andExpect(jsonPath("$.algorithm").value("BCRYPT"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode responseJson = objectMapper.readTree(responseBody);
        assertThat(responseJson.get("hash").asText()).startsWith("$2");
    }

    @Test
    public void verifyEndpointValidatesPasswords() throws Exception {
        ObjectNode hashRequest = objectMapper.createObjectNode().put("password", "top-secret");

        String hashResponse = mockMvc.perform(post("/security/hash")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(hashRequest.toString()))
                .andReturn()
                .getResponse()
                .getContentAsString();

        String hash = objectMapper.readTree(hashResponse).get("hash").asText();

        ObjectNode verifyRequest = objectMapper.createObjectNode()
                .put("password", "top-secret")
                .put("hash", hash);

        mockMvc.perform(post("/security/verify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(verifyRequest.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valid").value(true));
    }

    @Test
    public void verifyEndpointRejectsInvalidPayload() throws Exception {
        ObjectNode invalidRequest = objectMapper.createObjectNode()
                .put("password", "")
                .put("hash", "whatever");

        mockMvc.perform(post("/security/verify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidRequest.toString()))
                .andExpect(status().isBadRequest());
    }
}
