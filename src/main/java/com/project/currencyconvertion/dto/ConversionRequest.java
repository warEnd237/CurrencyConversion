package com.project.currencyconvertion.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Currency conversion request")
public class ConversionRequest {

    @NotBlank(message = "Source currency is required")
    @Size(min = 3, max = 3, message = "Currency code must be exactly 3 characters")
    @Schema(description = "Source currency code (ISO 4217)", example = "USD", required = true)
    private String sourceCurrency;

    @NotBlank(message = "Target currency is required")
    @Size(min = 3, max = 3, message = "Currency code must be exactly 3 characters")
    @Schema(description = "Target currency code (ISO 4217)", example = "EUR", required = true)
    private String targetCurrency;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    @Schema(description = "Amount to convert", example = "100.50", required = true)
    private BigDecimal amount;
}
