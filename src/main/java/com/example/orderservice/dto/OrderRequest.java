package com.example.orderservice.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Жаңа тапсырыс құруға арналған DTO.
 */
@Schema(description = "Жаңа тапсырыс туралы мәліметтер")
public record OrderRequest(
        @Schema(description = "Клиенттің аты", example = "Alex")
        @NotBlank String customer,
        @Schema(description = "Тауар атауы", example = "Laptop")
        @NotBlank String item,
        @Schema(description = "Тауар саны", example = "5")
        @Min(1) int quantity
) {}