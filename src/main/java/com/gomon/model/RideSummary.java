package com.gomon.model;

import java.time.LocalDateTime;

public class RideSummary {

    // =========================================================
    // FIELDS
    // =========================================================

    private int id;

    private String pickupLocation;

    private String dropLocation;

    private String vehicleType;

    private double fare;

    private String rideStatus;

    private LocalDateTime requestedAt;

    private String passengerName;

    private String passengerPhone;

    private double distance;

    private double finalFare;

    private LocalDateTime acceptedAt;

    private LocalDateTime startedAt;

    private LocalDateTime completedAt;

    private Double pickupLatitude;

    private Double pickupLongitude;

    private Double dropLatitude;

    private Double dropLongitude;

    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public RideSummary(
            int id,
            String pickupLocation,
            String dropLocation,
            String vehicleType,
            double fare,
            String rideStatus,
            LocalDateTime requestedAt) {

        this.id = id;

        this.pickupLocation = pickupLocation;

        this.dropLocation = dropLocation;

        this.vehicleType = vehicleType;

        this.fare = fare;

        this.rideStatus = rideStatus;

        this.requestedAt = requestedAt;
    }

    public RideSummary(
            int id,
            String pickupLocation,
            String dropLocation,
            String vehicleType,
            double fare,
            String rideStatus,
            LocalDateTime requestedAt,
            String passengerName,
            String passengerPhone,
            double distance,
            double finalFare,
            LocalDateTime acceptedAt,
            LocalDateTime startedAt,
            LocalDateTime completedAt) {

        this(id, pickupLocation, dropLocation, vehicleType, fare,
                rideStatus, requestedAt);
        this.passengerName = passengerName;
        this.passengerPhone = passengerPhone;
        this.distance = distance;
        this.finalFare = finalFare;
        this.acceptedAt = acceptedAt;
        this.startedAt = startedAt;
        this.completedAt = completedAt;
    }

    // =========================================================
    // GETTERS
    // =========================================================

    public int getId() {

        return id;
    }

    public String getPickupLocation() {

        return pickupLocation;
    }

    public String getDropLocation() {

        return dropLocation;
    }

    public String getVehicleType() {

        return vehicleType;
    }

    public double getFare() {

        return fare;
    }

    public String getRideStatus() {

        return rideStatus;
    }

    public LocalDateTime getRequestedAt() {

        return requestedAt;
    }

    public String getPassengerName() {
        return passengerName;
    }

    public String getPassengerPhone() {
        return passengerPhone;
    }

    public double getDistance() {
        return distance;
    }

    public double getFinalFare() {
        return finalFare;
    }

    public LocalDateTime getAcceptedAt() {
        return acceptedAt;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public Double getPickupLatitude() {
        return pickupLatitude;
    }

    public Double getPickupLongitude() {
        return pickupLongitude;
    }

    public Double getDropLatitude() {
        return dropLatitude;
    }

    public Double getDropLongitude() {
        return dropLongitude;
    }

    public void setCoordinates(Double pickupLatitude, Double pickupLongitude,
            Double dropLatitude, Double dropLongitude) {
        this.pickupLatitude = pickupLatitude;
        this.pickupLongitude = pickupLongitude;
        this.dropLatitude = dropLatitude;
        this.dropLongitude = dropLongitude;
    }

    // =========================================================
    // SETTERS
    // =========================================================

    public void setId(
            int id) {

        this.id = id;
    }

    public void setPickupLocation(
            String pickupLocation) {

        this.pickupLocation = pickupLocation;
    }

    public void setDropLocation(
            String dropLocation) {

        this.dropLocation = dropLocation;
    }

    public void setVehicleType(
            String vehicleType) {

        this.vehicleType = vehicleType;
    }

    public void setFare(
            double fare) {

        this.fare = fare;
    }

    public void setRideStatus(
            String rideStatus) {

        this.rideStatus = rideStatus;
    }

    public void setRequestedAt(
            LocalDateTime requestedAt) {

        this.requestedAt = requestedAt;
    }

    // =========================================================
    // HELPER
    // =========================================================

    public boolean isActive() {

        if (rideStatus == null) {

            return false;
        }

        return rideStatus.equalsIgnoreCase(
                "REQUESTED")
                ||
                rideStatus.equalsIgnoreCase(
                        "ACCEPTED")
                ||
                rideStatus.equalsIgnoreCase(
                        "DRIVER_ON_WAY")
                ||
                rideStatus.equalsIgnoreCase(
                        "STARTED");
    }

    public boolean isCompleted() {

        return rideStatus != null
                &&
                rideStatus.equalsIgnoreCase(
                        "COMPLETED");
    }

    public boolean isCancelled() {

        return rideStatus != null
                &&
                rideStatus.equalsIgnoreCase(
                        "CANCELLED");
    }

    public String getStatus() {

        return rideStatus;
    }

    // =========================================================
    // TO STRING
    // =========================================================

    @Override
    public String toString() {

        return "RideSummary{"
                + "id="
                + id
                + ", pickupLocation='"
                + pickupLocation
                + '\''
                + ", dropLocation='"
                + dropLocation
                + '\''
                + ", vehicleType='"
                + vehicleType
                + '\''
                + ", fare="
                + fare
                + ", rideStatus='"
                + rideStatus
                + '\''
                + ", requestedAt="
                + requestedAt
                + '}';
    }
}
