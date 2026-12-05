package com.motocore.api.motorcycle;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record MotorcycleRequest(
        @NotBlank @Size(max = 80) String brand,
        @NotBlank @Size(max = 80) String model,
        @Min(1950) @Max(2100) int modelYear,
        @NotBlank @Pattern(regexp = "^[A-Za-z0-9-]{4,12}$") String plate,
        @Min(0) @Max(2_000_000) int odometerKm) {
}
