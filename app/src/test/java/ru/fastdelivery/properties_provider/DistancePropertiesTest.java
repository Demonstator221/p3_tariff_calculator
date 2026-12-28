package ru.fastdelivery.properties_provider;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.fastdelivery.properties.provider.DistanceProperties;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class DistancePropertiesTest {

    @Test
    @DisplayName("Минимальное расстояние из конфига -> получено значение")
    void whenGetMinimalDistance_thenValueFromConfig() {
        var properties = new DistanceProperties();
        properties.setMinimalKilometers(BigDecimal.valueOf(450));

        assertThat(properties.minimalDistanceKilometers())
                .isEqualByComparingTo(BigDecimal.valueOf(450));
    }
}
