package com.rikkeipay.llm.util;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class LlmCostCalculatorTest {

    @Test
    public void testCalculateCost_Case1() {
        long inputTokens = 15000L;
        long outputTokens = 1200L;
        String model = "gemini-2.5-flash";

        BigDecimal cost = LlmCostCalculator.calculateCost(inputTokens, outputTokens, model);
        String formattedCost = LlmCostCalculator.formatCost(cost);

        System.out.println("=== Test Case 1 ===");
        System.out.println("Input Tokens: " + inputTokens);
        System.out.println("Output Tokens: " + outputTokens);
        System.out.println("Calculated Cost: " + cost.toPlainString());
        System.out.println("Formatted Cost: " + formattedCost);

        BigDecimal expected = new BigDecimal("0.00148500").setScale(8);
        assertEquals(0, expected.compareTo(cost));
        assertEquals("$0.00148500", formattedCost);
    }

    @Test
    public void testCalculateCost_Case2() {
        long inputTokens = 250000L;
        long outputTokens = 45000L;
        String model = "gemini-2.5-flash";

        BigDecimal cost = LlmCostCalculator.calculateCost(inputTokens, outputTokens, model);
        String formattedCost = LlmCostCalculator.formatCost(cost);

        System.out.println("=== Test Case 2 ===");
        System.out.println("Input Tokens: " + inputTokens);
        System.out.println("Output Tokens: " + outputTokens);
        System.out.println("Calculated Cost: " + cost.toPlainString());
        System.out.println("Formatted Cost: " + formattedCost);

        BigDecimal expected = new BigDecimal("0.03225000").setScale(8);
        assertEquals(0, expected.compareTo(cost));
        assertEquals("$0.03225000", formattedCost);
    }
}