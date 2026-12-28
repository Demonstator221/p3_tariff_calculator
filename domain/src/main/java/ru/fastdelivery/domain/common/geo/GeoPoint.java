package ru.fastdelivery.domain.common.geo;

import java.math.BigDecimal;

/**
 * Географическая точка пункта отправления или назначения.
 *
 * @param latitude  широта точки
 * @param longitude долгота точки
 */
public record GeoPoint(BigDecimal latitude, BigDecimal longitude) {

    public GeoPoint {
        if (latitude == null || longitude == null) {
            throw new IllegalArgumentException("Latitude and longitude must be filled!");
        }
    }
}
