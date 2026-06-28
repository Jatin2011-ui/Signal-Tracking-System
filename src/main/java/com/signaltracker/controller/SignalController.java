package com.signaltracker.controller;

import com.signaltracker.dto.SignalRequest;
import com.signaltracker.dto.SignalResponse;
import com.signaltracker.dto.StatusResponse;
import com.signaltracker.service.SignalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/signals")
@Tag(name = "Signal Controller", description = "API endpoints for managing trading signals")
public class SignalController {

    private final SignalService signalService;

    public SignalController(SignalService signalService) {
        this.signalService = signalService;
    }

    @PostMapping
    @Operation(summary = "Create a new trading signal")
    public ResponseEntity<SignalResponse> createSignal(@Valid @RequestBody SignalRequest request) {
        SignalResponse response = signalService.createSignal(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "Get all trading signals")
    public ResponseEntity<List<SignalResponse>> getAllSignals() {
        List<SignalResponse> signals = signalService.getAllSignals();
        return ResponseEntity.ok(signals);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a trading signal by ID with current market price")
    public ResponseEntity<SignalResponse> getSignalById(@PathVariable Long id) {
        SignalResponse response = signalService.getSignalById(id);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a trading signal")
    public ResponseEntity<Void> deleteSignal(@PathVariable Long id) {
        signalService.deleteSignal(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/status")
    @Operation(summary = "Get signal status with refreshed market data")
    public ResponseEntity<StatusResponse> getSignalStatus(@PathVariable Long id) {
        StatusResponse response = signalService.getSignalStatus(id);
        return ResponseEntity.ok(response);
    }
}
