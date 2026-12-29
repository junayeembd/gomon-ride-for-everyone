package com.gomon.service.map;

/** User-safe error raised when a configured map provider cannot answer. */
public class MapServiceException extends Exception {

    public MapServiceException(String message) {
        super(message);
    }

    public MapServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
