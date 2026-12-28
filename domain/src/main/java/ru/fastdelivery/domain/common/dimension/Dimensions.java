package ru.fastdelivery.domain.common.dimension;

import ru.fastdelivery.domain.common.volume.Volume;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Габариты упаковки: длина, ширина и высота.
 *
 * @param length длина упаковки
 * @param width  ширина упаковки
 * @param height высота упаковки
 */
public record Dimensions(Dimension length, Dimension width, Dimension height) {

    private static final BigDecimal CUBIC_MILLIMETRES_IN_CUBIC_METRE =
            BigDecimal.valueOf(1_000_000_000L);

    private static final int VOLUME_SCALE = 4;

    public Dimensions {
        if (length == null || width == null || height == null) {
            throw new IllegalArgumentException("Package dimensions must be filled!");
        }
    }

    /**
     * Нулевые габариты — упаковка без объёма.
     *
     * @return габариты 0 x 0 x 0 мм
     */
    public static Dimensions zero() {
        return new Dimensions(Dimension.zero(), Dimension.zero(), Dimension.zero());
    }

    /**
     * Габариты, приведённые к шагу округления 50 мм.
     *
     * @return нормализованные габариты
     */
    public Dimensions normalized() {
        return new Dimensions(length.normalized(), width.normalized(), height.normalized());
    }

    /**
     * Объём упаковки в кубических метрах с точностью до четвёртого знака.
     *
     * @return объём упаковки
     */
    public Volume volume() {
        var normalizedDimensions = normalized();
        var cubicMillimetres = normalizedDimensions.length().millimetres()
                .multiply(normalizedDimensions.width().millimetres())
                .multiply(normalizedDimensions.height().millimetres());
        var cubicMetres = cubicMillimetres.divide(
                CUBIC_MILLIMETRES_IN_CUBIC_METRE, VOLUME_SCALE, RoundingMode.HALF_UP);
        return new Volume(cubicMetres);
    }
}
