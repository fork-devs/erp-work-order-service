package com.erp.workorder.domain.port;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

/**
 * Segregated Anti-Corruption Layer (ACL) port to fetch product salePrice from erp-inventory-service.
 */
public interface InventoryPricePort {
    Optional<BigDecimal> fetchSalePrice(UUID productId);
}
