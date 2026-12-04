package org.example.vehicle_routing_optimization_system.routeplanning.internal.application;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.example.vehicle_routing_optimization_system.deliveries.api.DeliveryCreated;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DeliveryCreatedListenerTests {

    @Test
    void logsThatCreatedDeliveryIsAvailableForRoutePlanning() {
        Logger logger = (Logger) LoggerFactory.getLogger(DeliveryCreatedListener.class);
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        logger.addAppender(appender);

        try {
            new DeliveryCreatedListener().onDeliveryCreated(
                    new DeliveryCreated(17L, 42L, 3.5, Instant.now()));

            assertEquals(1, appender.list.size());
            assertEquals(
                    "Delivery 17 is available for route planning",
                    appender.list.get(0).getFormattedMessage());
        } finally {
            logger.detachAppender(appender);
            appender.stop();
        }
    }
}
