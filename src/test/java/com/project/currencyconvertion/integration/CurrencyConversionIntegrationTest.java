package com.project.currencyconvertion.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.currencyconvertion.dto.ConversionRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureWebMvc
@TestPropertySource(properties = {
        "external.api.exchange-rate.base-url=https://api.exchangerate-api.com/v4/latest",
        "external.api.exchange-rate.timeout=5000"
})
class CurrencyConversionIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private ObjectMapper objectMapper;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    void convertCurrency_ShouldReturnBadRequest_WhenValidationFails() throws Exception {
        // Given
        ConversionRequest invalidRequest = new ConversionRequest("", "EUR", new BigDecimal("-100.00"));

        // When & Then
        mockMvc.perform(post("/api/v1/currency/convert")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Validation Error"));
    }

    @Test
    void convertCurrencyByParams_ShouldReturnBadRequest_WhenMissingParams() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/v1/currency/convert")
                        .param("from", "USD")
                        .param("to", "EUR"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void convertCurrencyByParams_ShouldReturnBadRequest_WhenInvalidAmount() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/v1/currency/convert")
                        .param("from", "USD")
                        .param("to", "EUR")
                        .param("amount", "invalid"))
                .andExpect(status().isBadRequest());
    }
}
