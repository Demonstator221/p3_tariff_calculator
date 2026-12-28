package ru.fastdelivery.domain.common.geo;

/**
 * Расчёт расстояния между двумя географическими точками.
 */
public interface DistanceCalculator {

    /**
     * Расчёт прямого расстояния между точками.
     *
     * @param from пункт отправления
     * @param to   пункт назначения
     * @return расстояние между точками
     */
    Distance calculate(GeoPoint from, GeoPoint to);
}
