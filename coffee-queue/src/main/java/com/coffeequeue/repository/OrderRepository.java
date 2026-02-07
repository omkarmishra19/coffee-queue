package com.coffeequeue.repository;

import com.coffeequeue.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByStatusOrderByArrivalTimeAsc(String status);

    List<Order> findByStatusInOrderByArrivalTimeAsc(List<String> statuses);
}
