package com.banking.loanemi.dto;

import com.banking.loanemi.entity.Borrower;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class DashboardSummaryDto {
    private long totalBorrowers;
    private long totalLoans;
    private long activeLoans;
    private BigDecimal totalLoanAmount;
    private BigDecimal totalEmiCollected;
    private long pendingEmis;
    private long overdueEmis;
    private BigDecimal totalOutstandingBalance;

    private List<Map<String, Object>> monthlyCollections;
    private Map<String, Long> loanDistribution;
    private List<EmiPaymentResponseDto> recentTransactions;
    private List<EmiPaymentResponseDto> upcomingPayments;
    private List<Borrower> recentBorrowers;

    public long getTotalBorrowers() { return totalBorrowers; }
    public void setTotalBorrowers(long totalBorrowers) { this.totalBorrowers = totalBorrowers; }
    public long getTotalLoans() { return totalLoans; }
    public void setTotalLoans(long totalLoans) { this.totalLoans = totalLoans; }
    public long getActiveLoans() { return activeLoans; }
    public void setActiveLoans(long activeLoans) { this.activeLoans = activeLoans; }
    public BigDecimal getTotalLoanAmount() { return totalLoanAmount; }
    public void setTotalLoanAmount(BigDecimal totalLoanAmount) { this.totalLoanAmount = totalLoanAmount; }
    public BigDecimal getTotalEmiCollected() { return totalEmiCollected; }
    public void setTotalEmiCollected(BigDecimal totalEmiCollected) { this.totalEmiCollected = totalEmiCollected; }
    public long getPendingEmis() { return pendingEmis; }
    public void setPendingEmis(long pendingEmis) { this.pendingEmis = pendingEmis; }
    public long getOverdueEmis() { return overdueEmis; }
    public void setOverdueEmis(long overdueEmis) { this.overdueEmis = overdueEmis; }
    public BigDecimal getTotalOutstandingBalance() { return totalOutstandingBalance; }
    public void setTotalOutstandingBalance(BigDecimal totalOutstandingBalance) { this.totalOutstandingBalance = totalOutstandingBalance; }
    public List<Map<String, Object>> getMonthlyCollections() { return monthlyCollections; }
    public void setMonthlyCollections(List<Map<String, Object>> monthlyCollections) { this.monthlyCollections = monthlyCollections; }
    public Map<String, Long> getLoanDistribution() { return loanDistribution; }
    public void setLoanDistribution(Map<String, Long> loanDistribution) { this.loanDistribution = loanDistribution; }
    public List<EmiPaymentResponseDto> getRecentTransactions() { return recentTransactions; }
    public void setRecentTransactions(List<EmiPaymentResponseDto> recentTransactions) { this.recentTransactions = recentTransactions; }
    public List<EmiPaymentResponseDto> getUpcomingPayments() { return upcomingPayments; }
    public void setUpcomingPayments(List<EmiPaymentResponseDto> upcomingPayments) { this.upcomingPayments = upcomingPayments; }
    public List<Borrower> getRecentBorrowers() { return recentBorrowers; }
    public void setRecentBorrowers(List<Borrower> recentBorrowers) { this.recentBorrowers = recentBorrowers; }
}
