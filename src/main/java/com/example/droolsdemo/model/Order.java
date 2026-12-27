package com.example.droolsdemo.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Order {

    private String orderId;
    private CustomerTier customerTier = CustomerTier.STANDARD;
    private BigDecimal amount = BigDecimal.ZERO;
    private int itemCount;
    private int discountPercent;
    private BigDecimal discountAmount = BigDecimal.ZERO;
    private BigDecimal finalAmount = BigDecimal.ZERO;
    private String appliedReason;
    private RiskLevel riskLevel = RiskLevel.LOW;
    private boolean flaggedForReview;
    private String riskReason;
    private ShippingMethod shippingMethod = ShippingMethod.STANDARD;
    private BigDecimal shippingCost = BigDecimal.ZERO;

    public Order() {
    }

    public Order(String orderId, CustomerTier customerTier, BigDecimal amount, int itemCount) {
        this.orderId = orderId;
        this.customerTier = customerTier != null ? customerTier : CustomerTier.STANDARD;
        this.amount = amount != null ? amount : BigDecimal.ZERO;
        this.itemCount = itemCount;
        recalculateAmounts();
    }

    public void applyDiscount(int percent, String reason) {
        if (percent > this.discountPercent) {
            this.discountPercent = percent;
            this.appliedReason = reason;
            recalculateAmounts();
        }
    }

    public void recalculateAmounts() {
        BigDecimal safeAmount = this.amount != null ? this.amount : BigDecimal.ZERO;
        this.discountAmount = safeAmount
                .multiply(BigDecimal.valueOf(this.discountPercent))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        this.finalAmount = safeAmount.subtract(this.discountAmount).setScale(2, RoundingMode.HALF_UP);
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public CustomerTier getCustomerTier() {
        return customerTier;
    }

    public void setCustomerTier(CustomerTier customerTier) {
        this.customerTier = customerTier;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
        recalculateAmounts();
    }

    public int getItemCount() {
        return itemCount;
    }

    public void setItemCount(int itemCount) {
        this.itemCount = itemCount;
    }

    public int getDiscountPercent() {
        return discountPercent;
    }

    public void setDiscountPercent(int discountPercent) {
        this.discountPercent = discountPercent;
        recalculateAmounts();
    }

    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(BigDecimal discountAmount) {
        this.discountAmount = discountAmount;
    }

    public BigDecimal getFinalAmount() {
        return finalAmount;
    }

    public void setFinalAmount(BigDecimal finalAmount) {
        this.finalAmount = finalAmount;
    }

    public String getAppliedReason() {
        return appliedReason;
    }

    public void setAppliedReason(String appliedReason) {
        this.appliedReason = appliedReason;
    }

    public void flagRisk(RiskLevel level, String reason) {
        if (level.ordinal() >= this.riskLevel.ordinal()) {
            this.riskLevel = level;
            this.riskReason = reason;
            this.flaggedForReview = level == RiskLevel.HIGH;
        }
    }

    public RiskLevel getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(RiskLevel riskLevel) {
        this.riskLevel = riskLevel;
    }

    public boolean isFlaggedForReview() {
        return flaggedForReview;
    }

    public void setFlaggedForReview(boolean flaggedForReview) {
        this.flaggedForReview = flaggedForReview;
    }

    public String getRiskReason() {
        return riskReason;
    }

    public void setRiskReason(String riskReason) {
        this.riskReason = riskReason;
    }

    public ShippingMethod getShippingMethod() {
        return shippingMethod;
    }

    public void setShippingMethod(ShippingMethod shippingMethod) {
        this.shippingMethod = shippingMethod;
    }

    public BigDecimal getShippingCost() {
        return shippingCost;
    }

    public void setShippingCost(BigDecimal shippingCost) {
        this.shippingCost = shippingCost;
    }
}
