package ru.fastdelivery.usecase;

import ru.fastdelivery.domain.common.price.Price;
import ru.fastdelivery.domain.delivery.shipment.Shipment;

/**
 * Расчёт стоимости доставки на основе объёма упаковок.
 */
public class VolumePriceCalculator {

    private final VolumePriceProvider volumePriceProvider;

    public VolumePriceCalculator(VolumePriceProvider volumePriceProvider) {
        this.volumePriceProvider = volumePriceProvider;
    }

    /**
     * Стоимость доставки по объёму: объём всех упаковок * стоимость кубического метра.
     *
     * @param shipment груз
     * @return стоимость доставки по объёму
     */
    public Price calculate(Shipment shipment) {
        var volumeAllPackages = shipment.volumeAllPackages().cubicMetres();

        return volumePriceProvider.costPerCubicMeter().multiply(volumeAllPackages);
    }
}
