package com.gomon.service.map;

import java.util.List;

/** A provider-confirmed road route. Distance is expressed in kilometres. */
public record RouteResult(double distanceKm, double durationMinutes,
        List<GeoPoint> geometry) {

    public RouteResult {
        if (!Double.isFinite(distanceKm) || distanceKm <= 0
                || !Double.isFinite(durationMinutes) || durationMinutes < 0
                || geometry == null || geometry.size() < 2) {
            throw new IllegalArgumentException("Invalid route result.");
        }
        geometry = List.copyOf(geometry);
    }
}
