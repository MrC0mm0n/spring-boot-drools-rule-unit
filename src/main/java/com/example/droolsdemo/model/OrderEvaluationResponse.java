package com.example.droolsdemo.model;

import java.util.List;

public record OrderEvaluationResponse(
        int rulesFired,
        List<Order> evaluatedOrders,
        List<String> discountedOrderIds,
        List<String> auditLog
) {
}
