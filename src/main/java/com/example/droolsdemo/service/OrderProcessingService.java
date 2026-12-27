package com.example.droolsdemo.service;

import com.example.droolsdemo.model.Order;
import com.example.droolsdemo.model.OrderPipelineResponse;
import com.example.droolsdemo.model.RuleUnitExecutionSummary;
import com.example.droolsdemo.rules.OrderDiscountUnit;
import com.example.droolsdemo.rules.OrderFraudCheckUnit;
import com.example.droolsdemo.rules.OrderShippingUnit;
import org.drools.ruleunits.api.DataSource;
import org.drools.ruleunits.api.DataStore;
import org.drools.ruleunits.api.RuleUnitInstance;
import org.drools.ruleunits.api.RuleUnitProvider;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
public class OrderProcessingService {

    private static final BigDecimal DEFAULT_HIGH_VALUE_THRESHOLD = BigDecimal.valueOf(500);
    private static final BigDecimal DEFAULT_HIGH_RISK_AMOUNT_THRESHOLD = BigDecimal.valueOf(1000);
    private static final int DEFAULT_HIGH_RISK_ITEM_THRESHOLD = 50;
    private static final BigDecimal DEFAULT_FREE_SHIPPING_THRESHOLD = BigDecimal.valueOf(250);
    private static final BigDecimal DEFAULT_STANDARD_SHIPPING_FEE = new BigDecimal("12.00");
    private static final BigDecimal DEFAULT_EXPRESS_SHIPPING_FEE = new BigDecimal("25.00");

    public OrderPipelineResponse processOrders(List<Order> orders) {
        DataStore<Order> sharedStore = DataSource.createStore();
        orders.forEach(order -> {
            order.recalculateAmounts();
            sharedStore.add(order);
        });

        // 1. Discount Rule Unit
        OrderDiscountUnit discountUnit = new OrderDiscountUnit(sharedStore, DEFAULT_HIGH_VALUE_THRESHOLD);
        int discountRulesFired;
        List<String> discountedOrderIds;
        try (RuleUnitInstance<OrderDiscountUnit> instance =
                     RuleUnitProvider.get().createRuleUnitInstance(discountUnit)) {
            discountRulesFired = instance.fire();
            discountedOrderIds = extractOrderIds(instance.executeQuery("FindDiscountedOrders").toList());
        }

        // 2. Fraud Check Rule Unit
        OrderFraudCheckUnit fraudUnit = new OrderFraudCheckUnit(
                sharedStore,
                DEFAULT_HIGH_RISK_AMOUNT_THRESHOLD,
                DEFAULT_HIGH_RISK_ITEM_THRESHOLD
        );
        int fraudRulesFired;
        List<String> flaggedOrderIds;
        try (RuleUnitInstance<OrderFraudCheckUnit> instance =
                     RuleUnitProvider.get().createRuleUnitInstance(fraudUnit)) {
            fraudRulesFired = instance.fire();
            flaggedOrderIds = extractOrderIds(instance.executeQuery("FindFlaggedOrders").toList());
        }

        // 3. Shipping Rule Unit (depends on finalAmount & flaggedForReview from prior units)
        OrderShippingUnit shippingUnit = new OrderShippingUnit(
                sharedStore,
                DEFAULT_FREE_SHIPPING_THRESHOLD,
                DEFAULT_STANDARD_SHIPPING_FEE,
                DEFAULT_EXPRESS_SHIPPING_FEE
        );
        int shippingRulesFired;
        List<String> freeShippingOrderIds;
        try (RuleUnitInstance<OrderShippingUnit> instance =
                     RuleUnitProvider.get().createRuleUnitInstance(shippingUnit)) {
            shippingRulesFired = instance.fire();
            freeShippingOrderIds = extractOrderIds(instance.executeQuery("FindFreeShippingOrders").toList());
        }

        List<RuleUnitExecutionSummary> summaries = List.of(
                new RuleUnitExecutionSummary("OrderDiscountUnit", discountRulesFired, discountUnit.getAuditLog()),
                new RuleUnitExecutionSummary("OrderFraudCheckUnit", fraudRulesFired, fraudUnit.getAuditLog()),
                new RuleUnitExecutionSummary("OrderShippingUnit", shippingRulesFired, shippingUnit.getAuditLog())
        );

        int totalRulesFired = discountRulesFired + fraudRulesFired + shippingRulesFired;

        return new OrderPipelineResponse(
                totalRulesFired,
                summaries,
                orders,
                discountedOrderIds,
                flaggedOrderIds,
                freeShippingOrderIds
        );
    }

    private List<String> extractOrderIds(List<Map<String, Object>> queryResults) {
        return queryResults.stream()
                .map(row -> (Order) row.get("$o"))
                .map(Order::getOrderId)
                .toList();
    }
}
