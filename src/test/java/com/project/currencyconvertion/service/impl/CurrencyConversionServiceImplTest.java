package com.project.currencyconvertion.service.impl;

import com.project.currencyconvertion.dto.ConversionRequest;
import com.project.currencyconvertion.dto.ConversionResponse;
import com.project.currencyconvertion.service.ExchangeRateService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CurrencyConversionServiceImplTest {

    @Mock
    private ExchangeRateService exchangeRateService;

    @InjectMocks
    private CurrencyConversionServiceImpl currencyConversionService;

    private ConversionRequest conversionRequest;

    @BeforeEach
    void setUp() {
        conversionRequest = new ConversionRequest("USD", "EUR", new BigDecimal("100.00"));
    }

    @Test
    void convertCurrency_ShouldReturnCorrectConversion_WhenValidRequest() {
        // Given
        BigDecimal exchangeRate = new BigDecimal("0.85");
        BigDecimal expectedAmount = new BigDecimal("85.00");
        
        when(exchangeRateService.getExchangeRate("USD", "EUR"))
                .thenReturn(exchangeRate);

        // When
        ConversionResponse response = currencyConversionService.convertCurrency(conversionRequest);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getSourceCurrency()).isEqualTo("USD");
        assertThat(response.getTargetCurrency()).isEqualTo("EUR");
        assertThat(response.getOriginalAmount()).isEqualTo(new BigDecimal("100.00"));
        assertThat(response.getConvertedAmount()).isEqualTo(expectedAmount);
        assertThat(response.getExchangeRate()).isEqualTo(exchangeRate);
        assertThat(response.getTimestamp()).isNotNull();
    }

    @Test
    void convertCurrency_ShouldHandleDecimalPrecision_WhenConvertingWithPreciseRate() {
        // Given
        BigDecimal exchangeRate = new BigDecimal("0.856789");
        BigDecimal expectedAmount = new BigDecimal("85.68"); // Rounded to 2 decimal places
        
        when(exchangeRateService.getExchangeRate("USD", "EUR"))
                .thenReturn(exchangeRate);

        // When
        ConversionResponse response = currencyConversionService.convertCurrency(conversionRequest);

        // Then
        assertThat(response.getConvertedAmount()).isEqualTo(expectedAmount);
        assertThat(response.getConvertedAmount().scale()).isEqualTo(2);
    }

    @Test
    void convertCurrency_ShouldConvertCurrencyToUpperCase_WhenLowerCaseProvided() {
        // Given
        ConversionRequest lowerCaseRequest = new ConversionRequest("usd", "eur", new BigDecimal("100.00"));
        BigDecimal exchangeRate = new BigDecimal("0.85");
        
        when(exchangeRateService.getExchangeRate("usd", "eur"))
                .thenReturn(exchangeRate);

        // When
        ConversionResponse response = currencyConversionService.convertCurrency(lowerCaseRequest);

        // Then
        assertThat(response.getSourceCurrency()).isEqualTo("USD");
        assertThat(response.getTargetCurrency()).isEqualTo("EUR");
    }
}
