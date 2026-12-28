package ru.fastdelivery.usecase;

import lombok.extern.slf4j.Slf4j;
import ru.fastdelivery.domain.common.geo.DistanceCalculator;
import ru.fastdelivery.domain.common.price.Price;
import ru.fastdelivery.domain.delivery.route.Route;
import ru.fastdelivery.domain.delivery.shipment.Shipment;

/**
 * Расчёт стоимости доставки груза с учётом веса, объёма и расстояния.
 */
@Slf4j
public class TariffCalculateUseCase {

    private final BasePriceCalculator basePriceCalculator;
    private final DistancePriceCalculator distancePriceCalculator;
    private final DistanceCalculator distanceCalculator;
    private final WeightPriceProvider weightPriceProvider;

    public TariffCalculateUseCase(BasePriceCalculator basePriceCalculator,
                                  DistancePriceCalculator distancePriceCalculator,
                                  DistanceCalculator distanceCalculator,
                                  WeightPriceProvider weightPriceProvider) {
        this.basePriceCalculator = basePriceCalculator;
        this.distancePriceCalculator = distancePriceCalculator;
        this.distanceCalculator = distanceCalculator;
        this.weightPriceProvider = weightPriceProvider;
    }

    /**
     * Стоимость доставки груза по маршруту.
     *
     * @param shipment груз
     * @param route    маршрут доставки
     * @return стоимость доставки
     */
    public Price calc(Shipment shipment, Route route) {
        var basePrice = basePriceCalculator.calculate(shipment);
        var distance = route.distance(distanceCalculator);
        var totalPrice = distancePriceCalculator.calculate(basePrice, distance);

        log.info("Расчёт стоимости доставки: базовая стоимость {} {}, расстояние {} км,"
                        + " итоговая стоимость {} {}",
                basePrice.amount(), basePrice.currency().getCode(),
                distance.kilometers(),
                totalPrice.amount(), totalPrice.currency().getCode());

        return totalPrice;
    }

    public Price minimalPrice() {
        return weightPriceProvider.minimalPrice();
    }
}
