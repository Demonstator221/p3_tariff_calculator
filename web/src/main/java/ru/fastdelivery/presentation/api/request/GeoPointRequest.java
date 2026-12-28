package ru.fastdelivery.presentation.api.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * Координаты пункта отправления или назначения.
 *
 * @param latitude  широта пункта
 * @param longitude долгота пункта
 */
public record GeoPointRequest(
        @Schema(description = "Широта пункта", example = "55.446008")
        @NotNull
        BigDecimal latitude,

        @Schema(description = "Долгота пункта", example = "65.339151")
        @NotNull
        BigDecimal longitude
) {
}
