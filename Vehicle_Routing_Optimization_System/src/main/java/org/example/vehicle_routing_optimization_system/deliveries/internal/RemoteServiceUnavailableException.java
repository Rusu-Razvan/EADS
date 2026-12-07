package org.example.vehicle_routing_optimization_system.deliveries.internal;

import org.springframework.web.client.ResourceAccessException;

import java.io.IOException;

public class RemoteServiceUnavailableException extends ResourceAccessException {

    public RemoteServiceUnavailableException(String message, Throwable cause) {
        super(message, new IOException(message, cause));
    }
}
