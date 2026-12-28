package ru.fastdelivery.usecase;

import ru.fastdelivery.domain.common.price.Price;
import ru.fastdelivery.domain.delivery.shipment.Shipment;

/**
 * Расчёт базовой стоимости доставки — наибольшей из стоимости по весу
 * и стоимости по объёму.
 */
public class BasePriceCalculator {

    private final WeightPriceCalculator weightPriceCalculator;
    private final VolumePriceCalculator volumePriceCalculator;

    public BasePriceCalculator(WeightPriceCalculator weightPriceCalculator,
                               VolumePriceCalculator volumePriceCalculator) {
        this.weightPriceCalculator = weightPriceCalculator;
        this.volumePriceCalculator = volumePriceCalculator;
    }

    /**
     * Базовая стоимость доставки груза.
     *
     * @param shipment груз
     * @return наибольшая из стоимостей по весу и по объёму
     */
    public Price calculate(Shipment shipment) {
        var weightPrice = weightPriceCalculator.calculate(shipment);
        var volumePrice = volumePriceCalculator.calculate(shipment);

        return weightPrice.max(volumePrice);
    }
}
