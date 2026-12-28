package ru.fastdelivery.usecase;

import java.math.BigDecimal;

/**
 * Параметры расчёта стоимости доставки по расстоянию.
 */
public interface DistancePropertiesProvider {

    /**
     * @return минимальное расстояние, за которое взимается базовая стоимость, километры
     */
    BigDecimal minimalDistanceKilometers();
}
