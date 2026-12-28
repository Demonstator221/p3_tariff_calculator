package ru.fastdelivery.usecase;

import ru.fastdelivery.domain.common.price.Price;
import ru.fastdelivery.domain.delivery.shipment.Shipment;

/**
 * Расчёт стоимости доставки на основе веса упаковок.
 */
public class WeightPriceCalculator {

    private final WeightPriceProvider weightPriceProvider;

    public WeightPriceCalculator(WeightPriceProvider weightPriceProvider) {
        this.weightPriceProvider = weightPriceProvider;
    }

    /**
     * Стоимость доставки по весу: суммарный вес * стоимость килограмма,
     * но не ниже минимальной стоимости доставки.
     *
     * @param shipment груз
     * @return стоимость доставки по весу
     */
    public Price calculate(Shipment shipment) {
        var weightAllPackagesKg = shipment.weightAllPackages().kilograms();

        return weightPriceProvider
                .costPerKg()
                .multiply(weightAllPackagesKg)
                .max(weightPriceProvider.minimalPrice());
    }
}
