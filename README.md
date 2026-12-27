# Spring Boot + Drools Rule Unit Demo

A minimal Spring Boot demo project showcasing **Drools 10 Rule Units** (`drools-ruleunits-engine`) with an order discount evaluation REST API.

## Tech Stack

- Java 21
- Spring Boot 3.5.0
- Drools 10.1.0 (`drools-ruleunits-engine`, `drools-model-compiler`, `drools-wiring-dynamic`)
- Maven

## Project Structure

- `OrderDiscountUnit` (`src/main/java/com/example/droolsdemo/rules/OrderDiscountUnit.java`) — `RuleUnitData` containing a typed `DataStore<Order>`, a configurable `highValueThreshold`, and an `auditLog`.
- `OrderDiscountUnit.drl` (`src/main/resources/com/example/droolsdemo/rules/OrderDiscountUnit.drl`) — Rules using OOPath expressions (`/orders[...]`), `salience`, `modify`, and a `FindDiscountedOrders` query.
- `OrderDiscountService` — Creates a `RuleUnitInstance`, fires rules, and executes the `FindDiscountedOrders` query.
- `OrderDiscountController` — Exposes `/api/discounts/demo` and `/api/discounts/evaluate`.

## Running the App

```bash
mvn spring-boot:run
```

## Endpoints

### Run built-in demo

```bash
curl http://localhost:8080/api/discounts/demo
```

### Evaluate custom orders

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
