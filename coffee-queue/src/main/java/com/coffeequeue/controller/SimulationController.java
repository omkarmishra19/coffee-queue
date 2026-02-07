package com.coffeequeue.controller;

import com.coffeequeue.dto.SimulationRequest;
import com.coffeequeue.dto.SimulationResponse;
import com.coffeequeue.service.SimulationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/simulate")
@RequiredArgsConstructor
@CrossOrigin
public class SimulationController {

    private final SimulationService simulationService;

    @PostMapping
    public SimulationResponse simulate(@RequestBody(required = false) SimulationRequest request) {
        if (request == null) {
            request = new SimulationRequest();
        }
        return simulationService.run(request);
    }
}
