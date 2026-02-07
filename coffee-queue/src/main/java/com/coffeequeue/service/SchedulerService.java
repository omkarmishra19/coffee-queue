package com.coffeequeue.service;

import com.coffeequeue.model.Barista;
import com.coffeequeue.model.Order;
import com.coffeequeue.repository.BaristaRepository;
import com.coffeequeue.repository.OrderRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SchedulerService {

    private final QueueService queueService;
    private final BaristaRepository baristaRepository;
    private final OrderRepository orderRepository;
    private final OrderCompletionService orderCompletionService;

    public SchedulerService(
            QueueService queueService,
            BaristaRepository baristaRepository,
            OrderRepository orderRepository,
            OrderCompletionService orderCompletionService
    ) {
        this.queueService = queueService;
        this.baristaRepository = baristaRepository;
        this.orderRepository = orderRepository;
        this.orderCompletionService = orderCompletionService;
    }

    // Runs every 3 seconds
    @Scheduled(fixedRate = 3000)
    public void assignOrders() {

        System.out.println("Scheduler running...");

        if (queueService.isEmpty()) {
            System.out.println("Queue empty");
            return;
        }

        List<Barista> freeBaristas = baristaRepository.findByBusyFalse();

        for (Barista barista : freeBaristas) {

            if (queueService.isEmpty()) break;

            Order order = queueService.poll();
            if (order == null) return;

            // Assign order
            order.setStatus("IN_PROGRESS");
            order.setAssignedBarista(barista.getId());
            orderRepository.save(order);

            // Update barista
            barista.setBusy(true);
            barista.setCurrentOrderId(order.getId());
            baristaRepository.save(barista);

            // Kick off async completion to free the barista when done
            orderCompletionService.completeOrderAfterDelay(order, barista);

            System.out.println(
                    "Assigned Order " + order.getId() +
                            " to Barista " + barista.getName()
            );
        }
    }
}
