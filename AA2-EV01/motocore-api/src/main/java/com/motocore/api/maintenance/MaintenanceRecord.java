package com.motocore.api.maintenance;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MaintenanceRecord(
        Long id,
        long motorcycleId,
        String category,
        String description,
        LocalDate serviceDate,
        int odometerKm,
        BigDecimal cost) {
}
