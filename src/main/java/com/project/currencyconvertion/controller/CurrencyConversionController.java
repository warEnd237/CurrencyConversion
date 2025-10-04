package com.project.currencyconvertion.controller;

import com.project.currencyconvertion.dto.ConversionRequest;
import com.project.currencyconvertion.dto.ConversionResponse;
import com.project.currencyconvertion.exception.GlobalExceptionHandler;
import com.project.currencyconvertion.service.CurrencyConversionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/currency")
@RequiredArgsConstructor
@Tag(name = "Currency Conversion", description = "API for currency conversion operations")
public class CurrencyConversionController {

    private final CurrencyConversionService currencyConversionService;

    @PostMapping("/convert")
    @Operation(
            summary = "Convert currency",
            description = "Converts an amount from one currency to another using real-time exchange rates"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Currency conversion successful",
                    content = @Content(schema = @Schema(implementation = ConversionResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid input parameters",
                    content = @Content(schema = @Schema(implementation = GlobalExceptionHandler.ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Currency not found",
                    content = @Content(schema = @Schema(implementation = GlobalExceptionHandler.ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "503",
                    description = "External service unavailable",
                    content = @Content(schema = @Schema(implementation = GlobalExceptionHandler.ErrorResponse.class))
            )
    })
    public ResponseEntity<ConversionResponse> convertCurrency(@Valid @RequestBody ConversionRequest request) {
        log.info("Received conversion request: {}", request);
        ConversionResponse response = currencyConversionService.convertCurrency(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/convert")
    @Operation(
            summary = "Convert currency via query parameters",
            description = "Converts an amount from one currency to another using query parameters"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Currency conversion successful",
                    content = @Content(schema = @Schema(implementation = ConversionResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid input parameters",
                    content = @Content(schema = @Schema(implementation = GlobalExceptionHandler.ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Currency not found",
                    content = @Content(schema = @Schema(implementation = GlobalExceptionHandler.ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "503",
                    description = "External service unavailable",
                    content = @Content(schema = @Schema(implementation = GlobalExceptionHandler.ErrorResponse.class))
            )
    })
    public ResponseEntity<ConversionResponse> convertCurrencyByParams(
            @RequestParam @Schema(description = "Source currency code", example = "USD") String from,
            @RequestParam @Schema(description = "Target currency code", example = "EUR") String to,
            @RequestParam @Schema(description = "Amount to convert", example = "100.50") String amount) {
        
        ConversionRequest request = new ConversionRequest(from, to, new java.math.BigDecimal(amount));
        log.info("Received conversion request via params: {}", request);
        ConversionResponse response = currencyConversionService.convertCurrency(request);
        return ResponseEntity.ok(response);
    }
}
