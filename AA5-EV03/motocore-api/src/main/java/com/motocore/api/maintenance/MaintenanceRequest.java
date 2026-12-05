package com.motocore.api.maintenance;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public record MaintenanceRequest(
        @NotBlank @Size(max = 60) String category,
        @NotBlank @Size(max = 500) String description,
        @NotNull LocalDate serviceDate,
        @Min(0) @jakarta.validation.constraints.Max(2_000_000) int odometerKm,
        @NotNull @DecimalMin("0.00") @jakarta.validation.constraints.Digits(integer = 10, fraction = 2)
                BigDecimal cost) {
}
