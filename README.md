# Spring Boot + Drools Rule Unit Demo

A Spring Boot demo project showcasing **multiple Drools 10 Rule Units** (`drools-ruleunits-engine`) orchestrated sequentially over a shared `DataStore<Order>`.

## Tech Stack

- Java 21
- Spring Boot 3.5.0
- Drools 10.1.0 (`drools-ruleunits-engine`, `drools-model-compiler`, `drools-wiring-dynamic`)
- Maven

## Rule Units

1. **`OrderDiscountUnit`** (`OrderDiscountUnit.drl`)
   - Evaluates loyalty (`PLATINUM` 20%, `GOLD` 15%, `SILVER` 5%), high-value (12%), and bulk item (10+) discounts.
   - Exposes query `FindDiscountedOrders`.
2. **`OrderFraudCheckUnit`** (`OrderFraudCheckUnit.drl`)
   - Flags `STANDARD` orders >= `$1000` or any order with `>= 50` items as `HIGH` risk (`flaggedForReview = true`).
   - Marks high-value loyalty orders as `MEDIUM` risk for light monitoring.
   - Exposes query `FindFlaggedOrders`.
3. **`OrderShippingUnit`** (`OrderShippingUnit.drl`)
   - Consumes the updated `finalAmount` and `flaggedForReview` state from the previous units.
   - Places flagged orders on `MANUAL_HOLD`, grants `FREE_EXPRESS` to `PLATINUM` or orders with `finalAmount >= $250`, assigns `EXPRESS` (`$25.00`) to `GOLD`, and `STANDARD` (`$12.00`) otherwise.
   - Exposes query `FindFreeShippingOrders`.

`OrderProcessingService` runs all three rule units in sequence over a shared `DataStore<Order>` and returns per-unit execution summaries (`rulesFired` and `auditLog`).

## Running the App

```bash
mvn spring-boot:run
```

## Endpoints

### Multi-unit pipeline (all 3 Rule Units)

```bash
curl http://localhost:8080/api/orders/demo
```

```bash
curl -X POST http://localhost:8080/api/orders/process \
  -H "Content-Type: application/json" \
  -d '[
    {"orderId": "ORD-300", "customerTier": "STANDARD", "amount": 1500.00, "itemCount": 2},
    {"orderId": "ORD-301", "customerTier": "PLATINUM", "amount": 100.00, "itemCount": 1}
  ]'
```

### Discount unit only

```bash
curl http://localhost:8080/api/discounts/demo
```

```bash
curl -X POST "http://localhost:8080/api/discounts/evaluate?highValueThreshold=500" \
  -H "Content-Type: application/json" \
  -d '[
    {"orderId": "ORD-200", "customerTier": "GOLD", "amount": 300.00, "itemCount": 2},
    {"orderId": "ORD-201", "customerTier": "STANDARD", "amount": 600.00, "itemCount": 1}
  ]'
```

## Running Tests

```bash
mvn test
```
