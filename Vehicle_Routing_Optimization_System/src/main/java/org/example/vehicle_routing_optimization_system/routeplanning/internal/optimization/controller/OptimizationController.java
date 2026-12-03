package org.example.vehicle_routing_optimization_system.routeplanning.internal.optimization.controller;

import org.example.vehicle_routing_optimization_system.routeplanning.internal.optimization.model.OptimizationJob;
import org.example.vehicle_routing_optimization_system.routeplanning.internal.optimization.service.OptimizationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/optimization/jobs")
public class OptimizationController {

    private final OptimizationService optimizationService;

    public OptimizationController(OptimizationService optimizationService) {
        this.optimizationService = optimizationService;
    }

    @PostMapping
    public ResponseEntity<?> submitJob(@RequestParam Long scenarioId) {
        OptimizationJob job = optimizationService.submitJob(scenarioId);

        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(Map.of(
                        "jobId", job.getId(),
                        "scenarioId", job.getScenarioId(),
                        "status", job.getStatus()
                ));
    }

    @GetMapping("/{jobId}")
    public ResponseEntity<?> getStatus(@PathVariable Long jobId) {
        OptimizationJob job = optimizationService.getJob(jobId);

        return ResponseEntity.ok(Map.of(
                "jobId", job.getId(),
                "scenarioId", job.getScenarioId(),
                "status", job.getStatus(),
                "errorMessage",
                job.getErrorMessage() == null ? "" : job.getErrorMessage()
        ));
    }

    @GetMapping("/{jobId}/solution")
    public ResponseEntity<?> getSolution(@PathVariable Long jobId) {
        return ResponseEntity.ok(
                optimizationService.getSolution(jobId)
        );
    }
}