package com.example.droolsdemo.rules;

import com.example.droolsdemo.model.Order;
import org.drools.ruleunits.api.DataSource;
import org.drools.ruleunits.api.DataStore;
import org.drools.ruleunits.api.RuleUnitData;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class OrderFraudCheckUnit implements RuleUnitData {

    private final DataStore<Order> orders;
    private final BigDecimal highRiskAmountThreshold;
    private final int highRiskItemThreshold;
    private final List<String> auditLog = new ArrayList<>();

    public OrderFraudCheckUnit() {
        this(DataSource.createStore(), BigDecimal.valueOf(1000), 50);
    }

    public OrderFraudCheckUnit(
            DataStore<Order> orders,
            BigDecimal highRiskAmountThreshold,
            int highRiskItemThreshold) {
        this.orders = orders;
        this.highRiskAmountThreshold = highRiskAmountThreshold;
        this.highRiskItemThreshold = highRiskItemThreshold;
    }

    public DataStore<Order> getOrders() {
        return orders;
    }

    public BigDecimal getHighRiskAmountThreshold() {
        return highRiskAmountThreshold;
    }

    public int getHighRiskItemThreshold() {
        return highRiskItemThreshold;
    }

    public List<String> getAuditLog() {
        return auditLog;
    }
}
