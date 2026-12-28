package ru.fastdelivery.properties.provider;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import ru.fastdelivery.domain.common.geo.GeoPropertiesProvider;

import java.math.BigDecimal;

/**
 * Допустимые границы координат пунктов отправления и назначения из конфига
 */
@ConfigurationProperties("geo")
@Getter
@Setter
public class GeoProperties implements GeoPropertiesProvider {

    private Range latitude = new Range();
    private Range longitude = new Range();

    @Override
    public BigDecimal minLatitude() {
        return latitude.getMin();
    }

    @Override
    public BigDecimal maxLatitude() {
        return latitude.getMax();
    }

    @Override
    public BigDecimal minLongitude() {
        return longitude.getMin();
    }

    @Override
    public BigDecimal maxLongitude() {
        return longitude.getMax();
    }

    /**
     * Границы значения координаты
     */
    @Getter
    @Setter
    public static class Range {
        private BigDecimal min;
        private BigDecimal max;
    }
}
