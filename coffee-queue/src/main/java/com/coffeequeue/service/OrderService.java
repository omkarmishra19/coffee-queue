package com.coffeequeue.service;

import com.coffeequeue.dto.CreateOrderRequest;
import com.coffeequeue.model.Order;
import com.coffeequeue.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final QueueService queueService;

    public Order createOrder(CreateOrderRequest request) {

        System.out.println("createOrder HIT");

        Order order = new Order();
        order.setCustomerName(request.getCustomerName());
        String drinkType = request.getDrinkType() == null ? "" : request.getDrinkType().trim();
        order.setDrinkType(drinkType);
        order.setArrivalTime(LocalDateTime.now());
        order.setStatus("WAITING");

        applyMenuDefaults(order);

        Order savedOrder = orderRepository.save(order);

        System.out.println("Saved order id = " + savedOrder.getId());

        queueService.addOrder(savedOrder);

        System.out.println("Order added to queue: " + savedOrder.getId());

        return savedOrder;
    }

    private void applyMenuDefaults(Order order) {
        String key = order.getDrinkType() == null ? "" : order.getDrinkType().trim().toLowerCase();

        switch (key) {
            case "cold brew":
                order.setPrepTime(1);
                order.setPriorityScore(25);
                order.setPrice(120);
                break;
            case "espresso":
                order.setPrepTime(2);
                order.setPriorityScore(20);
                order.setPrice(150);
                break;
            case "americano":
                order.setPrepTime(2);
                order.setPriorityScore(15);
                order.setPrice(140);
                break;
            case "cappuccino":
                order.setPrepTime(4);
                order.setPriorityScore(20);
                order.setPrice(180);
                break;
            case "latte":
                order.setPrepTime(4);
                order.setPriorityScore(12);
                order.setPrice(200);
                break;
            case "specialty":
            case "mocha":
            case "specialty mocha":
            case "specialty (mocha)":
                order.setPrepTime(6);
                order.setPriorityScore(8);
                order.setPrice(250);
                break;
            default:
                // Fallback to a sensible default if drink type is unknown
                order.setPrepTime(3);
                order.setPriorityScore(10);
                order.setPrice(160);
                break;
        }
    }
}
