package com.erp.workorder.interfaces.rest.dto.request;

import java.util.List;

public record UpdateWorkOrderRequest(
        String diagnosticSummary,
        String diagnosis,
        Integer mileageIn,
        List<String> entryInspectionImages
) {
    public UpdateWorkOrderRequest(String diagnosticSummary, String diagnosis, Integer mileageIn) {
        this(diagnosticSummary, diagnosis, mileageIn, null);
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
