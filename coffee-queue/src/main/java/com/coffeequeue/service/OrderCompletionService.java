package com.coffeequeue.service;

import com.coffeequeue.model.Barista;
import com.coffeequeue.model.Order;
import com.coffeequeue.repository.BaristaRepository;
import com.coffeequeue.repository.OrderRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class OrderCompletionService {

    private final OrderRepository orderRepository;
    private final BaristaRepository baristaRepository;

    public OrderCompletionService(OrderRepository orderRepository,
                                  BaristaRepository baristaRepository) {
        this.orderRepository = orderRepository;
        this.baristaRepository = baristaRepository;
    }

    // 🔥 YAHI PE ADD KARNA HAI
    @Async("taskExecutor")
    public void completeOrderAfterDelay(Order order, Barista barista) {

        System.out.println("⏳ Starting prep timer for order " + order.getId());

        try {
            Thread.sleep(order.getPrepTime() * 5 * 1000L);

            // minutes
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        order.setStatus("DONE");
        orderRepository.save(order);

        barista.setBusy(false);
        barista.setCurrentOrderId(null);
        baristaRepository.save(barista);

        System.out.println("✅ Order " + order.getId() + " COMPLETED");
    }
}
