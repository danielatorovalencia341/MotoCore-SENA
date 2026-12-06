package com.motocore.api.motorcycle;

public record Motorcycle(
        Long id,
        String brand,
        String model,
        int modelYear,
        String plate,
        int odometerKm) {
}
