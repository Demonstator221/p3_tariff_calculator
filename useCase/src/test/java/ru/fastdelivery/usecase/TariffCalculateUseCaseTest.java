package ru.fastdelivery.usecase;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.fastdelivery.domain.common.currency.Currency;
import ru.fastdelivery.domain.common.currency.CurrencyFactory;
import ru.fastdelivery.domain.common.dimension.Dimension;
import ru.fastdelivery.domain.common.dimension.Dimensions;
import ru.fastdelivery.domain.common.geo.Distance;
import ru.fastdelivery.domain.common.geo.DistanceCalculator;
import ru.fastdelivery.domain.common.geo.GeoPoint;
import ru.fastdelivery.domain.common.price.Price;
import ru.fastdelivery.domain.common.weight.Weight;
import ru.fastdelivery.domain.delivery.pack.Pack;
import ru.fastdelivery.domain.delivery.route.Route;
import ru.fastdelivery.domain.delivery.shipment.Shipment;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TariffCalculateUseCaseTest {

    final WeightPriceProvider weightPriceProvider = mock(WeightPriceProvider.class);
    final VolumePriceProvider volumePriceProvider = mock(VolumePriceProvider.class);
    final DistancePropertiesProvider distancePropertiesProvider =
            mock(DistancePropertiesProvider.class);
    final DistanceCalculator distanceCalculator = mock(DistanceCalculator.class);

    final Currency currency = new CurrencyFactory(code -> true).create("RUB");

    final TariffCalculateUseCase tariffCalculateUseCase = new TariffCalculateUseCase(
            new BasePriceCalculator(
                    new WeightPriceCalculator(weightPriceProvider),
                    new VolumePriceCalculator(volumePriceProvider)),
            new DistancePriceCalculator(distancePropertiesProvider),
            distanceCalculator,
            weightPriceProvider);

    final Dimensions dimensions = new Dimensions(
            new Dimension(BigDecimal.valueOf(345)),
            new Dimension(BigDecimal.valueOf(589)),
            new Dimension(BigDecimal.valueOf(234)));

    final Route route = new Route(
            new GeoPoint(new BigDecimal("55.446008"), new BigDecimal("65.339151")),
            new GeoPoint(new BigDecimal("55.7558"), new BigDecimal("37.6173")));

    @BeforeEach
    void init() {
        when(weightPriceProvider.costPerKg())
                .thenReturn(new Price(BigDecimal.valueOf(100), currency));
        when(weightPriceProvider.minimalPrice())
                .thenReturn(new Price(BigDecimal.valueOf(350), currency));
        when(volumePriceProvider.costPerCubicMeter())
                .thenReturn(new Price(BigDecimal.valueOf(1_000), currency));
        when(distancePropertiesProvider.minimalDistanceKilometers())
                .thenReturn(BigDecimal.valueOf(450));
    }

    private void givenDistance(int kilometers) {
        when(distanceCalculator.calculate(any(), any()))
                .thenReturn(new Distance(BigDecimal.valueOf(kilometers)));
    }

    private Shipment shipment(int weightGrams) {
        return new Shipment(List.of(new Pack(new Weight(BigInteger.valueOf(weightGrams)),
                dimensions)), currency);
    }

    @Test
    @DisplayName("Расчёт стоимости с учётом веса, объёма и расстояния -> успешно")
    void whenCalculatePrice_thenSuccess() {
        givenDistance(500);

        var actual = tariffCalculateUseCase.calc(shipment(4_564), route);

        assertThat(actual.amount()).isEqualByComparingTo(new BigDecimal("507.12"));
        assertThat(actual.currency()).isEqualTo(currency);
    }

    @Test
    @DisplayName("Стоимость по объёму больше стоимости по весу -> используется объём")
    void whenVolumePriceGreater_thenUseVolumePrice() {
        when(volumePriceProvider.costPerCubicMeter())
                .thenReturn(new Price(BigDecimal.valueOf(20_000), currency));
        givenDistance(900);

        var actual = tariffCalculateUseCase.calc(shipment(100), route);

        assertThat(actual.amount()).isEqualByComparingTo(new BigDecimal("2100.00"));
    }

    @Test
    @DisplayName("Расстояние меньше минимального -> базовая стоимость")
    void whenDistanceLessThanMinimal_thenBasePrice() {
        givenDistance(100);

        var actual = tariffCalculateUseCase.calc(shipment(6_000), route);

        assertThat(actual.amount()).isEqualByComparingTo(new BigDecimal("600.00"));
    }

    @Test
    @DisplayName("Стоимость ниже минимальной -> минимальная стоимость доставки")
    void whenPriceBelowMinimal_thenMinimalPrice() {
        givenDistance(450);

        var actual = tariffCalculateUseCase.calc(shipment(1), route);

        assertThat(actual.amount()).isEqualByComparingTo(new BigDecimal("350.00"));
    }

    @Test
    @DisplayName("Получение минимальной стоимости -> успешно")
    void whenMinimalPrice_thenSuccess() {
        BigDecimal minimalValue = BigDecimal.TEN;
        var minimalPrice = new Price(minimalValue, currency);
        when(weightPriceProvider.minimalPrice()).thenReturn(minimalPrice);

        var actual = tariffCalculateUseCase.minimalPrice();

        assertThat(actual).isEqualTo(minimalPrice);
    }
}
