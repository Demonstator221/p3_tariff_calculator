package ru.fastdelivery.domain.delivery.route;

import ru.fastdelivery.domain.common.geo.Distance;
import ru.fastdelivery.domain.common.geo.DistanceCalculator;
import ru.fastdelivery.domain.common.geo.GeoPoint;

/**
 * Маршрут доставки между пунктом отправления и пунктом назначения.
 *
 * @param departure   пункт отправления
 * @param destination пункт назначения
 */
public record Route(GeoPoint departure, GeoPoint destination) {

    public Route {
        if (departure == null || destination == null) {
            throw new IllegalArgumentException("Departure and destination must be filled!");
        }
    }

    /**
     * Расстояние маршрута.
     *
     * @param distanceCalculator калькулятор расстояния
     * @return расстояние между пунктами маршрута
     */
    public Distance distance(DistanceCalculator distanceCalculator) {
        return distanceCalculator.calculate(departure, destination);
    }
}
