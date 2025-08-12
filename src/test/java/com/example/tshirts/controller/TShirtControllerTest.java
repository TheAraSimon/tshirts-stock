package com.example.tshirts.controller;

import com.example.tshirts.TShirtsApplication;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = TShirtsApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@org.springframework.test.annotation.DirtiesContext(classMode =
        org.springframework.test.annotation.DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class TShirtControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper om;

    @Test
    void incomeOutcomeAndCountFlow() throws Exception {
        String incomeJson = "{\"color\":\"white\",\"cottonPart\":70,\"quantity\":10}";
        mockMvc.perform(post("/api/tshirts/income")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(incomeJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(10));

        String outcomeJson = "{\"color\":\"white\",\"cottonPart\":70,\"quantity\":4}";
        mockMvc.perform(post("/api/tshirts/outcome")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(outcomeJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(6));

        mockMvc.perform(get("/api/tshirts")
                        .param("color", "white")
                        .param("operator", "equal")
                        .param("cottonPart", "70"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalQuantity").value(6));
    }

    @Test
    void batchUploadCsv() throws Exception {
        String csv = "color,cottonPart,quantity\nred,50,5\nblue,80,2\n";
        mockMvc.perform(multipart("/api/tshirts/batch")
                        .file("file", csv.getBytes(StandardCharsets.UTF_8)))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Processed=2")));

        mockMvc.perform(get("/api/tshirts")
                        .param("operator", "moreThan")
                        .param("cottonPart", "60"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalQuantity").value(2));
    }
}
