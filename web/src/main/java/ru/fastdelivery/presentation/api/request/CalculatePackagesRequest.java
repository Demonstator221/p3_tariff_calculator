package ru.fastdelivery.presentation.api.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * Запрос на расчёт стоимости доставки груза.
 *
 * @param packages     список упаковок отправления
 * @param currencyCode трёхбуквенный код валюты
 * @param departure    координаты пункта отправления
 * @param destination  координаты пункта назначения
 */
@Schema(description = "Данные для расчета стоимости доставки")
public record CalculatePackagesRequest(
        @Schema(description = "Список упаковок отправления",
                example = "[{\"weight\": 4564, \"length\": 345, \"width\": 589, \"height\": 234}]")
        @NotNull
        @NotEmpty
        List<@NotNull @Valid CargoPackage> packages,

        @Schema(description = "Трехбуквенный код валюты", example = "RUB")
        @NotNull
        String currencyCode,

        @Schema(description = "Координаты пункта отправления")
        @NotNull
        @Valid
        GeoPointRequest departure,

        @Schema(description = "Координаты пункта назначения")
        @NotNull
        @Valid
        GeoPointRequest destination
) {
}
