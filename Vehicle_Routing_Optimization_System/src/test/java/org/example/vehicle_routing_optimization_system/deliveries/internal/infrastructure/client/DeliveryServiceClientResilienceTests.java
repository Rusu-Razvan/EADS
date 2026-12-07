package org.example.vehicle_routing_optimization_system.deliveries.internal.infrastructure.client;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.example.vehicle_routing_optimization_system.deliveries.api.CreateDeliveryCommand;
import org.example.vehicle_routing_optimization_system.deliveries.internal.RemoteServiceUnavailableException;
import org.example.vehicle_routing_optimization_system.deliveries.internal.web.dto.DeliveryDTO;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(
        classes = DeliveryServiceClientResilienceTests.TestApplication.class,
        properties = {
                "spring.kafka.listener.auto-startup=false",
                "spring.kafka.admin.auto-create=false"
        })
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class DeliveryServiceClientResilienceTests {

    private static final AtomicInteger requestCount = new AtomicInteger();
    private static final AtomicReference<ServerFixture> server =
            new AtomicReference<>(startServer(0));
    private static volatile int failuresBeforeSuccess;
    private static volatile int successStatus = 200;
    private static volatile long responseDelayMillis;

    @org.springframework.beans.factory.annotation.Autowired
    private DeliveryServiceClient deliveryServiceClient;

    @BeforeEach
    void resetServerBehavior() {
        requestCount.set(0);
        failuresBeforeSuccess = 0;
        successStatus = 200;
        responseDelayMillis = 0;
    }

    @AfterAll
    static void stopServer() {
        ServerFixture fixture = server.getAndSet(null);
        if (fixture != null) {
            fixture.stop();
        }
    }

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        registry.add("delivery-service.base-url",
                () -> "http://127.0.0.1:" + server.get().port());
        registry.add("delivery-service.client.connect-timeout", () -> "100ms");
        registry.add("delivery-service.client.read-timeout", () -> "100ms");
        registry.add("resilience4j.retry.instances.deliveryService.max-attempts", () -> "3");
        registry.add("resilience4j.retry.instances.deliveryService.wait-duration", () -> "20ms");
        registry.add("resilience4j.retry.instances.deliveryService.retry-exceptions",
                () -> "org.springframework.web.client.ResourceAccessException,"
                        + "org.springframework.web.client.HttpServerErrorException");
        registry.add("resilience4j.retry.instances.deliveryService.ignore-exceptions",
                () -> "org.springframework.web.client.HttpClientErrorException");
    }

    @Test
    @Order(1)
    void retriesTemporaryServerFailures() {
        failuresBeforeSuccess = 2;

        DeliveryDTO response = deliveryServiceClient.getDeliveryById(17L);

        assertEquals(17L, response.getId());
        assertEquals(42L, response.getCustomerId());
        assertEquals(3, requestCount.get());
    }

    @Test
    @Order(2)
    void timesOutAndThrowsRemoteUnavailableAfterRetries() {
        responseDelayMillis = 300;
        long startTime = System.nanoTime();

        assertThrows(RemoteServiceUnavailableException.class,
                () -> deliveryServiceClient.getDeliveryById(17L));

        long elapsedMillis = (System.nanoTime() - startTime) / 1_000_000;
        assertEquals(3, requestCount.get());
        assertTrue(elapsedMillis < 1_500, "Expected bounded retries, took " + elapsedMillis + " ms");
    }

    @Test
    @Order(3)
    void doesNotRetryCreateDelivery() {
        successStatus = 503;

        assertThrows(HttpServerErrorException.class,
                () -> deliveryServiceClient.createDelivery(createCommand()));

        assertEquals(1, requestCount.get());
    }

    @Test
    @Order(4)
    void doesNotRetryNotFound() {
        successStatus = 404;

        assertThrows(HttpClientErrorException.NotFound.class,
                () -> deliveryServiceClient.getDeliveryById(404L));

        assertEquals(1, requestCount.get());
    }

    @Test
    @Order(5)
    void throwsRemoteUnavailableWhenServicePortIsClosed() {
        ServerFixture fixture = server.get();
        fixture.stop();

        assertThrows(RemoteServiceUnavailableException.class,
                () -> deliveryServiceClient.getDeliveryById(17L));
    }

    private static CreateDeliveryCommand createCommand() {
        return new CreateDeliveryCommand(
                42L,
                3.5,
                "Test",
                LocalDateTime.of(2026, 12, 5, 10, 30));
    }

    private static ServerFixture startServer(int port) {
        try {
            HttpServer httpServer = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
            ExecutorService executor = Executors.newCachedThreadPool(runnable -> {
                Thread thread = new Thread(runnable);
                thread.setDaemon(true);
                return thread;
            });
            httpServer.setExecutor(executor);
            httpServer.createContext("/api/deliveries", DeliveryServiceClientResilienceTests::handleRequest);
            httpServer.start();
            return new ServerFixture(httpServer, executor);
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    private static void handleRequest(HttpExchange exchange) throws IOException {
        int requestNumber = requestCount.incrementAndGet();
        int status = requestNumber <= failuresBeforeSuccess ? 503 : successStatus;
        long delayMillis = responseDelayMillis;
        if ("POST".equals(exchange.getRequestMethod())) {
            exchange.getRequestBody().readAllBytes();
        }
        try {
            if (delayMillis > 0) {
                Thread.sleep(delayMillis);
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            exchange.close();
            return;
        }

        String body = status == 200
                ? "{\"id\":17,\"customerId\":42,\"quantity\":3.5,"
                        + "\"notes\":\"Test\",\"timestamp\":\"2026-12-05T10:30:00\"}"
                : "error";
        byte[] response = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, response.length);
        exchange.getResponseBody().write(response);
        exchange.close();
    }

    private static final class ServerFixture {

        private final HttpServer httpServer;
        private final ExecutorService executor;
        private final AtomicBoolean stopped = new AtomicBoolean();

        private ServerFixture(HttpServer httpServer, ExecutorService executor) {
            this.httpServer = httpServer;
            this.executor = executor;
        }

        int port() {
            return httpServer.getAddress().getPort();
        }

        void stop() {
            if (stopped.compareAndSet(false, true)) {
                httpServer.stop(0);
                executor.shutdownNow();
            }
        }
    }

    @Configuration(proxyBeanMethods = false)
    @EnableAutoConfiguration
    @Import({DeliveryServiceRestClientConfig.class, DeliveryServiceClient.class})
    static class TestApplication {
    }
}
