package ru.fastdelivery.domain.common.geo;

import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;

/**
 * Создание географической точки с проверками допустимых значений.
 */
@RequiredArgsConstructor
public class GeoPointFactory {

    private final GeoPropertiesProvider propertiesProvider;

    /**
     * Создание точки с координатами в допустимых границах.
     *
     * @param latitude  широта
     * @param longitude долгота
     * @return географическая точка
     */
    public GeoPoint create(BigDecimal latitude, BigDecimal longitude) {
        validateNotEmpty(latitude, longitude);
        validateLatitude(latitude);
        validateLongitude(longitude);

        return new GeoPoint(latitude, longitude);
    }

    private void validateNotEmpty(BigDecimal latitude, BigDecimal longitude) {
        if (latitude == null || longitude == null) {
            throw new IllegalArgumentException("Latitude and longitude must be filled!");
        }
    }

    private void validateLatitude(BigDecimal latitude) {
        if (isOutOfRange(latitude, propertiesProvider.minLatitude(),
                propertiesProvider.maxLatitude())) {
            throw new IllegalArgumentException("Latitude is out of available range!");
        }
    }

    private void validateLongitude(BigDecimal longitude) {
        if (isOutOfRange(longitude, propertiesProvider.minLongitude(),
                propertiesProvider.maxLongitude())) {
            throw new IllegalArgumentException("Longitude is out of available range!");
        }
    }

    private boolean isOutOfRange(BigDecimal value, BigDecimal min, BigDecimal max) {
        return value.compareTo(min) < 0 || value.compareTo(max) > 0;
    }
}
