package com.project.currencyconvertion.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Currency conversion response")
public class ConversionResponse {

    @Schema(description = "Source currency code", example = "USD")
    private String sourceCurrency;

    @Schema(description = "Target currency code", example = "EUR")
    private String targetCurrency;

    @Schema(description = "Original amount", example = "100.50")
    private BigDecimal originalAmount;

    @Schema(description = "Converted amount", example = "85.42")
    private BigDecimal convertedAmount;

    @Schema(description = "Exchange rate used for conversion", example = "0.85")
    private BigDecimal exchangeRate;

    @Schema(description = "Timestamp of the conversion", example = "2023-10-15T14:30:00")
    private LocalDateTime timestamp;
}
