package ru.fastdelivery.properties_provider;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.fastdelivery.properties.provider.GeoProperties;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class GeoPropertiesTest {

    GeoProperties properties;

    @BeforeEach
    void init() {
        var latitude = new GeoProperties.Range();
        latitude.setMin(BigDecimal.valueOf(45));
        latitude.setMax(BigDecimal.valueOf(65));

        var longitude = new GeoProperties.Range();
        longitude.setMin(BigDecimal.valueOf(30));
        longitude.setMax(BigDecimal.valueOf(96));

        properties = new GeoProperties();
        properties.setLatitude(latitude);
        properties.setLongitude(longitude);
    }

    @Test
    @DisplayName("Границы широты из конфига -> получены значения")
    void whenGetLatitudeBounds_thenValuesFromConfig() {
        assertThat(properties.minLatitude()).isEqualByComparingTo(BigDecimal.valueOf(45));
        assertThat(properties.maxLatitude()).isEqualByComparingTo(BigDecimal.valueOf(65));
    }

    @Test
    @DisplayName("Границы долготы из конфига -> получены значения")
    void whenGetLongitudeBounds_thenValuesFromConfig() {
        assertThat(properties.minLongitude()).isEqualByComparingTo(BigDecimal.valueOf(30));
        assertThat(properties.maxLongitude()).isEqualByComparingTo(BigDecimal.valueOf(96));
    }
}
