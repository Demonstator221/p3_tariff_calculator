package ru.fastdelivery.usecase;

import ru.fastdelivery.domain.common.geo.Distance;
import ru.fastdelivery.domain.common.price.Price;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Расчёт стоимости доставки с учётом расстояния между пунктами.
 */
public class DistancePriceCalculator {

    private static final int DISTANCE_RATIO_SCALE = 10;

    private final DistancePropertiesProvider distancePropertiesProvider;

    public DistancePriceCalculator(DistancePropertiesProvider distancePropertiesProvider) {
        this.distancePropertiesProvider = distancePropertiesProvider;
    }

    /**
     * Стоимость доставки: базовая стоимость за каждые минимальные 450 км пути,
     * но не менее чем за минимальное тарифицируемое расстояние.
     *
     * @param basePrice базовая стоимость доставки (по весу и объёму)
     * @param distance  расстояние между пунктами отправления и назначения
     * @return стоимость доставки, округлённая до копейки в большую сторону
     */
    public Price calculate(Price basePrice, Distance distance) {
        var minimalDistance = configuredMinimalDistance();
        var billedDistance = distance.kilometers().max(minimalDistance);
        var distanceRatio = billedDistance.divide(
                minimalDistance, DISTANCE_RATIO_SCALE, RoundingMode.HALF_UP);

        return basePrice.multiply(distanceRatio).roundUpToKopeck();
    }

    private BigDecimal configuredMinimalDistance() {
        var minimalDistance = distancePropertiesProvider.minimalDistanceKilometers();
        if (minimalDistance == null || minimalDistance.signum() <= 0) {
            throw new IllegalStateException("Minimal distance must be greater than zero!");
        }
        return minimalDistance;
    }
}
