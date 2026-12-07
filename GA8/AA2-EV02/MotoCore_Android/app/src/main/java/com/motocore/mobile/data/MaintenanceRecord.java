package com.motocore.mobile.data;

public final class MaintenanceRecord {
    private final long id;
    private final String category;
    private final String description;
    private final String serviceDate;
    private final int odometerKm;
    private final double cost;

    public MaintenanceRecord(
            long id, String category, String description, String serviceDate, int odometerKm, double cost) {
        this.id = id;
        this.category = category;
        this.description = description;
        this.serviceDate = serviceDate;
        this.odometerKm = odometerKm;
        this.cost = cost;
    }

    public long id() {
        return id;
    }

    public String category() {
        return category;
    }

    public String description() {
        return description;
    }

    public String serviceDate() {
        return serviceDate;
    }

    public int odometerKm() {
        return odometerKm;
    }

    public double cost() {
        return cost;
    }
}
