# EADS

## VROS microservices

| Service | Port | Responsibility |
| --- | ---: | --- |
| `Vehicle_Routing_Optimization_System` | 8080 | Main API and orchestration; PostgreSQL persistence, Kafka optimization requests, and REST calls to `DeliveryService`. |
| `OptimizationWorker` | 8081 | Consumes optimization requests from Kafka, calls `DistanceEstimator`, and publishes results. |
| `DistanceEstimator` | 8082 | REST API for distance estimation. |
| `DeliveryService` | 8083 | REST API and PostgreSQL persistence for deliveries. |

## Health and metrics

Each service exposes Spring Boot Actuator health and Micrometer metrics:

- `GET http://localhost:<service-port>/actuator/health`
- `GET http://localhost:<service-port>/actuator/metrics`
- `GET http://localhost:<service-port>/actuator/metrics/<metric-name>` for a metric's measurements

The health endpoint reports the status of the service and its configured dependencies. In the main VROS service's `prod` profile, health is public while metrics remain protected by JWT authentication; use the `dev` profile or send a bearer token when inspecting its metrics.
