package ru.fastdelivery.usecase;

import ru.fastdelivery.domain.common.price.Price;

/**
 * Стоимость доставки за объём груза.
 */
public interface VolumePriceProvider {

    /**
     * @return стоимость доставки одного кубического метра груза
     */
    Price costPerCubicMeter();
}
