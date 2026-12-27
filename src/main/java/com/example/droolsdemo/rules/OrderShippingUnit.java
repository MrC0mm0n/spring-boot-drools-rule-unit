package com.example.droolsdemo.rules;

import com.example.droolsdemo.model.Order;
import org.drools.ruleunits.api.DataSource;
import org.drools.ruleunits.api.DataStore;
import org.drools.ruleunits.api.RuleUnitData;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class OrderShippingUnit implements RuleUnitData {

    private final DataStore<Order> orders;
    private final BigDecimal freeShippingThreshold;
    private final BigDecimal standardShippingFee;
    private final BigDecimal expressShippingFee;
    private final List<String> auditLog = new ArrayList<>();

    public OrderShippingUnit() {
        this(
                DataSource.createStore(),
                BigDecimal.valueOf(250),
                new BigDecimal("12.00"),
                new BigDecimal("25.00")
        );
    }

    public OrderShippingUnit(
            DataStore<Order> orders,
            BigDecimal freeShippingThreshold,
            BigDecimal standardShippingFee,
            BigDecimal expressShippingFee) {
        this.orders = orders;
        this.freeShippingThreshold = freeShippingThreshold;
        this.standardShippingFee = standardShippingFee;
        this.expressShippingFee = expressShippingFee;
    }

    public DataStore<Order> getOrders() {
        return orders;
    }

    public BigDecimal getFreeShippingThreshold() {
        return freeShippingThreshold;
    }

    public BigDecimal getStandardShippingFee() {
        return standardShippingFee;
    }

    public BigDecimal getExpressShippingFee() {
        return expressShippingFee;
    }

    public List<String> getAuditLog() {
        return auditLog;
    }
}
