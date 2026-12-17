package com.banking.loanemi.service;

import java.math.BigDecimal;

/**
 * Abstraction for EMI calculation strategies.
 * Allows polymorphic financial calculation implementations.
 */
public interface EmiCalculator {
    BigDecimal calculateMonthlyEmi(BigDecimal principal, BigDecimal annualInterestRate, int tenureMonths);
    BigDecimal calculateTotalRepayment(BigDecimal monthlyEmi, int tenureMonths);
    BigDecimal calculateTotalInterest(BigDecimal totalRepayment, BigDecimal principal);
}
