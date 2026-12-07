package com.motocore.mobile.data;

public final class Motorcycle {
    private final long id;
    private final String brand;
    private final String model;
    private final int modelYear;
    private final String plate;
    private final int odometerKm;

    public Motorcycle(long id, String brand, String model, int modelYear, String plate, int odometerKm) {
        this.id = id;
        this.brand = brand;
        this.model = model;
        this.modelYear = modelYear;
        this.plate = plate;
        this.odometerKm = odometerKm;
    }

    public long id() {
        return id;
    }

    public String brand() {
        return brand;
    }

    public String model() {
        return model;
    }

    public int modelYear() {
        return modelYear;
    }

    public String plate() {
        return plate;
    }

    public int odometerKm() {
        return odometerKm;
    }
}
