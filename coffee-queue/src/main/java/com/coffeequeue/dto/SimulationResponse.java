package com.coffeequeue.dto;

import lombok.Data;

import java.util.List;

@Data
public class SimulationResponse {
    private SimulationConfig config;
    private List<TestCaseResult> testCases;
    private Summary summary;

    @Data
    public static class SimulationConfig {
        private int testCases;
        private int minOrders;
        private int maxOrders;
        private int baristas;
        private int waitTimeMinutes;
        private String windowStart;
        private String windowEnd;
        private long seed;
    }

    @Data
    public static class TestCaseResult {
        private int id;
        private int totalOrders;
        private int completedOrders;
        private int completedByWindow;
        private int complaints;
        private double avgWaitMinutes;
        private double avgTotalMinutes;
        private int maxWaitMinutes;
        private List<OrderResult> orders;
    }

    @Data
    public static class Summary {
        private int totalOrders;
        private int completedOrders;
        private int completedByWindow;
        private int complaints;
        private double avgWaitMinutes;
        private double avgTotalMinutes;
        private int maxWaitMinutes;
    }

    @Data
    public static class OrderResult {
        private int id;
        private String drinkType;
        private int prepTime;
        private int priorityScore;
        private int arrivalMinute;
        private int startMinute;
        private int endMinute;
        private int waitMinutes;
        private boolean complaint;
        private boolean completedByWindow;
    }
}
