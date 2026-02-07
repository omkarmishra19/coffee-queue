package com.coffeequeue.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "orders")
@Data
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Customer name (for UI clarity)
    private String customerName;

    // Cold Brew, Espresso, etc.
    private String drinkType;

    // Preparation time in minutes
    private int prepTime;

    // Price in INR
    private int price;

    // Order arrival time
    private LocalDateTime arrivalTime;

    // WAITING, IN_PROGRESS, DONE
    private String status;

    // Which barista is handling this order
    private Integer assignedBarista;

    // Calculated priority score
    private int priorityScore;
}
