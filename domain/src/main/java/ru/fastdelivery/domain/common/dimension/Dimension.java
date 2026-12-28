package ru.fastdelivery.domain.common.dimension;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Линейный размер упаковки в миллиметрах.
 *
 * @param millimetres размер в миллиметрах
 */
public record Dimension(BigDecimal millimetres) implements Comparable<Dimension> {

    public static final BigDecimal MAX_MILLIMETRES = BigDecimal.valueOf(1_500);

    private static final BigDecimal ROUNDING_STEP = BigDecimal.valueOf(50);

    public Dimension {
        if (millimetres == null) {
            throw new IllegalArgumentException("Dimension must be filled!");
        }
        if (millimetres.signum() < 0) {
            throw new IllegalArgumentException("Dimension cannot be below Zero!");
        }
        if (millimetres.compareTo(MAX_MILLIMETRES) > 0) {
            throw new IllegalArgumentException(
                    "Dimension cannot be more than " + MAX_MILLIMETRES + " mm!");
        }
    }

    public static Dimension zero() {
        return new Dimension(BigDecimal.ZERO);
    }

    /**
     * Размер, округлённый вверх до кратного 50 мм — нормализованное значение
     * для расчёта объёма упаковки.
     *
     * @return нормализованный размер
     */
    public Dimension normalized() {
        var steps = millimetres.divide(ROUNDING_STEP, 0, RoundingMode.CEILING);
        return new Dimension(steps.multiply(ROUNDING_STEP));
    }

    @Override
    public int compareTo(Dimension other) {
        return millimetres.compareTo(other.millimetres);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        return millimetres.compareTo(((Dimension) o).millimetres) == 0;
    }

    @Override
    public int hashCode() {
        return millimetres.stripTrailingZeros().hashCode();
    }
}
