package com.example.droolsdemo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class OrderDiscountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void demoEndpointEvaluatesSampleOrders() throws Exception {
        mockMvc.perform(get("/api/discounts/demo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rulesFired").value(5))
                .andExpect(jsonPath("$.evaluatedOrders.length()").value(6))
                .andExpect(jsonPath("$.discountedOrderIds.length()").value(5));
    }

    @Test
    void evaluateEndpointProcessesPostedOrders() throws Exception {
        String payload = """
                [
                  {
                    "orderId": "ORD-200",
                    "customerTier": "GOLD",
                    "amount": 300.00,
                    "itemCount": 2
                  }
                ]
                """;

        mockMvc.perform(post("/api/discounts/evaluate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rulesFired").value(1))
                .andExpect(jsonPath("$.evaluatedOrders[0].discountPercent").value(15))
                .andExpect(jsonPath("$.evaluatedOrders[0].finalAmount").value(255.00));
    }
}
