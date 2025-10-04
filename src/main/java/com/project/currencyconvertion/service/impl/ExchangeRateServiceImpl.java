package com.project.currencyconvertion.service.impl;

import com.project.currencyconvertion.dto.ExchangeRateResponse;
import com.project.currencyconvertion.exception.CurrencyNotFoundException;
import com.project.currencyconvertion.exception.ExternalApiException;
import com.project.currencyconvertion.service.ExchangeRateService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.math.BigDecimal;
import java.time.Duration;

@Slf4j
@Service
public class ExchangeRateServiceImpl implements ExchangeRateService {

    private final WebClient webClient;
    private final String baseUrl;
    private final Duration timeout;

    public ExchangeRateServiceImpl(
            WebClient.Builder webClientBuilder,
            @Value("${external.api.exchange-rate.base-url}") String baseUrl,
            @Value("${external.api.exchange-rate.timeout}") long timeoutMillis) {
        this.baseUrl = baseUrl;
        this.timeout = Duration.ofMillis(timeoutMillis);
        this.webClient = webClientBuilder
                .baseUrl(baseUrl)
                .build();
    }

    @Override
    public BigDecimal getExchangeRate(String sourceCurrency, String targetCurrency) {
        log.info("Fetching exchange rate from {} to {}", sourceCurrency, targetCurrency);
        
        if (sourceCurrency.equalsIgnoreCase(targetCurrency)) {
            return BigDecimal.ONE;
        }

        try {
            ExchangeRateResponse response = webClient
                    .get()
                    .uri("/{currency}", sourceCurrency.toUpperCase())
                    .retrieve()
                    .bodyToMono(ExchangeRateResponse.class)
                    .timeout(timeout)
                    .onErrorMap(WebClientResponseException.class, this::mapWebClientException)
                    .block();

            if (response == null || response.getRates() == null) {
                throw new ExternalApiException("Invalid response from exchange rate API");
            }

            BigDecimal rate = response.getRates().get(targetCurrency.toUpperCase());
            if (rate == null) {
                throw new CurrencyNotFoundException("Target currency not found: " + targetCurrency);
            }

            log.info("Exchange rate from {} to {}: {}", sourceCurrency, targetCurrency, rate);
            return rate;

        } catch (Exception ex) {
            if (ex instanceof CurrencyNotFoundException || ex instanceof ExternalApiException) {
                throw ex;
            }
            log.error("Error fetching exchange rate: {}", ex.getMessage(), ex);
            throw new ExternalApiException("Failed to fetch exchange rate: " + ex.getMessage(), ex);
        }
    }

    private RuntimeException mapWebClientException(WebClientResponseException ex) {
        log.error("WebClient error: Status {}, Body: {}", ex.getStatusCode(), ex.getResponseBodyAsString());
        
        if (ex.getStatusCode().is4xxClientError()) {
            return new CurrencyNotFoundException("Invalid currency code or currency not supported");
        } else if (ex.getStatusCode().is5xxServerError()) {
            return new ExternalApiException("Exchange rate service is temporarily unavailable");
        } else {
            return new ExternalApiException("Failed to fetch exchange rate: " + ex.getMessage());
        }
    }
}
