package com.example.droolsdemo.controller;

import com.example.droolsdemo.model.CustomerTier;
import com.example.droolsdemo.model.Order;
import com.example.droolsdemo.model.OrderPipelineResponse;
import com.example.droolsdemo.service.OrderProcessingService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderProcessingController {

    private final OrderProcessingService orderProcessingService;

    public OrderProcessingController(OrderProcessingService orderProcessingService) {
        this.orderProcessingService = orderProcessingService;
    }

    @PostMapping("/process")
    public OrderPipelineResponse processOrders(@RequestBody List<Order> orders) {
        return orderProcessingService.processOrders(orders);
    }

    @GetMapping("/demo")
    public OrderPipelineResponse runDemo() {
        List<Order> sampleOrders = List.of(
                new Order("ORD-101", CustomerTier.PLATINUM, new BigDecimal("200.00"), 2),
                new Order("ORD-102", CustomerTier.GOLD, new BigDecimal("150.00"), 1),
                new Order("ORD-103", CustomerTier.STANDARD, new BigDecimal("1200.00"), 3),
                new Order("ORD-104", CustomerTier.GOLD, new BigDecimal("1100.00"), 4),
                new Order("ORD-105", CustomerTier.STANDARD, new BigDecimal("100.00"), 60),
                new Order("ORD-106", CustomerTier.SILVER, new BigDecimal("80.00"), 1),
                new Order("ORD-107", CustomerTier.STANDARD, new BigDecimal("300.00"), 2)
        );
        return orderProcessingService.processOrders(sampleOrders);
    }
}
