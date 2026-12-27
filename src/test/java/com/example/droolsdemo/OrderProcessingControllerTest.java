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
class OrderProcessingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void demoEndpointRunsAllThreeRuleUnits() throws Exception {
        mockMvc.perform(get("/api/orders/demo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unitSummaries.length()").value(3))
                .andExpect(jsonPath("$.processedOrders.length()").value(7))
                .andExpect(jsonPath("$.flaggedOrderIds.length()").value(2))
                .andExpect(jsonPath("$.freeShippingOrderIds.length()").value(3));
    }

    @Test
    void processEndpointEvaluatesCustomOrdersThroughPipeline() throws Exception {
        String payload = """
                [
                  {
                    "orderId": "ORD-300",
                    "customerTier": "STANDARD",
                    "amount": 1500.00,
                    "itemCount": 2
                  },
                  {
                    "orderId": "ORD-301",
                    "customerTier": "PLATINUM",
                    "amount": 100.00,
                    "itemCount": 1
                  }
                ]
                """;

        mockMvc.perform(post("/api/orders/process")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unitSummaries.length()").value(3))
                .andExpect(jsonPath("$.processedOrders[0].flaggedForReview").value(true))
                .andExpect(jsonPath("$.processedOrders[0].shippingMethod").value("MANUAL_HOLD"))
                .andExpect(jsonPath("$.processedOrders[1].discountPercent").value(20))
                .andExpect(jsonPath("$.processedOrders[1].shippingMethod").value("FREE_EXPRESS"));
    }
}
