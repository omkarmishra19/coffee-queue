package com.coffeequeue.service;

import com.coffeequeue.dto.SimulationRequest;
import com.coffeequeue.dto.SimulationResponse;
import lombok.Data;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class SimulationService {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    @Data
    private static class MenuItem {
        private final String drinkType;
        private final int prepTimeMinutes;
        private final int frequencyPercent;
        private final int price;
    }

    private static final List<MenuItem> MENU = List.of(
            new MenuItem("Cold Brew", 1, 25, 120),
            new MenuItem("Espresso", 2, 20, 150),
            new MenuItem("Americano", 2, 15, 140),
            new MenuItem("Cappuccino", 4, 20, 180),
            new MenuItem("Latte", 4, 12, 200),
            new MenuItem("Specialty (Mocha)", 6, 8, 250)
    );

    @Data
    private static class SimOrder {
        private final String drinkType;
        private final int prepTime;
        private final int priorityScore;
        private final int arrivalMinute; // minutes from window start
        private final int id;
    }

    public SimulationResponse run(SimulationRequest request) {
        SimulationConfigDefaults defaults = new SimulationConfigDefaults(request);

        SimulationResponse response = new SimulationResponse();
        SimulationResponse.SimulationConfig config = new SimulationResponse.SimulationConfig();
        config.setTestCases(defaults.testCases);
        config.setMinOrders(defaults.minOrders);
        config.setMaxOrders(defaults.maxOrders);
        config.setBaristas(defaults.baristas);
        config.setWaitTimeMinutes(defaults.waitTimeMinutes);
        config.setWindowStart(defaults.windowStart);
        config.setWindowEnd(defaults.windowEnd);
        config.setSeed(defaults.seed);
        response.setConfig(config);

        List<SimulationResponse.TestCaseResult> results = new ArrayList<>();

        int totalOrdersAll = 0;
        int completedAll = 0;
        int completedByWindowAll = 0;
        int complaintsAll = 0;
        long waitSumAll = 0;
        long totalSumAll = 0;
        int maxWaitAll = 0;

        Random random = new Random(defaults.seed);

        for (int i = 1; i <= defaults.testCases; i++) {
            int orderCount = defaults.minOrders + random.nextInt(defaults.maxOrders - defaults.minOrders + 1);

            List<SimOrder> orders = generateOrders(orderCount, defaults.windowMinutes, random);
            SimulationMetrics metrics = simulate(orders, defaults.baristas, defaults.waitTimeMinutes, defaults.windowMinutes);

            SimulationResponse.TestCaseResult result = new SimulationResponse.TestCaseResult();
            result.setId(i);
            result.setTotalOrders(orderCount);
            result.setCompletedOrders(metrics.completedOrders);
            result.setCompletedByWindow(metrics.completedByWindow);
            result.setComplaints(metrics.complaints);
            result.setAvgWaitMinutes(round2(metrics.totalWaitMinutes / (double) orderCount));
            result.setAvgTotalMinutes(round2(metrics.totalTimeMinutes / (double) orderCount));
            result.setMaxWaitMinutes(metrics.maxWaitMinutes);
            result.setOrders(metrics.orderResults);
            results.add(result);

            totalOrdersAll += orderCount;
            completedAll += metrics.completedOrders;
            completedByWindowAll += metrics.completedByWindow;
            complaintsAll += metrics.complaints;
            waitSumAll += metrics.totalWaitMinutes;
            totalSumAll += metrics.totalTimeMinutes;
            maxWaitAll = Math.max(maxWaitAll, metrics.maxWaitMinutes);
        }

        SimulationResponse.Summary summary = new SimulationResponse.Summary();
        summary.setTotalOrders(totalOrdersAll);
        summary.setCompletedOrders(completedAll);
        summary.setCompletedByWindow(completedByWindowAll);
        summary.setComplaints(complaintsAll);
        summary.setAvgWaitMinutes(round2(waitSumAll / (double) totalOrdersAll));
        summary.setAvgTotalMinutes(round2(totalSumAll / (double) totalOrdersAll));
        summary.setMaxWaitMinutes(maxWaitAll);

        response.setTestCases(results);
        response.setSummary(summary);

        return response;
    }

    private List<SimOrder> generateOrders(int count, int windowMinutes, Random random) {
        List<SimOrder> orders = new ArrayList<>(count);
        int totalWeight = MENU.stream().mapToInt(MenuItem::getFrequencyPercent).sum();

        for (int i = 0; i < count; i++) {
            MenuItem item = pickMenuItem(random, totalWeight);
            int arrivalMinute = random.nextInt(windowMinutes);
            orders.add(new SimOrder(
                    item.getDrinkType(),
                    item.getPrepTimeMinutes(),
                    item.getFrequencyPercent(),
                    arrivalMinute,
                    i + 1
            ));
        }

        orders.sort(Comparator.comparingInt(SimOrder::getArrivalMinute));
        return orders;
    }

    private MenuItem pickMenuItem(Random random, int totalWeight) {
        int roll = random.nextInt(totalWeight);
        int cumulative = 0;
        for (MenuItem item : MENU) {
            cumulative += item.getFrequencyPercent();
            if (roll < cumulative) {
                return item;
            }
        }
        return MENU.get(0);
    }

    @Data
    private static class SimulationMetrics {
        private int completedOrders;
        private int completedByWindow;
        private int complaints;
        private long totalWaitMinutes;
        private long totalTimeMinutes;
        private int maxWaitMinutes;
        private List<SimulationResponse.OrderResult> orderResults;
    }

    private SimulationMetrics simulate(List<SimOrder> orders, int baristas, int waitTimeMinutes, int windowMinutes) {
        SimulationMetrics metrics = new SimulationMetrics();
        metrics.orderResults = new ArrayList<>();

        PriorityQueue<SimOrder> waiting = new PriorityQueue<>(
                Comparator.<SimOrder>comparingInt(SimOrder::getPriorityScore).reversed()
                        .thenComparingInt(SimOrder::getArrivalMinute)
        );

        PriorityQueue<Integer> baristaAvailable = new PriorityQueue<>();
        for (int i = 0; i < baristas; i++) {
            baristaAvailable.add(0);
        }

        int index = 0;
        int currentTime = 0;

        while (index < orders.size() || !waiting.isEmpty()) {
            int nextArrival = index < orders.size() ? orders.get(index).getArrivalMinute() : Integer.MAX_VALUE;
            int nextBarista = !waiting.isEmpty() ? baristaAvailable.peek() : Integer.MAX_VALUE;

            currentTime = Math.min(nextArrival, nextBarista);

            while (index < orders.size() && orders.get(index).getArrivalMinute() <= currentTime) {
                waiting.add(orders.get(index));
                index++;
            }

            while (!waiting.isEmpty() && baristaAvailable.peek() <= currentTime) {
                int availableAt = baristaAvailable.poll();
                SimOrder order = waiting.poll();

                int startTime = Math.max(currentTime, Math.max(order.getArrivalMinute(), availableAt));
                int waitTime = Math.max(0, startTime - order.getArrivalMinute());
                int endTime = startTime + order.getPrepTime();
                boolean complaint = waitTime > waitTimeMinutes;
                boolean completedByWindow = endTime <= windowMinutes;

                metrics.completedOrders++;
                if (completedByWindow) {
                    metrics.completedByWindow++;
                }
                if (complaint) {
                    metrics.complaints++;
                }

                metrics.totalWaitMinutes += waitTime;
                metrics.totalTimeMinutes += (endTime - order.getArrivalMinute());
                metrics.maxWaitMinutes = Math.max(metrics.maxWaitMinutes, waitTime);

                SimulationResponse.OrderResult orderResult = new SimulationResponse.OrderResult();
                orderResult.setId(order.getId());
                orderResult.setDrinkType(order.getDrinkType());
                orderResult.setPrepTime(order.getPrepTime());
                orderResult.setPriorityScore(order.getPriorityScore());
                orderResult.setArrivalMinute(order.getArrivalMinute());
                orderResult.setStartMinute(startTime);
                orderResult.setEndMinute(endTime);
                orderResult.setWaitMinutes(waitTime);
                orderResult.setComplaint(complaint);
                orderResult.setCompletedByWindow(completedByWindow);
                metrics.orderResults.add(orderResult);

                baristaAvailable.add(endTime);
                currentTime = startTime;
            }

            if (waiting.isEmpty() && index < orders.size() && currentTime < nextArrival) {
                currentTime = nextArrival;
            }
        }

        return metrics;
    }

    private double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    private static class SimulationConfigDefaults {
        final int testCases;
        final int minOrders;
        final int maxOrders;
        final int baristas;
        final int waitTimeMinutes;
        final String windowStart;
        final String windowEnd;
        final int windowMinutes;
        final long seed;

        SimulationConfigDefaults(SimulationRequest request) {
            this.testCases = request.getTestCases() != null ? request.getTestCases() : 10;
            this.minOrders = request.getMinOrders() != null ? request.getMinOrders() : 200;
            this.maxOrders = request.getMaxOrders() != null ? request.getMaxOrders() : 300;
            this.baristas = request.getBaristas() != null ? request.getBaristas() : 3;
            this.waitTimeMinutes = request.getWaitTimeMinutes() != null ? request.getWaitTimeMinutes() : 10;
            this.windowStart = request.getWindowStart() != null ? request.getWindowStart() : "07:00";
            this.windowEnd = request.getWindowEnd() != null ? request.getWindowEnd() : "10:00";
            this.windowMinutes = calcWindowMinutes(windowStart, windowEnd);
            this.seed = request.getSeed() != null ? request.getSeed() : System.currentTimeMillis();
        }

        private int calcWindowMinutes(String start, String end) {
            LocalTime s = LocalTime.parse(start, TIME_FORMAT);
            LocalTime e = LocalTime.parse(end, TIME_FORMAT);
            return (int) (e.toSecondOfDay() - s.toSecondOfDay()) / 60;
        }
    }
}
