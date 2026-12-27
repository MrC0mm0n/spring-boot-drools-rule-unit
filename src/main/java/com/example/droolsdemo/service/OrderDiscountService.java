package com.example.droolsdemo.service;

import com.example.droolsdemo.model.Order;
import com.example.droolsdemo.model.OrderEvaluationResponse;
import com.example.droolsdemo.rules.OrderDiscountUnit;
import org.drools.ruleunits.api.DataSource;
import org.drools.ruleunits.api.DataStore;
import org.drools.ruleunits.api.RuleUnitInstance;
import org.drools.ruleunits.api.RuleUnitProvider;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
public class OrderDiscountService {

    private static final BigDecimal DEFAULT_HIGH_VALUE_THRESHOLD = BigDecimal.valueOf(500);

    public OrderEvaluationResponse evaluateOrders(List<Order> orders) {
        return evaluateOrders(orders, DEFAULT_HIGH_VALUE_THRESHOLD);
    }

    public OrderEvaluationResponse evaluateOrders(List<Order> orders, BigDecimal highValueThreshold) {
        DataStore<Order> orderStore = DataSource.createStore();
        orders.forEach(order -> {
            order.recalculateAmounts();
            orderStore.add(order);
        });

        OrderDiscountUnit unit = new OrderDiscountUnit(orderStore, highValueThreshold);

        try (RuleUnitInstance<OrderDiscountUnit> instance =
                     RuleUnitProvider.get().createRuleUnitInstance(unit)) {
            int rulesFired = instance.fire();

            List<Map<String, Object>> queryResults = instance.executeQuery("FindDiscountedOrders").toList();
            List<String> discountedOrderIds = queryResults.stream()
                    .map(row -> (Order) row.get("$o"))
                    .map(Order::getOrderId)
                    .toList();

            return new OrderEvaluationResponse(
                    rulesFired,
                    orders,
                    discountedOrderIds,
                    unit.getAuditLog()
            );
        }
    }
}
