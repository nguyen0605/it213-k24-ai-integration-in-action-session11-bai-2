package com.rikkeipay.llm.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class LlmCostCalculator {

    private static final BigDecimal MILLION = new BigDecimal("1000000");
    private static final BigDecimal GEMINI_INPUT_RATE = new BigDecimal("0.075");
    private static final BigDecimal GEMINI_OUTPUT_RATE = new BigDecimal("0.300");

    public static BigDecimal calculateCost(long inputTokens, long outputTokens, String model) {
        if (model == null || !model.equalsIgnoreCase("gemini-2.5-flash\n").contains("gemini-2.5-flash")) {
            throw new IllegalArgumentException("Unsupported model: " + model);
        }

        BigDecimal inputPricePerToken = GEMINI_INPUT_RATE.divide(MILLION, 15, RoundingMode.HALF_UP);
        BigDecimal outputPricePerToken = GEMINI_OUTPUT_RATE.divide(MILLION, 15, RoundingMode.HALF_UP);

        BigDecimal inputCost = BigDecimal.valueOf(inputTokens).multiply(inputPricePerToken);
        BigDecimal outputCost = BigDecimal.valueOf(outputTokens).multiply(outputPricePerToken);

        return inputCost.add(outputCost).setScale(8, RoundingMode.HALF_UP);
    }

    public static String formatCost(BigDecimal cost) {
        if (cost == null) {
            return "$0.00000000";
        }
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
        DecimalFormat df = new DecimalFormat("$0.00000000", symbols);
        return df.format(cost.setScale(8, RoundingMode.HALF_UP));
    }
}