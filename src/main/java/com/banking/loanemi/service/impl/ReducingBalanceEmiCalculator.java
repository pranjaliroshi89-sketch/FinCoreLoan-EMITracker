package com.banking.loanemi.service.impl;

import com.banking.loanemi.service.EmiCalculator;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

/**
 * Polymorphic implementation of EmiCalculator using the standard reducing-balance formula:
 * EMI = P * R * (1 + R)^N / ((1 + R)^N - 1)
 * Uses BigDecimal for exact monetary precision and handles zero-interest loans separately.
 */
@Component
@Primary
public class ReducingBalanceEmiCalculator implements EmiCalculator {

    private static final MathContext MC = new MathContext(16, RoundingMode.HALF_UP);
    private static final BigDecimal MONTHS_IN_YEAR = new BigDecimal("12");
    private static final BigDecimal HUNDRED = new BigDecimal("100");

    @Override
    public BigDecimal calculateMonthlyEmi(BigDecimal principal, BigDecimal annualInterestRate, int tenureMonths) {
        if (principal == null || principal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Principal must be positive");
        }
        if (tenureMonths <= 0) {
            throw new IllegalArgumentException("Tenure must be at least 1 month");
        }

        // Handle zero-interest loans separately
        if (annualInterestRate == null || annualInterestRate.compareTo(BigDecimal.ZERO) == 0) {
            return principal.divide(BigDecimal.valueOf(tenureMonths), 2, RoundingMode.HALF_UP);
        }

        // R = Annual Interest Rate / 12 / 100
        BigDecimal monthlyRate = annualInterestRate
                .divide(MONTHS_IN_YEAR, MC)
                .divide(HUNDRED, MC);

        // (1 + R)^N
        BigDecimal onePlusR = BigDecimal.ONE.add(monthlyRate, MC);
        BigDecimal onePlusRPowN = onePlusR.pow(tenureMonths, MC);

        // Numerator: P * R * (1 + R)^N
        BigDecimal numerator = principal.multiply(monthlyRate, MC).multiply(onePlusRPowN, MC);

        // Denominator: (1 + R)^N - 1
        BigDecimal denominator = onePlusRPowN.subtract(BigDecimal.ONE, MC);

        return numerator.divide(denominator, 2, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal calculateTotalRepayment(BigDecimal monthlyEmi, int tenureMonths) {
        return monthlyEmi.multiply(BigDecimal.valueOf(tenureMonths)).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal calculateTotalInterest(BigDecimal totalRepayment, BigDecimal principal) {
        BigDecimal interest = totalRepayment.subtract(principal);
        return interest.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : interest.setScale(2, RoundingMode.HALF_UP);
    }
}
