package com.project.currencyconvertion.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class ExchangeRateServiceImplTest {

    private ExchangeRateServiceImpl exchangeRateService;

    @BeforeEach
    void setUp() {
        exchangeRateService = new ExchangeRateServiceImpl(
                WebClient.builder(),
                "https://api.exchangerate-api.com/v4/latest",
                5000L
        );
    }

    @Test
    void getExchangeRate_ShouldReturnOne_WhenSameCurrency() {
        // When
        BigDecimal rate = exchangeRateService.getExchangeRate("USD", "USD");

        // Then
        assertThat(rate).isEqualTo(BigDecimal.ONE);
    }

    @Test
    void getExchangeRate_ShouldHandleCaseInsensitivity_WhenSameCurrency() {
        // When
        BigDecimal rate = exchangeRateService.getExchangeRate("usd", "USD");

        // Then
        assertThat(rate).isEqualTo(BigDecimal.ONE);
    }
}
