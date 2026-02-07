package com.coffeequeue.controller;

import com.coffeequeue.dto.CreateOrderRequest;
import com.coffeequeue.model.Order;
import com.coffeequeue.repository.OrderRepository;
import com.coffeequeue.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
@CrossOrigin
public class OrderController {

    private final OrderService orderService;
    private final OrderRepository orderRepository;

    // Create new order
    @PostMapping
    public Order createOrder(@RequestBody CreateOrderRequest request) {
        return orderService.createOrder(request);
    }

    // View live queue (waiting + in progress)
    @GetMapping("/queue")
    public List<Order> getQueue() {
        return orderRepository.findByStatusInOrderByArrivalTimeAsc(
                Arrays.asList("WAITING", "IN_PROGRESS")
        );
    }
}
