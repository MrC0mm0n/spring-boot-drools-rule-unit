package com.example.droolsdemo.controller;

import com.example.droolsdemo.model.CustomerTier;
import com.example.droolsdemo.model.Order;
import com.example.droolsdemo.model.OrderEvaluationResponse;
import com.example.droolsdemo.service.OrderDiscountService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/discounts")
public class OrderDiscountController {

    private final OrderDiscountService orderDiscountService;

    public OrderDiscountController(OrderDiscountService orderDiscountService) {
        this.orderDiscountService = orderDiscountService;
    }

    @PostMapping("/evaluate")
    public OrderEvaluationResponse evaluateOrders(
            @RequestBody List<Order> orders,
            @RequestParam(defaultValue = "500") BigDecimal highValueThreshold) {
        return orderDiscountService.evaluateOrders(orders, highValueThreshold);
    }

    @GetMapping("/demo")
    public OrderEvaluationResponse runDemo() {
        List<Order> sampleOrders = List.of(
                new Order("ORD-101", CustomerTier.PLATINUM, new BigDecimal("200.00"), 2),
                new Order("ORD-102", CustomerTier.GOLD, new BigDecimal("150.00"), 1),
                new Order("ORD-103", CustomerTier.STANDARD, new BigDecimal("600.00"), 3),
                new Order("ORD-104", CustomerTier.STANDARD, new BigDecimal("100.00"), 12),
                new Order("ORD-105", CustomerTier.SILVER, new BigDecimal("80.00"), 1),
                new Order("ORD-106", CustomerTier.STANDARD, new BigDecimal("40.00"), 1)
        );
        return orderDiscountService.evaluateOrders(sampleOrders);
    }
}
