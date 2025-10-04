package com.project.currencyconvertion.service;

import com.project.currencyconvertion.dto.ConversionRequest;
import com.project.currencyconvertion.dto.ConversionResponse;

public interface CurrencyConversionService {
    
    /**
     * Converts currency from source to target currency
     * 
     * @param request the conversion request containing source currency, target currency, and amount
     * @return the conversion response with converted amount and exchange rate
     */
    ConversionResponse convertCurrency(ConversionRequest request);
}
