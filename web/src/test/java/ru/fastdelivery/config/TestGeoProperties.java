package ru.fastdelivery.config;

import ru.fastdelivery.domain.common.geo.GeoPropertiesProvider;

import java.math.BigDecimal;

/**
 * Допустимые границы координат для тестового контекста приложения.
 */
public class TestGeoProperties implements GeoPropertiesProvider {

    @Override
    public BigDecimal minLatitude() {
        return BigDecimal.valueOf(45);
    }

    @Override
    public BigDecimal maxLatitude() {
        return BigDecimal.valueOf(65);
    }

    @Override
    public BigDecimal minLongitude() {
        return BigDecimal.valueOf(30);
    }

    @Override
    public BigDecimal maxLongitude() {
        return BigDecimal.valueOf(96);
    }
}
