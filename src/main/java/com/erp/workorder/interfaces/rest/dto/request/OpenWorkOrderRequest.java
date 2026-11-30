package com.erp.workorder.interfaces.rest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * The API's opening request. It has NO tenant field ON PURPOSE: the tenant
 * is the verified token's, and the caller who tries to slip another tenant
 * in the body simply does not find where.
 */
public record OpenWorkOrderRequest(
        @NotNull(message = "{validation.work-order.open.customer-id.not-null}") UUID customerId,
        @NotNull(message = "{validation.work-order.open.vehicle-id.not-null}") UUID vehicleId,
        @NotNull(message = "{validation.work-order.open.branch-id.not-null}") UUID branchId,
        UUID mechanicId,
        @NotBlank(message = "{validation.work-order.open.diagnosis.not-blank}") String diagnosis,
        UUID appointmentId,
        @PositiveOrZero Integer mileageIn,
        List<String> entryInspectionImages,
        @Size(max = 200) String title,
        String customerConcern,
        Instant promisedAt
) {
    public OpenWorkOrderRequest(UUID customerId, UUID vehicleId, UUID branchId, UUID mechanicId, String diagnosis) {
        this(customerId, vehicleId, branchId, mechanicId, diagnosis, null, null, null, null, null, null);
    }

    public OpenWorkOrderRequest(UUID customerId, UUID vehicleId, UUID branchId, UUID mechanicId, String diagnosis,
                                UUID appointmentId, Integer mileageIn, List<String> entryInspectionImages) {
        this(customerId, vehicleId, branchId, mechanicId, diagnosis, appointmentId, mileageIn, entryInspectionImages, null, null, null);
    }
}
