package com.example.droolsdemo.model;

import java.util.List;

public record RuleUnitExecutionSummary(
        String unitName,
        int rulesFired,
        List<String> auditLog
) {
}
