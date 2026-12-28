package ru.fastdelivery.presentation.api.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.math.BigInteger;

/**
 * Упаковка груза в запросе на расчёт стоимости.
 *
 * @param weight вес упаковки в граммах
 * @param length длина упаковки в миллиметрах
 * @param width  ширина упаковки в миллиметрах
 * @param height высота упаковки в миллиметрах
 */
public record CargoPackage(
        @Schema(description = "Вес упаковки, граммы", example = "4564")
        @NotNull
        BigInteger weight,

        @Schema(description = "Длина упаковки, миллиметры", example = "345")
        BigDecimal length,

        @Schema(description = "Ширина упаковки, миллиметры", example = "589")
        BigDecimal width,

        @Schema(description = "Высота упаковки, миллиметры", example = "234")
        BigDecimal height
) {
}
