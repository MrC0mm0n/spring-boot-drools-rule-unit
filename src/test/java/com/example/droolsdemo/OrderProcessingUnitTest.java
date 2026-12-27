package com.example.droolsdemo;

import com.example.droolsdemo.model.CustomerTier;
import com.example.droolsdemo.model.Order;
import com.example.droolsdemo.model.OrderPipelineResponse;
import com.example.droolsdemo.model.RiskLevel;
import com.example.droolsdemo.model.ShippingMethod;
import com.example.droolsdemo.service.OrderProcessingService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class OrderProcessingUnitTest {

    private final OrderProcessingService service = new OrderProcessingService();

    @Test
    void executesAllThreeRuleUnitsInSequence() {
        Order platinum = new Order("ORD-1", CustomerTier.PLATINUM, new BigDecimal("200.00"), 2);
        Order goldSmall = new Order("ORD-2", CustomerTier.GOLD, new BigDecimal("150.00"), 1);
        Order highRiskStandard = new Order("ORD-3", CustomerTier.STANDARD, new BigDecimal("1200.00"), 3);
        Order highValueGold = new Order("ORD-4", CustomerTier.GOLD, new BigDecimal("1100.00"), 4);
        Order bulkFraud = new Order("ORD-5", CustomerTier.STANDARD, new BigDecimal("100.00"), 60);
        Order silverSmall = new Order("ORD-6", CustomerTier.SILVER, new BigDecimal("80.00"), 1);
        Order standardHighFinal = new Order("ORD-7", CustomerTier.STANDARD, new BigDecimal("300.00"), 2);

        OrderPipelineResponse response = service.processOrders(
                List.of(platinum, goldSmall, highRiskStandard, highValueGold, bulkFraud, silverSmall, standardHighFinal)
        );

        assertThat(response.unitSummaries()).hasSize(3);
        assertThat(response.unitSummaries().get(0).unitName()).isEqualTo("OrderDiscountUnit");
        assertThat(response.unitSummaries().get(1).unitName()).isEqualTo("OrderFraudCheckUnit");
        assertThat(response.unitSummaries().get(2).unitName()).isEqualTo("OrderShippingUnit");

        // Platinum: 20% discount, LOW risk, FREE_EXPRESS shipping
        assertThat(platinum.getDiscountPercent()).isEqualTo(20);
        assertThat(platinum.getFinalAmount()).isEqualByComparingTo("160.00");
        assertThat(platinum.getRiskLevel()).isEqualTo(RiskLevel.LOW);
        assertThat(platinum.getShippingMethod()).isEqualTo(ShippingMethod.FREE_EXPRESS);
        assertThat(platinum.getShippingCost()).isEqualByComparingTo("0.00");

        // Gold small: 15% discount, LOW risk, EXPRESS shipping ($25.00)
        assertThat(goldSmall.getDiscountPercent()).isEqualTo(15);
        assertThat(goldSmall.getFinalAmount()).isEqualByComparingTo("127.50");
        assertThat(goldSmall.getShippingMethod()).isEqualTo(ShippingMethod.EXPRESS);
        assertThat(goldSmall.getShippingCost()).isEqualByComparingTo("25.00");

        // High-risk standard: 12% discount, HIGH risk (flagged), MANUAL_HOLD
        assertThat(highRiskStandard.getDiscountPercent()).isEqualTo(12);
        assertThat(highRiskStandard.getRiskLevel()).isEqualTo(RiskLevel.HIGH);
        assertThat(highRiskStandard.isFlaggedForReview()).isTrue();
        assertThat(highRiskStandard.getShippingMethod()).isEqualTo(ShippingMethod.MANUAL_HOLD);

        // High-value Gold: 15% discount, MEDIUM risk (not flagged), FREE_EXPRESS
        assertThat(highValueGold.getDiscountPercent()).isEqualTo(15);
        assertThat(highValueGold.getRiskLevel()).isEqualTo(RiskLevel.MEDIUM);
        assertThat(highValueGold.isFlaggedForReview()).isFalse();
        assertThat(highValueGold.getShippingMethod()).isEqualTo(ShippingMethod.FREE_EXPRESS);

        // Excessive quantity standard: 10% bulk discount, HIGH risk (flagged), MANUAL_HOLD
        assertThat(bulkFraud.getDiscountPercent()).isEqualTo(10);
        assertThat(bulkFraud.getRiskLevel()).isEqualTo(RiskLevel.HIGH);
        assertThat(bulkFraud.isFlaggedForReview()).isTrue();
        assertThat(bulkFraud.getShippingMethod()).isEqualTo(ShippingMethod.MANUAL_HOLD);

        // Silver small: 5% discount, LOW risk, STANDARD shipping ($12.00)
        assertThat(silverSmall.getDiscountPercent()).isEqualTo(5);
        assertThat(silverSmall.getShippingMethod()).isEqualTo(ShippingMethod.STANDARD);
        assertThat(silverSmall.getShippingCost()).isEqualByComparingTo("12.00");

        // Standard with finalAmount 300 (>= 250): 0% discount, LOW risk, FREE_EXPRESS
        assertThat(standardHighFinal.getDiscountPercent()).isEqualTo(0);
        assertThat(standardHighFinal.getShippingMethod()).isEqualTo(ShippingMethod.FREE_EXPRESS);

        assertThat(response.discountedOrderIds())
                .containsExactlyInAnyOrder("ORD-1", "ORD-2", "ORD-3", "ORD-4", "ORD-5", "ORD-6");
        assertThat(response.flaggedOrderIds())
                .containsExactlyInAnyOrder("ORD-3", "ORD-5");
        assertThat(response.freeShippingOrderIds())
                .containsExactlyInAnyOrder("ORD-1", "ORD-4", "ORD-7");
    }
}
