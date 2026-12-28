package ru.fastdelivery.domain.common.geo;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Расчёт расстояния по формуле гаверсинусов с модификацией для антиподов
 * (центральный угол вычисляется через арктангенс, а значение гаверсинуса
 * ограничивается диапазоном [0, 1]).
 */
public class HaversineDistanceCalculator implements DistanceCalculator {

    private static final double EARTH_RADIUS_KILOMETERS = 6371.2;

    private static final int KILOMETERS_SCALE = 6;

    @Override
    public Distance calculate(GeoPoint from, GeoPoint to) {
        var latitudeFrom = Math.toRadians(from.latitude().doubleValue());
        var latitudeTo = Math.toRadians(to.latitude().doubleValue());
        var deltaLatitude = latitudeTo - latitudeFrom;
        var deltaLongitude = Math.toRadians(
                to.longitude().doubleValue() - from.longitude().doubleValue());

        var haversine = haversineOfHalfAngle(deltaLatitude)
                + Math.cos(latitudeFrom) * Math.cos(latitudeTo)
                * haversineOfHalfAngle(deltaLongitude);
        var clampedHaversine = clampToUnit(haversine);
        var centralAngle = 2 * Math.atan2(
                Math.sqrt(clampedHaversine), Math.sqrt(1 - clampedHaversine));

        var kilometers = EARTH_RADIUS_KILOMETERS * centralAngle;
        return new Distance(BigDecimal.valueOf(kilometers)
                .setScale(KILOMETERS_SCALE, RoundingMode.HALF_UP));
    }

    private static double haversineOfHalfAngle(double radians) {
        var halfSin = Math.sin(radians / 2);
        return halfSin * halfSin;
    }

    private static double clampToUnit(double value) {
        return Math.min(1.0, Math.max(0.0, value));
    }
}
