package ru.fastdelivery.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.fastdelivery.domain.common.currency.CurrencyFactory;
import ru.fastdelivery.domain.common.currency.CurrencyPropertiesProvider;
import ru.fastdelivery.domain.common.geo.DistanceCalculator;
import ru.fastdelivery.domain.common.geo.GeoPointFactory;
import ru.fastdelivery.domain.common.geo.GeoPropertiesProvider;
import ru.fastdelivery.domain.common.geo.HaversineDistanceCalculator;
import ru.fastdelivery.usecase.BasePriceCalculator;
import ru.fastdelivery.usecase.DistancePriceCalculator;
import ru.fastdelivery.usecase.DistancePropertiesProvider;
import ru.fastdelivery.usecase.TariffCalculateUseCase;
import ru.fastdelivery.usecase.VolumePriceCalculator;
import ru.fastdelivery.usecase.VolumePriceProvider;
import ru.fastdelivery.usecase.WeightPriceCalculator;
import ru.fastdelivery.usecase.WeightPriceProvider;

/**
 * Определение реализаций бинов для всех модулей приложения
 */
@Configuration
public class Beans {

    @Bean
    public CurrencyFactory currencyFactory(CurrencyPropertiesProvider currencyProperties) {
        return new CurrencyFactory(currencyProperties);
    }

    @Bean
    public GeoPointFactory geoPointFactory(GeoPropertiesProvider geoProperties) {
        return new GeoPointFactory(geoProperties);
    }

    @Bean
    public DistanceCalculator distanceCalculator() {
        return new HaversineDistanceCalculator();
    }

    @Bean
    public WeightPriceCalculator weightPriceCalculator(WeightPriceProvider weightPriceProvider) {
        return new WeightPriceCalculator(weightPriceProvider);
    }

    @Bean
    public VolumePriceCalculator volumePriceCalculator(VolumePriceProvider volumePriceProvider) {
        return new VolumePriceCalculator(volumePriceProvider);
    }

    @Bean
    public BasePriceCalculator basePriceCalculator(WeightPriceCalculator weightPriceCalculator,
                                                   VolumePriceCalculator volumePriceCalculator) {
        return new BasePriceCalculator(weightPriceCalculator, volumePriceCalculator);
    }

    @Bean
    public DistancePriceCalculator distancePriceCalculator(
            DistancePropertiesProvider distancePropertiesProvider) {
        return new DistancePriceCalculator(distancePropertiesProvider);
    }

    @Bean
    public TariffCalculateUseCase tariffCalculateUseCase(
            BasePriceCalculator basePriceCalculator,
            DistancePriceCalculator distancePriceCalculator,
            DistanceCalculator distanceCalculator,
            WeightPriceProvider weightPriceProvider) {
        return new TariffCalculateUseCase(basePriceCalculator, distancePriceCalculator,
                distanceCalculator, weightPriceProvider);
    }
}
