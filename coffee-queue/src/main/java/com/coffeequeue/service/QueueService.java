package com.coffeequeue.service;

import com.coffeequeue.model.Order;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

@Service
public class QueueService {

    // Higher priorityScore = higher priority
    private final PriorityQueue<Order> queue =
            new PriorityQueue<>(Comparator.comparingInt(Order::getPriorityScore).reversed());

    public synchronized void addOrder(Order order) {
        queue.offer(order);
    }

    public synchronized Order poll() {
        return queue.poll();
    }

    public synchronized boolean isEmpty() {
        return queue.isEmpty();
    }

    // For GET /orders/queue
    public synchronized List<Order> snapshot() {
        return queue.stream().toList();
    }
}
