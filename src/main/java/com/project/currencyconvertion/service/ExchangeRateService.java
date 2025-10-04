package com.project.currencyconvertion.service;

import java.math.BigDecimal;

public interface ExchangeRateService {
    
    /**
     * Gets the exchange rate from source currency to target currency
     * 
     * @param sourceCurrency the source currency code
     * @param targetCurrency the target currency code
     * @return the exchange rate
     */
    BigDecimal getExchangeRate(String sourceCurrency, String targetCurrency);
}
