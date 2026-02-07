package com.coffeequeue.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Data;

@Entity
@Data
public class Barista {

    @Id
    private Integer id;

    private String name;

    // true = working, false = free
    private boolean busy;

    // Current order being prepared
    private Long currentOrderId;
}
