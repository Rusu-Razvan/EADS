package org.example.optimizationworker;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.example.optimizationworker.client.DistanceResponse;
import org.example.optimizationworker.client.DistanceServiceClient;
import org.example.optimizationworker.config.RestClientConfig;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.client.HttpClientErrorException;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(
        classes = DistanceServiceClientResilienceTests.TestApplication.class,
        properties = {
                "spring.kafka.listener.auto-startup=false",
                "spring.kafka.admin.auto-create=false"
        })
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class DistanceServiceClientResilienceTests {

    private static final AtomicInteger requestCount = new AtomicInteger();
    private static final AtomicReference<ServerFixture> server =
            new AtomicReference<>(startServer(0));
    private static volatile int failuresBeforeSuccess;
    private static volatile int successStatus = 200;
    private static volatile long responseDelayMillis;

    @Autowired
    private DistanceServiceClient distanceServiceClient;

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
        registry.add("distance-estimator.base-url",
                () -> "http://127.0.0.1:" + server.get().port());
        registry.add("distance-estimator.client.connect-timeout", () -> "100ms");
        registry.add("distance-estimator.client.read-timeout", () -> "100ms");
        registry.add("resilience4j.retry.instances.distanceEstimator.max-attempts", () -> "3");
        registry.add("resilience4j.retry.instances.distanceEstimator.wait-duration", () -> "20ms");
        registry.add("resilience4j.retry.instances.distanceEstimator.retry-exceptions",
                () -> "org.springframework.web.client.ResourceAccessException,"
                        + "org.springframework.web.client.HttpServerErrorException");
        registry.add("resilience4j.retry.instances.distanceEstimator.ignore-exceptions",
                () -> "org.springframework.web.client.HttpClientErrorException");
    }

    @Test
    @Order(1)
    void retriesTemporaryServerFailures() {
        failuresBeforeSuccess = 2;

        DistanceResponse response = distanceServiceClient.estimateDistance(1, 2, 4, 6);

        assertEquals(7.0, response.distance());
        assertEquals("coordinate-units", response.unit());
        assertEquals("MANHATTAN", response.method());
        assertEquals(3, requestCount.get());
    }

    @Test
    @Order(2)
    void timesOutAndReturnsLocalFallback() {
        responseDelayMillis = 300;
        long startTime = System.nanoTime();

        DistanceResponse response = distanceServiceClient.estimateDistance(-2, 4, 3, -6);

        long elapsedMillis = (System.nanoTime() - startTime) / 1_000_000;
        assertEquals(15.0, response.distance());
        assertEquals("coordinate-units", response.unit());
        assertEquals("MANHATTAN-LOCAL-FALLBACK", response.method());
        assertEquals(3, requestCount.get());
        assertTrue(elapsedMillis < 1_500, "Expected bounded retries, took " + elapsedMillis + " ms");
    }

    @Test
    @Order(3)
    void doesNotRetryClientErrors() {
        successStatus = 404;

        assertThrows(HttpClientErrorException.class,
                () -> distanceServiceClient.estimateDistance(1, 2, 4, 6));

        assertEquals(1, requestCount.get());
    }

    @Test
    @Order(4)
    void returnsLocalFallbackWhenServicePortIsClosed() {
        ServerFixture fixture = server.get();
        fixture.stop();

        DistanceResponse response = distanceServiceClient.estimateDistance(
                Integer.MIN_VALUE, Integer.MIN_VALUE,
                Integer.MAX_VALUE, Integer.MAX_VALUE);

        assertEquals(8_589_934_590.0, response.distance());
        assertEquals("coordinate-units", response.unit());
        assertEquals("MANHATTAN-LOCAL-FALLBACK", response.method());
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
            httpServer.createContext("/api/distance", DistanceServiceClientResilienceTests::handleRequest);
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
                ? "{\"distance\":7,\"unit\":\"coordinate-units\",\"method\":\"MANHATTAN\"}"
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
    @Import({RestClientConfig.class, DistanceServiceClient.class})
    static class TestApplication {
    }
}
