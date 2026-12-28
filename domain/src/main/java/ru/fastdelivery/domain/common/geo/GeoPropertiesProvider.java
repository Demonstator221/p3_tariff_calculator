package ru.fastdelivery.domain.common.geo;

import java.math.BigDecimal;

/**
 * Допустимые границы координат пунктов, взятые из конфигурации приложения.
 */
public interface GeoPropertiesProvider {

    /**
     * @return минимально допустимая широта
     */
    BigDecimal minLatitude();

    /**
     * @return максимально допустимая широта
     */
    BigDecimal maxLatitude();

    /**
     * @return минимально допустимая долгота
     */
    BigDecimal minLongitude();

    /**
     * @return максимально допустимая долгота
     */
    BigDecimal maxLongitude();
}
