package org.example.vehicle_routing_optimization_system.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.vehicle_routing_optimization_system.messaging.*;
import org.example.vehicle_routing_optimization_system.model.*;
import org.example.vehicle_routing_optimization_system.repository.OptimizationJobRepository;
import org.example.vehicle_routing_optimization_system.repository.ScenarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OptimizationService {

    private final ScenarioRepository scenarioRepository;
    private final OptimizationJobRepository jobRepository;
    private final OptimizationProducer producer;
    private final ObjectMapper objectMapper;

    public OptimizationService(
            ScenarioRepository scenarioRepository,
            OptimizationJobRepository jobRepository,
            OptimizationProducer producer,
            ObjectMapper objectMapper
    ) {
        this.scenarioRepository = scenarioRepository;
        this.jobRepository = jobRepository;
        this.producer = producer;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public OptimizationJob submitJob(Long scenarioId) {

        Scenario scenario = scenarioRepository.findById(scenarioId)
                .orElseThrow(() ->
                        new RuntimeException("Scenario not found: " + scenarioId));

        if (scenario.getVehicles().isEmpty()) {
            throw new IllegalArgumentException("Scenario has no vehicles");
        }

        if (scenario.getDeliveries().isEmpty()) {
            throw new IllegalArgumentException("Scenario has no deliveries");
        }

        // This implementation assumes all vehicles use the same depot.
        Depot depot = scenario.getVehicles().iterator().next().getDepot();

        boolean sameDepot = scenario.getVehicles().stream()
                .allMatch(v -> v.getDepot().getId().equals(depot.getId()));

        if (!sameDepot) {
            throw new IllegalArgumentException(
                    "All vehicles in a scenario must use the same depot"
            );
        }

        OptimizationJob job =
                jobRepository.save(new OptimizationJob(scenarioId));

        List<OptimizationRequestEvent.VehicleData> vehicles =
                scenario.getVehicles().stream()
                        .filter(Vehicle::isAvailable)
                        .map(v -> new OptimizationRequestEvent.VehicleData(
                                v.getId(),
                                v.getCapacity()
                        ))
                        .toList();

        List<OptimizationRequestEvent.DeliveryData> deliveries =
                scenario.getDeliveries().stream()
                        .map(d -> new OptimizationRequestEvent.DeliveryData(
                                d.getId(),
                                d.getQuantity(),
                                d.getCustomer().getCoordinates().getX(),
                                d.getCustomer().getCoordinates().getY()
                        ))
                        .toList();

        if (vehicles.isEmpty()) {
            throw new IllegalArgumentException("No available vehicles");
        }

        OptimizationRequestEvent event =
                new OptimizationRequestEvent(
                        job.getId(),
                        scenarioId,
                        new OptimizationRequestEvent.Point(
                                depot.getCoordinates().getX(),
                                depot.getCoordinates().getY()
                        ),
                        vehicles,
                        deliveries
                );

        // Publish after the job is saved.
        producer.sendOptimizationRequest(event);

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
    }
}