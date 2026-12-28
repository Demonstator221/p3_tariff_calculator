package ru.fastdelivery.domain.common.geo;

import java.math.BigDecimal;

/**
 * Расстояние между пунктами отправления и назначения.
 *
 * @param kilometers расстояние в километрах
 */
public record Distance(BigDecimal kilometers) implements Comparable<Distance> {

    public Distance {
        if (kilometers == null) {
            throw new IllegalArgumentException("Distance must be filled!");
        }
        if (kilometers.signum() < 0) {
            throw new IllegalArgumentException("Distance cannot be below Zero!");
        }
    }

    public static Distance zero() {
        return new Distance(BigDecimal.ZERO);
    }

    @Override
    public int compareTo(Distance other) {
        return kilometers.compareTo(other.kilometers);
    }
}
