package com.example.orderservice.model;

import lombok.*;

import java.time.LocalDateTime;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@ToString
public class Order {
    private String orderName;
    private LocalDateTime orderDate;
    private OrderStatus orderStatus;
}