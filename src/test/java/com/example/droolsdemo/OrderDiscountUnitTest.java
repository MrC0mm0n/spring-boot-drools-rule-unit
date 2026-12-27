package com.example.droolsdemo;

import com.example.droolsdemo.model.CustomerTier;
import com.example.droolsdemo.model.Order;
import com.example.droolsdemo.model.OrderEvaluationResponse;
import com.example.droolsdemo.service.OrderDiscountService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class OrderDiscountUnitTest {

    private final OrderDiscountService service = new OrderDiscountService();

    @Test
    void appliesBestEligibleDiscountForEachOrder() {
        Order platinum = new Order("ORD-1", CustomerTier.PLATINUM, new BigDecimal("200.00"), 12);
        Order gold = new Order("ORD-2", CustomerTier.GOLD, new BigDecimal("600.00"), 1);
        Order highValue = new Order("ORD-3", CustomerTier.STANDARD, new BigDecimal("500.00"), 2);
        Order bulk = new Order("ORD-4", CustomerTier.SILVER, new BigDecimal("100.00"), 10);
        Order silver = new Order("ORD-5", CustomerTier.SILVER, new BigDecimal("100.00"), 2);
        Order standard = new Order("ORD-6", CustomerTier.STANDARD, new BigDecimal("50.00"), 1);

        OrderEvaluationResponse response = service.evaluateOrders(
                List.of(platinum, gold, highValue, bulk, silver, standard));

        assertThat(response.rulesFired()).isEqualTo(5);

        assertThat(platinum.getDiscountPercent()).isEqualTo(20);
        assertThat(platinum.getFinalAmount()).isEqualByComparingTo("160.00");

        assertThat(gold.getDiscountPercent()).isEqualTo(15);
        assertThat(gold.getFinalAmount()).isEqualByComparingTo("510.00");

        assertThat(highValue.getDiscountPercent()).isEqualTo(12);
        assertThat(highValue.getFinalAmount()).isEqualByComparingTo("440.00");

        assertThat(bulk.getDiscountPercent()).isEqualTo(10);
        assertThat(bulk.getFinalAmount()).isEqualByComparingTo("90.00");

        assertThat(silver.getDiscountPercent()).isEqualTo(5);
        assertThat(silver.getFinalAmount()).isEqualByComparingTo("95.00");

        assertThat(standard.getDiscountPercent()).isEqualTo(0);
        assertThat(standard.getFinalAmount()).isEqualByComparingTo("50.00");

        assertThat(response.discountedOrderIds())
                .containsExactlyInAnyOrder("ORD-1", "ORD-2", "ORD-3", "ORD-4", "ORD-5");
        assertThat(response.auditLog()).hasSize(5);
    }

    @Test
    void respectsCustomHighValueThreshold() {
        Order order = new Order("ORD-99", CustomerTier.STANDARD, new BigDecimal("250.00"), 1);

        OrderEvaluationResponse response = service.evaluateOrders(List.of(order), new BigDecimal("200.00"));

        assertThat(response.rulesFired()).isEqualTo(1);
        assertThat(order.getDiscountPercent()).isEqualTo(12);
        assertThat(order.getFinalAmount()).isEqualByComparingTo("220.00");
    }
}
