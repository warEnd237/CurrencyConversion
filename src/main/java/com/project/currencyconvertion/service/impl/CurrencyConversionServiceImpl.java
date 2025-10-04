package com.project.currencyconvertion.service.impl;

import com.project.currencyconvertion.dto.ConversionRequest;
import com.project.currencyconvertion.dto.ConversionResponse;
import com.project.currencyconvertion.service.CurrencyConversionService;
import com.project.currencyconvertion.service.ExchangeRateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class CurrencyConversionServiceImpl implements CurrencyConversionService {

    private final ExchangeRateService exchangeRateService;

    @Override
    public ConversionResponse convertCurrency(ConversionRequest request) {
        log.info("Converting {} {} to {}", 
                request.getAmount(), request.getSourceCurrency(), request.getTargetCurrency());

        BigDecimal exchangeRate = exchangeRateService.getExchangeRate(
                request.getSourceCurrency(), 
                request.getTargetCurrency()
        );

        BigDecimal convertedAmount = request.getAmount()
                .multiply(exchangeRate)
                .setScale(2, RoundingMode.HALF_UP);

        ConversionResponse response = new ConversionResponse(
                request.getSourceCurrency().toUpperCase(),
                request.getTargetCurrency().toUpperCase(),
                request.getAmount(),
                convertedAmount,
                exchangeRate,
                LocalDateTime.now()
        );

        log.info("Conversion completed: {} {} = {} {}", 
                request.getAmount(), request.getSourceCurrency(),
                convertedAmount, request.getTargetCurrency());

        return response;
    }
}
