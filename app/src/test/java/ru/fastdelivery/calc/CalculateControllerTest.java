package ru.fastdelivery.calc;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import ru.fastdelivery.ControllerTest;
import ru.fastdelivery.domain.common.currency.Currency;
import ru.fastdelivery.domain.common.currency.CurrencyFactory;
import ru.fastdelivery.domain.common.price.Price;
import ru.fastdelivery.presentation.api.request.CalculatePackagesRequest;
import ru.fastdelivery.presentation.api.request.CargoPackage;
import ru.fastdelivery.presentation.api.request.GeoPointRequest;
import ru.fastdelivery.presentation.api.response.CalculatePackagesResponse;
import ru.fastdelivery.usecase.TariffCalculateUseCase;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class CalculateControllerTest extends ControllerTest {

    final String baseCalculateApi = "/api/v1/calculate";

    @MockBean
    TariffCalculateUseCase useCase;

    @MockBean
    CurrencyFactory currencyFactory;

    final Currency rub = new CurrencyFactory(code -> true).create("RUB");

    final GeoPointRequest departure = new GeoPointRequest(
            new BigDecimal("55.446008"), new BigDecimal("65.339151"));
    final GeoPointRequest destination = new GeoPointRequest(
            new BigDecimal("55.7558"), new BigDecimal("37.6173"));

    private CargoPackage cargoPackage(String weight, String length, String width, String height) {
        return new CargoPackage(new BigInteger(weight), new BigDecimal(length),
                new BigDecimal(width), new BigDecimal(height));
    }

    private CalculatePackagesRequest buildRequest(List<CargoPackage> packages) {
        return new CalculatePackagesRequest(packages, "RUB", departure, destination);
    }

    private ResponseEntity<String> post(CalculatePackagesRequest request) {
        return restTemplate.postForEntity(baseCalculateApi, request, String.class);
    }

    @Test
    @DisplayName("Валидные данные для расчета стоимость -> Ответ 200")
    void whenValidInputData_thenReturn200() {
        var request = buildRequest(List.of(cargoPackage("4564", "345", "589", "234")));
        when(currencyFactory.create("RUB")).thenReturn(rub);
        when(useCase.calc(any(), any())).thenReturn(new Price(new BigDecimal("10.00"), rub));
        when(useCase.minimalPrice()).thenReturn(new Price(new BigDecimal("5.00"), rub));

        ResponseEntity<CalculatePackagesResponse> response = restTemplate.postForEntity(
                baseCalculateApi, request, CalculatePackagesResponse.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("RUB", response.getBody().currencyCode());
        assertEquals(0, new BigDecimal("10.00")
                .compareTo(response.getBody().totalPrice()));
    }

    @Test
    @DisplayName("Путь со слешем в конце -> Ответ 200")
    void whenTrailingSlashInPath_thenReturn200() {
        var request = buildRequest(List.of(cargoPackage("4564", "345", "589", "234")));
        when(currencyFactory.create("RUB")).thenReturn(rub);
        when(useCase.calc(any(), any())).thenReturn(new Price(new BigDecimal("10.00"), rub));
        when(useCase.minimalPrice()).thenReturn(new Price(new BigDecimal("5.00"), rub));

        ResponseEntity<CalculatePackagesResponse> response = restTemplate.postForEntity(
                baseCalculateApi + "/", request, CalculatePackagesResponse.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    @DisplayName("Список упаковок == null -> Ответ 400")
    void whenEmptyListPackages_thenReturn400() {
        var request = buildRequest(null);

        assertEquals(HttpStatus.BAD_REQUEST, post(request).getStatusCode());
    }

    @Test
    @DisplayName("Пустой список упаковок -> Ответ 400")
    void whenPackagesListIsEmpty_thenReturn400() {
        var request = buildRequest(List.of());

        assertEquals(HttpStatus.BAD_REQUEST, post(request).getStatusCode());
    }

    @Test
    @DisplayName("Габарит меньше нуля -> Ответ 400")
    void whenDimensionBelowZero_thenReturn400() {
        var request = buildRequest(List.of(cargoPackage("1000", "-1", "589", "234")));

        assertEquals(HttpStatus.BAD_REQUEST, post(request).getStatusCode());
    }

    @Test
    @DisplayName("Габарит больше 1500 мм -> Ответ 400")
    void whenDimensionMoreThanMax_thenReturn400() {
        var request = buildRequest(List.of(cargoPackage("1000", "345", "1501", "234")));

        assertEquals(HttpStatus.BAD_REQUEST, post(request).getStatusCode());
    }

    @Test
    @DisplayName("Широта меньше допустимой -> Ответ 400")
    void whenLatitudeBelowMin_thenReturn400() {
        var invalidDeparture = new GeoPointRequest(
                new BigDecimal("44.9"), new BigDecimal("65.339151"));
        var request = new CalculatePackagesRequest(
                List.of(cargoPackage("1000", "345", "589", "234")), "RUB", invalidDeparture,
                destination);

        assertEquals(HttpStatus.BAD_REQUEST, post(request).getStatusCode());
    }

    @Test
    @DisplayName("Широта больше допустимой -> Ответ 400")
    void whenLatitudeMoreThanMax_thenReturn400() {
        var invalidDestination = new GeoPointRequest(
                new BigDecimal("65.1"), new BigDecimal("37.6173"));
        var request = new CalculatePackagesRequest(
                List.of(cargoPackage("1000", "345", "589", "234")), "RUB", departure,
                invalidDestination);

        assertEquals(HttpStatus.BAD_REQUEST, post(request).getStatusCode());
    }

    @Test
    @DisplayName("Долгота меньше допустимой -> Ответ 400")
    void whenLongitudeBelowMin_thenReturn400() {
        var invalidDeparture = new GeoPointRequest(
                new BigDecimal("55.446008"), new BigDecimal("29.9"));
        var request = new CalculatePackagesRequest(
                List.of(cargoPackage("1000", "345", "589", "234")), "RUB", invalidDeparture,
                destination);

        assertEquals(HttpStatus.BAD_REQUEST, post(request).getStatusCode());
    }

    @Test
    @DisplayName("Долгота больше допустимой -> Ответ 400")
    void whenLongitudeMoreThanMax_thenReturn400() {
        var invalidDestination = new GeoPointRequest(
                new BigDecimal("55.7558"), new BigDecimal("96.1"));
        var request = new CalculatePackagesRequest(
                List.of(cargoPackage("1000", "345", "589", "234")), "RUB", departure,
                invalidDestination);

        assertEquals(HttpStatus.BAD_REQUEST, post(request).getStatusCode());
    }

    @Test
    @DisplayName("Координаты пункта отправления не заполнены -> Ответ 400")
    void whenDepartureIsNull_thenReturn400() {
        var request = new CalculatePackagesRequest(
                List.of(cargoPackage("1000", "345", "589", "234")), "RUB", null, destination);

        assertEquals(HttpStatus.BAD_REQUEST, post(request).getStatusCode());
    }

    @Test
    @DisplayName("Координаты пункта назначения не заполнены -> Ответ 400")
    void whenDestinationIsNull_thenReturn400() {
        var request = new CalculatePackagesRequest(
                List.of(cargoPackage("1000", "345", "589", "234")), "RUB", departure, null);

        assertEquals(HttpStatus.BAD_REQUEST, post(request).getStatusCode());
    }

    @Test
    @DisplayName("Широта пункта назначения не заполнена -> Ответ 400")
    void whenDestinationLatitudeIsNull_thenReturn400() {
        var incompleteDestination = new GeoPointRequest(null, new BigDecimal("37.6173"));
        var request = new CalculatePackagesRequest(
                List.of(cargoPackage("1000", "345", "589", "234")), "RUB", departure,
                incompleteDestination);

        assertEquals(HttpStatus.BAD_REQUEST, post(request).getStatusCode());
    }

    @Test
    @DisplayName("Код валюты не заполнен -> Ответ 400")
    void whenCurrencyCodeIsNull_thenReturn400() {
        var request = new CalculatePackagesRequest(
                List.of(cargoPackage("1000", "345", "589", "234")), null, departure, destination);

        assertEquals(HttpStatus.BAD_REQUEST, post(request).getStatusCode());
    }

    @Test
    @DisplayName("Вес упаковки не заполнен -> Ответ 400")
    void whenWeightIsNull_thenReturn400() {
        var request = buildRequest(List.of(new CargoPackage(null, new BigDecimal("345"),
                new BigDecimal("589"), new BigDecimal("234"))));

        assertEquals(HttpStatus.BAD_REQUEST, post(request).getStatusCode());
    }
}
