package com.gomon.service;

import com.gomon.dao.RideDAO;
import com.gomon.service.map.GeoPoint;

import java.util.Locale;

/**
 * Passenger ride business rules. Database access remains in RideDAO.
 */
public class RideService {

    private static final double BIKE_BASE_FARE = 40.0;
    private static final double BIKE_PER_KM = 12.0;
    private static final double CNG_BASE_FARE = 60.0;
    private static final double CNG_PER_KM = 16.0;
    private static final double AUTO_BASE_FARE = 55.0;
    private static final double AUTO_PER_KM = 15.0;
    private static final double MICROBUS_BASE_FARE = 100.0;
    private static final double MICROBUS_PER_KM = 25.0;
    private static final double CAR_BASE_FARE = 80.0;
    private static final double CAR_PER_KM = 20.0;

    private final RideDAO rideDAO;

    public RideService() {
        this.rideDAO = new RideDAO();
    }

    /**
     * Estimates the fare using the existing vehicle fare rules.
     *
     * A null distance means no GPS/map route is available. In that case only
     * the vehicle base fare is shown; no artificial distance is created.
     */
    public double estimateFare(
            String vehicleType,
            Double distanceKm) {

        FareRule rule = getFareRule(vehicleType);
        double distanceFare = distanceKm == null || distanceKm <= 0
                ? 0.0
                : distanceKm * rule.perKm();

        return roundCurrency(rule.baseFare() + distanceFare);
    }

    public int bookRide(
            int userId,
            String pickupLocation,
            String destination,
            String vehicleType) {

        validateBooking(
                userId,
                pickupLocation,
                destination,
                vehicleType);

        throw new IllegalArgumentException(
                "A verified road route is required before booking.");
    }

    /**
     * Books a ride only after the map provider has supplied both coordinates
     * and a road distance. The fare rules remain centralized in this service.
     */
    public int bookRide(
            int userId,
            String pickupLocation,
            String destination,
            String vehicleType,
            GeoPoint pickup,
            GeoPoint drop,
            double distanceKm) {

        validateBooking(userId, pickupLocation, destination, vehicleType);
        if (pickup == null || drop == null || !Double.isFinite(distanceKm)
                || distanceKm <= 0) {
            throw new IllegalArgumentException(
                    "A verified route is required before booking.");
        }

        double estimatedFare = estimateFare(vehicleType, distanceKm);
        return rideDAO.createRideIfNoActiveRide(
                userId,
                pickupLocation.trim(),
                destination.trim(),
                vehicleType.trim(),
                pickup.latitude(),
                pickup.longitude(),
                drop.latitude(),
                drop.longitude(),
                distanceKm,
                estimatedFare);
    }

    private void validateBooking(
            int userId,
            String pickupLocation,
            String destination,
            String vehicleType) {

        if (userId <= 0) {
            throw new IllegalArgumentException("A logged-in passenger is required.");
        }

        if (isBlank(pickupLocation)) {
            throw new IllegalArgumentException("Pickup location is required.");
        }

        if (isBlank(destination)) {
            throw new IllegalArgumentException("Destination is required.");
        }

        if (pickupLocation.trim().equalsIgnoreCase(destination.trim())) {
            throw new IllegalArgumentException(
                    "Pickup and destination cannot be the same.");
        }

        getFareRule(vehicleType);
    }

    private FareRule getFareRule(String vehicleType) {

        if (isBlank(vehicleType)) {
            throw new IllegalArgumentException("Vehicle type is required.");
        }

        return switch (vehicleType.trim().toUpperCase(Locale.ROOT)) {
            case "BIKE" -> new FareRule(BIKE_BASE_FARE, BIKE_PER_KM);
            case "CNG" -> new FareRule(CNG_BASE_FARE, CNG_PER_KM);
            case "AUTO" -> new FareRule(AUTO_BASE_FARE, AUTO_PER_KM);
            case "MICROBUS" -> new FareRule(MICROBUS_BASE_FARE, MICROBUS_PER_KM);
            case "CAR" -> new FareRule(CAR_BASE_FARE, CAR_PER_KM);
            default -> throw new IllegalArgumentException(
                    "Unsupported vehicle type: " + vehicleType);
        };
    }

    private double roundCurrency(double amount) {
        return Math.round(amount * 100.0) / 100.0;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private record FareRule(double baseFare, double perKm) {
    }
}
