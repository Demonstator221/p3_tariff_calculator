package ru.fastdelivery.config;

import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import ru.fastdelivery.domain.common.geo.GeoPointFactory;
import ru.fastdelivery.domain.common.geo.GeoPropertiesProvider;

@ComponentScan(basePackages = { "ru.fastdelivery" })
@EnableAutoConfiguration
public class Config {

    @Bean
    public GeoPropertiesProvider geoPropertiesProvider() {
        return new TestGeoProperties();
    }

    @Bean
    public GeoPointFactory geoPointFactory(GeoPropertiesProvider geoPropertiesProvider) {
        return new GeoPointFactory(geoPropertiesProvider);
    }
}
