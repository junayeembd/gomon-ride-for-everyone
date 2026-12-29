package com.gomon.service.map;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * Explicit-submit geocoding and road routing facade. Provider URLs are
 * replaceable with system properties so a self-hosted or commercial provider
 * can be used without changing the UI or DAO layers.
 */
public class MapService {

    private static final String DEFAULT_GEOCODER_URL =
            "https://nominatim.openstreetmap.org/search";
    private static final String DEFAULT_ROUTER_URL =
            "https://router.project-osrm.org/route/v1/driving";
    private static final String DEFAULT_USER_AGENT =
            "GOMON-Ride-for-Everyone/1.0 (map integration)";
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(15);
    private static final long NOMINATIM_MIN_INTERVAL_MILLIS = 1_000L;
    private static final Object GEOCODER_RATE_LOCK = new Object();
    private static long lastGeocoderRequestMillis;

    private final HttpClient httpClient;
    private final String geocoderUrl;
    private final String routerUrl;
    private final String userAgent;
    private final Map<String, GeoPoint> geocodeCache = new ConcurrentHashMap<>();

    public MapService() {
        this(System.getProperty("gomon.map.geocoder.url", DEFAULT_GEOCODER_URL),
                System.getProperty("gomon.map.routing.url", DEFAULT_ROUTER_URL),
                System.getProperty("gomon.map.userAgent", DEFAULT_USER_AGENT));
    }

    public MapService(String geocoderUrl, String routerUrl, String userAgent) {
        this.geocoderUrl = requireUrl(geocoderUrl);
        this.routerUrl = requireUrl(routerUrl);
        this.userAgent = userAgent == null || userAgent.isBlank()
                ? DEFAULT_USER_AGENT
                : userAgent.trim();
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(REQUEST_TIMEOUT)
                .build();
    }

    public GeoPoint geocode(String address) throws MapServiceException {
        if (address == null || address.isBlank()) {
            throw new MapServiceException("Enter a pickup or destination address.");
        }
        String normalized = address.trim().toLowerCase(Locale.ROOT);
        GeoPoint cached = geocodeCache.get(normalized);
        if (cached != null) {
            return cached;
        }

        waitForGeocoderRateLimit();
        String query = geocoderUrl + "?format=jsonv2&limit=1&q="
                + URLEncoder.encode(address.trim(), StandardCharsets.UTF_8);
        JsonObject result = firstObject(get(query, "geocoding"));
        if (result == null || !result.has("lat") || !result.has("lon")) {
            throw new MapServiceException("Address not found. Please enter a more specific address.");
        }

        try {
            GeoPoint point = new GeoPoint(result.get("lat").getAsDouble(),
                    result.get("lon").getAsDouble());
            geocodeCache.put(normalized, point);
            return point;
        } catch (RuntimeException ex) {
            throw new MapServiceException("The geocoding service returned an invalid location.", ex);
        }
    }

    public RouteResult route(GeoPoint pickup, GeoPoint destination)
            throws MapServiceException {
        if (pickup == null || destination == null) {
            throw new MapServiceException("Both pickup and destination coordinates are required.");
        }
        String url = routerUrl + "/"
                + pickup.longitude() + "," + pickup.latitude() + ";"
                + destination.longitude() + "," + destination.latitude()
                + "?overview=full&geometries=geojson&steps=false";
        JsonObject root = firstObject(get(url, "routing"));
        if (root == null || !"Ok".equalsIgnoreCase(stringValue(root, "code"))) {
            throw new MapServiceException("No drivable route was found for these locations.");
        }
        JsonArray routes = root.getAsJsonArray("routes");
        if (routes == null || routes.isEmpty()) {
            throw new MapServiceException("No drivable route was found for these locations.");
        }

        try {
            JsonObject route = routes.get(0).getAsJsonObject();
            double distanceKm = route.get("distance").getAsDouble() / 1_000.0;
            double durationMinutes = route.get("duration").getAsDouble() / 60.0;
            JsonObject geometry = route.getAsJsonObject("geometry");
            JsonArray coordinates = geometry == null
                    ? null
                    : geometry.getAsJsonArray("coordinates");
            List<GeoPoint> points = new ArrayList<>();
            if (coordinates != null) {
                for (JsonElement element : coordinates) {
                    JsonArray pair = element.getAsJsonArray();
                    if (pair.size() >= 2) {
                        points.add(new GeoPoint(pair.get(1).getAsDouble(),
                                pair.get(0).getAsDouble()));
                    }
                }
            }
            return new RouteResult(distanceKm, durationMinutes, points);
        } catch (RuntimeException ex) {
            throw new MapServiceException("The routing service returned an invalid route.", ex);
        }
    }

    public Optional<GeoPoint> cachedGeocode(String address) {
        if (address == null || address.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(geocodeCache.get(address.trim().toLowerCase(Locale.ROOT)));
    }

    private String get(String url, String operation) throws MapServiceException {
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                    .timeout(REQUEST_TIMEOUT)
                    .header("User-Agent", userAgent)
                    .header("Accept", "application/json")
                    .GET()
                    .build();
            HttpResponse<String> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new MapServiceException("The " + operation
                        + " service is currently unavailable (HTTP "
                        + response.statusCode() + ").");
            }
            return response.body();
        } catch (MapServiceException ex) {
            throw ex;
        } catch (IOException | InterruptedException | IllegalArgumentException ex) {
            if (ex instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            throw new MapServiceException("The " + operation
                    + " service is currently unavailable.", ex);
        }
    }

    private void waitForGeocoderRateLimit() throws MapServiceException {
        synchronized (GEOCODER_RATE_LOCK) {
            long waitMillis = NOMINATIM_MIN_INTERVAL_MILLIS
                    - (System.currentTimeMillis() - lastGeocoderRequestMillis);
            if (waitMillis > 0) {
                try {
                    Thread.sleep(waitMillis);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    throw new MapServiceException("Geocoding was interrupted.", ex);
                }
            }
            lastGeocoderRequestMillis = System.currentTimeMillis();
        }
    }

    private JsonObject firstObject(String body) throws MapServiceException {
        try {
            JsonElement parsed = JsonParser.parseString(body);
            if (parsed.isJsonArray()) {
                JsonArray array = parsed.getAsJsonArray();
                return array.isEmpty() ? null : array.get(0).getAsJsonObject();
            }
            return parsed.isJsonObject() ? parsed.getAsJsonObject() : null;
        } catch (RuntimeException ex) {
            throw new MapServiceException("The map service returned invalid data.", ex);
        }
    }

    private String stringValue(JsonObject object, String name) {
        JsonElement value = object.get(name);
        return value == null || value.isJsonNull() ? "" : value.getAsString();
    }

    private String requireUrl(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Map provider URL cannot be blank.");
        }
        return value.replaceAll("/$", "");
    }
}
