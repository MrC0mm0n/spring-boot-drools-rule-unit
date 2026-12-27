package com.example.droolsdemo.rules;

import com.example.droolsdemo.model.Order;
import org.drools.ruleunits.api.DataSource;
import org.drools.ruleunits.api.DataStore;
import org.drools.ruleunits.api.RuleUnitData;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class OrderDiscountUnit implements RuleUnitData {

    private final DataStore<Order> orders;
    private final BigDecimal highValueThreshold;
    private final List<String> auditLog = new ArrayList<>();

    public OrderDiscountUnit() {
        this(DataSource.createStore(), BigDecimal.valueOf(500));
    }

    public OrderDiscountUnit(DataStore<Order> orders, BigDecimal highValueThreshold) {
        this.orders = orders;
        this.highValueThreshold = highValueThreshold;
    }

    public DataStore<Order> getOrders() {
        return orders;
    }

    public BigDecimal getHighValueThreshold() {
        return highValueThreshold;
    }

    public List<String> getAuditLog() {
        return auditLog;
    }
}
