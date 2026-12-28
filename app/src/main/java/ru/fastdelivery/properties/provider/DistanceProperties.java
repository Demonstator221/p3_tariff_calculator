package ru.fastdelivery.properties.provider;

import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import ru.fastdelivery.usecase.DistancePropertiesProvider;

import java.math.BigDecimal;

/**
 * Настройки расчёта стоимости доставки по расстоянию из конфига
 */
@ConfigurationProperties("distance")
@Setter
public class DistanceProperties implements DistancePropertiesProvider {

    private BigDecimal minimalKilometers;

    @Override
    public BigDecimal minimalDistanceKilometers() {
        return minimalKilometers;
    }
}
