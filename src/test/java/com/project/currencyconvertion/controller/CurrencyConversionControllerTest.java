package com.project.currencyconvertion.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.currencyconvertion.dto.ConversionRequest;
import com.project.currencyconvertion.dto.ConversionResponse;
import com.project.currencyconvertion.exception.CurrencyNotFoundException;
import com.project.currencyconvertion.exception.ExternalApiException;
import com.project.currencyconvertion.service.CurrencyConversionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CurrencyConversionController.class)
class CurrencyConversionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CurrencyConversionService currencyConversionService;

    @Test
    void convertCurrency_ShouldReturnConversionResponse_WhenValidRequest() throws Exception {
        // Given
        ConversionRequest request = new ConversionRequest("USD", "EUR", new BigDecimal("100.00"));
        ConversionResponse response = new ConversionResponse(
                "USD", "EUR", new BigDecimal("100.00"), new BigDecimal("85.00"),
                new BigDecimal("0.85"), LocalDateTime.now()
        );

        when(currencyConversionService.convertCurrency(any(ConversionRequest.class)))
                .thenReturn(response);

        // When & Then
        mockMvc.perform(post("/api/v1/currency/convert")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.sourceCurrency").value("USD"))
                .andExpect(jsonPath("$.targetCurrency").value("EUR"))
                .andExpect(jsonPath("$.originalAmount").value(100.00))
                .andExpect(jsonPath("$.convertedAmount").value(85.00))
                .andExpect(jsonPath("$.exchangeRate").value(0.85));
    }

    @Test
    void convertCurrency_ShouldReturnBadRequest_WhenInvalidRequest() throws Exception {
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
    void convertCurrency_ShouldReturnNotFound_WhenCurrencyNotFound() throws Exception {
        // Given
        ConversionRequest request = new ConversionRequest("USD", "XYZ", new BigDecimal("100.00"));
        
        when(currencyConversionService.convertCurrency(any(ConversionRequest.class)))
                .thenThrow(new CurrencyNotFoundException("Currency XYZ not found"));

        // When & Then
        mockMvc.perform(post("/api/v1/currency/convert")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Currency Not Found"))
                .andExpect(jsonPath("$.message").value("Currency XYZ not found"));
    }

    @Test
    void convertCurrency_ShouldReturnServiceUnavailable_WhenExternalApiException() throws Exception {
        // Given
        ConversionRequest request = new ConversionRequest("USD", "EUR", new BigDecimal("100.00"));
        
        when(currencyConversionService.convertCurrency(any(ConversionRequest.class)))
                .thenThrow(new ExternalApiException("External API is unavailable"));

        // When & Then
        mockMvc.perform(post("/api/v1/currency/convert")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status").value(503))
                .andExpect(jsonPath("$.error").value("External Service Error"))
                .andExpect(jsonPath("$.message").value("External API is unavailable"));
    }

    @Test
    void convertCurrencyByParams_ShouldReturnConversionResponse_WhenValidParams() throws Exception {
        // Given
        ConversionResponse response = new ConversionResponse(
                "USD", "EUR", new BigDecimal("100.00"), new BigDecimal("85.00"),
                new BigDecimal("0.85"), LocalDateTime.now()
        );

        when(currencyConversionService.convertCurrency(any(ConversionRequest.class)))
                .thenReturn(response);

        // When & Then
        mockMvc.perform(get("/api/v1/currency/convert")
                        .param("from", "USD")
                        .param("to", "EUR")
                        .param("amount", "100.00"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.sourceCurrency").value("USD"))
                .andExpect(jsonPath("$.targetCurrency").value("EUR"))
                .andExpect(jsonPath("$.originalAmount").value(100.00))
                .andExpect(jsonPath("$.convertedAmount").value(85.00));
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
