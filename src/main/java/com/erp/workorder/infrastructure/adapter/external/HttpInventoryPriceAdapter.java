package com.erp.workorder.infrastructure.adapter.external;

import com.erp.workorder.domain.port.InventoryPricePort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

@Component
public class HttpInventoryPriceAdapter implements InventoryPricePort {

    private static final Logger log = LoggerFactory.getLogger(HttpInventoryPriceAdapter.class);

    public record ProductPricePayload(UUID id, BigDecimal salePrice) {}

    private final RestClient restClient;

    public HttpInventoryPriceAdapter(@Value("${erp.inventory.url:http://erp-inventory-service:8084}") String inventoryUrl) {
        this.restClient = RestClient.builder().baseUrl(inventoryUrl).build();
    }

    @Override
    public Optional<BigDecimal> fetchSalePrice(UUID productId) {
        try {
            ProductPricePayload payload = restClient.get()
                    .uri("/api/v1/products/{id}", productId)
                    .retrieve()
                    .body(ProductPricePayload.class);
            return payload != null ? Optional.ofNullable(payload.salePrice()) : Optional.empty();
        } catch (Exception ex) {
            log.debug("Inventory price lookup skipped for product {}: {}", productId, ex.getMessage());
            return Optional.empty();
        }
    }
}
