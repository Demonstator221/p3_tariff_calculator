package ru.fastdelivery.domain.delivery.pack;

import ru.fastdelivery.domain.common.dimension.Dimensions;
import ru.fastdelivery.domain.common.volume.Volume;
import ru.fastdelivery.domain.common.weight.Weight;

import java.math.BigInteger;

/**
 * Упаковка груза
 *
 * @param weight     вес товаров в упаковке
 * @param dimensions габариты упаковки
 */
public record Pack(Weight weight, Dimensions dimensions) {

    private static final Weight MAX_WEIGHT = new Weight(BigInteger.valueOf(150_000));

    public Pack {
        if (weight == null) {
            throw new IllegalArgumentException("Package weight must be filled!");
        }
        if (weight.greaterThan(MAX_WEIGHT)) {
            throw new IllegalArgumentException("Package can't be more than " + MAX_WEIGHT);
        }
        if (dimensions == null) {
            throw new IllegalArgumentException("Package dimensions must be filled!");
        }
    }

    /**
     * Упаковка без габаритов — нулевой объём.
     *
     * @param weight вес упаковки
     */
    public Pack(Weight weight) {
        this(weight, Dimensions.zero());
    }

    /**
     * Объём упаковки.
     *
     * @return объём упаковки в кубических метрах
     */
    public Volume volume() {
        return dimensions.volume();
    }
}
