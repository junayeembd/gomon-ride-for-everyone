package com.gomon.service;

import java.util.List;

import com.gomon.dao.RideDAO;
import com.gomon.model.RideSummary;

/** Coordinates driver ride actions and translates DAO results into UI-safe messages. */
public class DriverRideService {

    private final RideDAO rideDAO;

    public DriverRideService() {
        this.rideDAO = new RideDAO();
    }

    public List<RideSummary> getAvailableRideRequests(int driverId) {
        return rideDAO.getAvailableRideRequests(driverId);
    }

    public RideSummary getActiveRide(int driverId) {
        return rideDAO.getDriverActiveRide(driverId);
    }

    public RideSummary getRideById(int rideId, int driverId) {
        return rideDAO.getDriverRideById(rideId, driverId);
    }

    public List<RideSummary> getRideHistory(int driverId) {
        return rideDAO.getDriverRideHistory(driverId);
    }

    public ActionResult acceptRide(int rideId, int driverId) {
        int result = rideDAO.acceptRideAtomically(rideId, driverId);
        return switch (result) {
            case 1 -> ActionResult.success("Ride accepted successfully.");
            case 0 -> ActionResult.failure("This ride is no longer available.");
            case -2 -> ActionResult.failure("You already have an active ride.");
            case -3 -> ActionResult.failure("Your driver account is not active or driver information is missing.");
            case -4 -> ActionResult.failure("This request does not match your registered vehicle type.");
            default -> ActionResult.failure("Unable to accept the ride. Please try again.");
        };
    }

    public ActionResult moveDriverOnWay(int rideId, int driverId) {
        return transition(rideId, driverId, "ACCEPTED", "DRIVER_ON_WAY",
                "Driver en route status updated.");
    }

    public ActionResult startRide(int rideId, int driverId) {
        return transition(rideId, driverId, "DRIVER_ON_WAY", "STARTED",
                "Ride started.");
    }

    public ActionResult completeRide(int rideId, int driverId) {
        return transition(rideId, driverId, "STARTED", "COMPLETED",
                "Ride completed.");
    }

    private ActionResult transition(int rideId, int driverId, String from,
            String to, String successMessage) {
        int result = rideDAO.transitionDriverRide(rideId, driverId, from, to);
        if (result == 1) {
            return ActionResult.success(successMessage);
        }
        if (result == -3) {
            return ActionResult.failure("Your driver account is not active or driver information is missing.");
        }
        if (result == -2) {
            return ActionResult.failure("That ride status transition is not allowed.");
        }
        if (result == 0) {
            return ActionResult.failure("The ride was changed by another action. Refresh and try again.");
        }
        return ActionResult.failure("Unable to update the ride. Please try again.");
    }

    public static final class ActionResult {
        private final boolean success;
        private final String message;

        private ActionResult(boolean success, String message) {
            this.success = success;
            this.message = message;
        }

        public static ActionResult success(String message) {
            return new ActionResult(true, message);
        }

        public static ActionResult failure(String message) {
            return new ActionResult(false, message);
        }

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }
    }
}
