package com.coffeequeue.dto;

import lombok.Data;

@Data
public class SimulationRequest {
    private Integer testCases;
    private Integer minOrders;
    private Integer maxOrders;
    private Integer baristas;
    private Integer waitTimeMinutes;
    private String windowStart; // "07:00"
    private String windowEnd;   // "10:00"
    private Long seed;
}
