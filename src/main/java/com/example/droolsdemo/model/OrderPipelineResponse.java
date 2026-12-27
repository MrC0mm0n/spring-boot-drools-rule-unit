package com.example.droolsdemo.model;

import java.util.List;

public record OrderPipelineResponse(
        int totalRulesFired,
        List<RuleUnitExecutionSummary> unitSummaries,
        List<Order> processedOrders,
        List<String> discountedOrderIds,
        List<String> flaggedOrderIds,
        List<String> freeShippingOrderIds
) {
}
