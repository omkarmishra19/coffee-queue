package com.coffeequeue.dto;

import lombok.Data;

@Data
public class CreateOrderRequest {
    private String customerName;
    private String drinkType;
}
