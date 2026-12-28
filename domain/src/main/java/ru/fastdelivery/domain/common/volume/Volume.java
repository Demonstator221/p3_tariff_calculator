package ru.fastdelivery.domain.common.volume;

import java.math.BigDecimal;

/**
 * Объём груза.
 *
 * @param cubicMetres объём в кубических метрах
 */
public record Volume(BigDecimal cubicMetres) implements Comparable<Volume> {

    public Volume {
        if (cubicMetres == null) {
            throw new IllegalArgumentException("Volume must be filled!");
        }
        if (cubicMetres.signum() < 0) {
            throw new IllegalArgumentException("Volume cannot be below Zero!");
        }
    }

    public static Volume zero() {
        return new Volume(BigDecimal.ZERO);
    }

    /**
     * Суммирование объёмов.
     *
     * @param additionalVolume добавляемый объём
     * @return суммарный объём
     */
    public Volume add(Volume additionalVolume) {
        return new Volume(cubicMetres.add(additionalVolume.cubicMetres));
    }

    /**
     * Наибольший из двух объёмов.
     *
     * @param other объём для сравнения
     * @return наибольший объём
     */
    public Volume max(Volume other) {
        return cubicMetres.compareTo(other.cubicMetres) >= 0 ? this : other;
    }

    @Override
    public int compareTo(Volume other) {
        return cubicMetres.compareTo(other.cubicMetres);
    }
}
