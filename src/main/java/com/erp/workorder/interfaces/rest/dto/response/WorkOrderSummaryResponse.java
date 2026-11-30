package com.erp.workorder.interfaces.rest.dto.response;

import java.time.Instant;
import java.util.UUID;

/**
 * One row of the workshop's list view.
 */
public record WorkOrderSummaryResponse(
        UUID orderId,
        String number,
        String status,
        String title,
        String customerConcern,
        Instant promisedAt,
        UUID customerId,
        UUID vehicleId,
        UUID branchId
) {
    public WorkOrderSummaryResponse(
            UUID orderId,
            String number,
            String status,
            UUID customerId,
            UUID vehicleId,
            UUID branchId
    ) {
        this(orderId, number, status, null, null, null, customerId, vehicleId, branchId);
    }
}
