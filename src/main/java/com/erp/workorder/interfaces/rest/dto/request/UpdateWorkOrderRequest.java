package com.erp.workorder.interfaces.rest.dto.request;

import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.List;

public record UpdateWorkOrderRequest(
        String diagnosticSummary,
        String diagnosis,
        @PositiveOrZero Integer mileageIn,
        List<String> entryInspectionImages,
        @Size(max = 200) String title,
        String customerConcern,
        @PositiveOrZero Integer mileageOut,
        Instant promisedAt
) {
    public UpdateWorkOrderRequest(String diagnosticSummary, String diagnosis, Integer mileageIn) {
        this(diagnosticSummary, diagnosis, mileageIn, null, null, null, null, null);
    }

    public UpdateWorkOrderRequest(String diagnosticSummary, String diagnosis, Integer mileageIn, List<String> entryInspectionImages) {
        this(diagnosticSummary, diagnosis, mileageIn, entryInspectionImages, null, null, null, null);
    }

    public String resolveDiagnosis() {
        if (diagnosticSummary != null && !diagnosticSummary.trim().isEmpty()) {
            return diagnosticSummary.trim();
        }
        if (diagnosis != null && !diagnosis.trim().isEmpty()) {
            return diagnosis.trim();
        }
        return null;
    }
}
