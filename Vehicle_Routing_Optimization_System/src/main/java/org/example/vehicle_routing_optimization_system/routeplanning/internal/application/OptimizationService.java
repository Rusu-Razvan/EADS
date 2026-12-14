package org.example.vehicle_routing_optimization_system.routeplanning.internal.application;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.vehicle_routing_optimization_system.customers.api.CustomerLocation;
import org.example.vehicle_routing_optimization_system.customers.api.CustomerManagement;
import org.example.vehicle_routing_optimization_system.deliveries.api.DeliveryManagement;
import org.example.vehicle_routing_optimization_system.deliveries.api.DeliveryPlanningData;
import org.example.vehicle_routing_optimization_system.fleet.api.FleetManagement;
import org.example.vehicle_routing_optimization_system.fleet.api.VehiclePlanningData;
import org.example.vehicle_routing_optimization_system.routeplanning.internal.infrastructure.messaging.OptimizationAcknowledgmentEvent;
import org.example.vehicle_routing_optimization_system.routeplanning.internal.infrastructure.messaging.OptimizationProducer;
import org.example.vehicle_routing_optimization_system.routeplanning.internal.infrastructure.messaging.OptimizationRequestEvent;
import org.example.vehicle_routing_optimization_system.routeplanning.internal.infrastructure.messaging.OptimizationResultEvent;
import org.example.vehicle_routing_optimization_system.routeplanning.internal.domain.model.OptimizationJob;
import org.example.vehicle_routing_optimization_system.routeplanning.internal.infrastructure.persistence.OptimizationJobRepository;
import org.example.vehicle_routing_optimization_system.routeplanning.internal.domain.model.Scenario;
import org.example.vehicle_routing_optimization_system.routeplanning.internal.infrastructure.persistence.ScenarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class OptimizationService {

    private static final Logger logger = LoggerFactory.getLogger(OptimizationService.class);

    private final ScenarioRepository scenarioRepository;
    private final OptimizationJobRepository jobRepository;
    private final OptimizationProducer producer;
    private final ObjectMapper objectMapper;
    private final CustomerManagement customerManagement;
    private final FleetManagement fleetManagement;
    private final DeliveryManagement deliveryManagement;

    public OptimizationService(
            ScenarioRepository scenarioRepository,
            OptimizationJobRepository jobRepository,
            OptimizationProducer producer,
            ObjectMapper objectMapper,
            CustomerManagement customerManagement,
            FleetManagement fleetManagement,
            DeliveryManagement deliveryManagement
    ) {
        this.scenarioRepository = scenarioRepository;
        this.jobRepository = jobRepository;
        this.producer = producer;
        this.objectMapper = objectMapper;
        this.customerManagement = customerManagement;
        this.fleetManagement = fleetManagement;
        this.deliveryManagement = deliveryManagement;
    }

    @Transactional
    public OptimizationJob submitJob(Long scenarioId) {

        Scenario scenario = scenarioRepository.findById(scenarioId)
                .orElseThrow(() ->
                        new RuntimeException("Scenario not found: " + scenarioId));

        if (scenario.getVehicleIds().isEmpty()) {
            throw new IllegalArgumentException("Scenario has no vehicles");
        }

        if (scenario.getDeliveryIds().isEmpty()) {
            throw new IllegalArgumentException("Scenario has no deliveries");
        }

        List<VehiclePlanningData> scenarioVehicles =
                fleetManagement.getVehiclePlanningData(scenario.getVehicleIds());
        if (scenarioVehicles.size() != scenario.getVehicleIds().size()) {
            throw new IllegalArgumentException("Scenario contains a vehicle that no longer exists");
        }

        List<DeliveryPlanningData> scenarioDeliveries =
                deliveryManagement.getDeliveryPlanningData(scenario.getDeliveryIds());
        if (scenarioDeliveries.size() != scenario.getDeliveryIds().size()) {
            throw new IllegalArgumentException("Scenario contains a delivery that no longer exists");
        }

        VehiclePlanningData depotVehicle = scenarioVehicles.get(0);
        boolean sameDepot = scenarioVehicles.stream()
                .allMatch(vehicle -> vehicle.depotId().equals(depotVehicle.depotId()));

        if (!sameDepot) {
            throw new IllegalArgumentException(
                    "All vehicles in a scenario must use the same depot"
            );
        }

        OptimizationJob job =
                jobRepository.save(new OptimizationJob(scenarioId));

        List<OptimizationRequestEvent.VehicleData> vehicles =
                scenarioVehicles.stream()
                        .filter(VehiclePlanningData::available)
                        .map(vehicle -> new OptimizationRequestEvent.VehicleData(
                                vehicle.id(),
                                vehicle.capacity()
                        ))
                        .toList();

        Map<Long, CustomerLocation> customerLocations = customerManagement.getLocations(
                scenarioDeliveries.stream().map(DeliveryPlanningData::customerId).toList());
        List<OptimizationRequestEvent.DeliveryData> deliveries =
                scenarioDeliveries.stream()
                        .map(delivery -> {
                            CustomerLocation location = customerLocations.get(delivery.customerId());
                            return new OptimizationRequestEvent.DeliveryData(
                                    delivery.id(), delivery.quantity(), location.x(), location.y());
                        })
                        .toList();

        if (vehicles.isEmpty()) {
            throw new IllegalArgumentException("No available vehicles");
        }

        OptimizationRequestEvent event =
                new OptimizationRequestEvent(
                        job.getId(),
                        scenarioId,
                        new OptimizationRequestEvent.Point(
                                depotVehicle.depotX(),
                                depotVehicle.depotY()
                        ),
                        vehicles,
                        deliveries
                );

        // Publish after the job is saved.
        producer.sendOptimizationRequest(event);
        logger.info("Optimization job {} submitted for scenario {}", job.getId(), scenarioId);

        return job;
    }

    public OptimizationJob getJob(Long jobId) {
        return jobRepository.findById(jobId)
                .orElseThrow(() ->
                        new RuntimeException("Optimization job not found: " + jobId));
    }

    public String getSolution(Long jobId) {
        OptimizationJob job = getJob(jobId);

        if (!"COMPLETED".equals(job.getStatus())) {
            throw new IllegalStateException(
                    "Optimization job is not completed. Current status: "
                            + job.getStatus()
            );
        }

        return job.getSolution();
    }

    @Transactional
    public void updateAcknowledgment(
            OptimizationAcknowledgmentEvent event
    ) {
        OptimizationJob job = getJob(event.jobId());
        job.setStatus(event.status());
        jobRepository.save(job);
        logger.info("Optimization job {} acknowledged with status {}", event.jobId(), event.status());
    }

    @Transactional
    public void updateResult(OptimizationResultEvent event) {
        OptimizationJob job = getJob(event.jobId());

        job.setStatus(event.status());
        job.setErrorMessage(event.errorMessage());

        if ("COMPLETED".equals(event.status())) {
            try {
                job.setSolution(objectMapper.writeValueAsString(event));
                job.setCompletedAt(LocalDateTime.now());
            } catch (JsonProcessingException e) {
                throw new RuntimeException("Could not save optimization result", e);
            }
        } else if ("FAILED".equals(event.status())) {
            job.setCompletedAt(LocalDateTime.now());
        }

        jobRepository.save(job);
        if ("FAILED".equals(event.status())) {
            logger.warn("Optimization job {} failed", event.jobId());
        } else {
            logger.info("Optimization job {} updated with status {}", event.jobId(), event.status());
        }
    }
}