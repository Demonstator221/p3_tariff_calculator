package ru.fastdelivery.presentation.calc;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.fastdelivery.domain.common.currency.CurrencyFactory;
import ru.fastdelivery.domain.common.dimension.Dimension;
import ru.fastdelivery.domain.common.dimension.Dimensions;
import ru.fastdelivery.domain.common.geo.GeoPoint;
import ru.fastdelivery.domain.common.geo.GeoPointFactory;
import ru.fastdelivery.domain.common.weight.Weight;
import ru.fastdelivery.domain.delivery.pack.Pack;
import ru.fastdelivery.domain.delivery.route.Route;
import ru.fastdelivery.domain.delivery.shipment.Shipment;
import ru.fastdelivery.presentation.api.request.CalculatePackagesRequest;
import ru.fastdelivery.presentation.api.request.CargoPackage;
import ru.fastdelivery.presentation.api.request.GeoPointRequest;
import ru.fastdelivery.presentation.api.response.CalculatePackagesResponse;
import ru.fastdelivery.usecase.TariffCalculateUseCase;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping({"/api/v1/calculate", "/api/v1/calculate/"})
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Расчеты стоимости доставки")
public class CalculateController {

    private final TariffCalculateUseCase tariffCalculateUseCase;
    private final CurrencyFactory currencyFactory;
    private final GeoPointFactory geoPointFactory;

    @PostMapping
    @Operation(summary = "Расчет стоимости по упаковкам, объему и расстоянию доставки")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successful operation"),
            @ApiResponse(responseCode = "400", description = "Invalid input provided")
    })
    public CalculatePackagesResponse calculate(
            @Valid @RequestBody CalculatePackagesRequest request) {
        var shipment = new Shipment(packs(request), currencyFactory.create(request.currencyCode()));
        var calculatedPrice = tariffCalculateUseCase.calc(shipment, route(request));
        var minimalPrice = tariffCalculateUseCase.minimalPrice();

        log.info("Запрос рассчитан: {} {}", calculatedPrice.amount(),
                calculatedPrice.currency().getCode());

        return new CalculatePackagesResponse(calculatedPrice, minimalPrice);
    }

    private List<Pack> packs(CalculatePackagesRequest request) {
        return request.packages().stream()
                .map(this::pack)
                .toList();
    }

    private Pack pack(CargoPackage cargoPackage) {
        var dimensions = new Dimensions(
                dimension(cargoPackage.length()),
                dimension(cargoPackage.width()),
                dimension(cargoPackage.height()));

        return new Pack(new Weight(cargoPackage.weight()), dimensions);
    }

    private Dimension dimension(BigDecimal millimetres) {
        return millimetres == null ? Dimension.zero() : new Dimension(millimetres);
    }

    private Route route(CalculatePackagesRequest request) {
        return new Route(geoPoint(request.departure()), geoPoint(request.destination()));
    }

    private GeoPoint geoPoint(GeoPointRequest geoPointRequest) {
        return geoPointFactory.create(geoPointRequest.latitude(), geoPointRequest.longitude());
    }
}
