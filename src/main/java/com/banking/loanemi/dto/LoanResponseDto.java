package com.banking.loanemi.dto;

import com.banking.loanemi.entity.Loan;
import com.banking.loanemi.enums.LoanStatus;
import com.banking.loanemi.enums.LoanType;
import java.math.BigDecimal;
import java.time.LocalDate;

public class LoanResponseDto {
    private Long id;
    private Long borrowerId;
    private String borrowerName;
    private String borrowerEmail;
    private LoanType loanType;
    private String loanTypeDisplay;
    private BigDecimal principalAmount;
    private BigDecimal annualInterestRate;
    private Integer tenureMonths;
    private LocalDate loanStartDate;
    private BigDecimal monthlyEmiAmount;
    private BigDecimal totalInterest;
    private BigDecimal totalRepaymentAmount;
    private BigDecimal outstandingPrincipal;
    private LoanStatus loanStatus;

    public static LoanResponseDto fromEntity(Loan loan) {
        LoanResponseDto dto = new LoanResponseDto();
        dto.setId(loan.getId());
        dto.setBorrowerId(loan.getBorrower().getId());
        dto.setBorrowerName(loan.getBorrower().getFullName());
        dto.setBorrowerEmail(loan.getBorrower().getEmail());
        dto.setLoanType(loan.getLoanType());
        dto.setLoanTypeDisplay(loan.getLoanType().getDisplayName());
        dto.setPrincipalAmount(loan.getPrincipalAmount());
        dto.setAnnualInterestRate(loan.getAnnualInterestRate());
        dto.setTenureMonths(loan.getTenureMonths());
        dto.setLoanStartDate(loan.getLoanStartDate());
        dto.setMonthlyEmiAmount(loan.getMonthlyEmiAmount());
        dto.setTotalInterest(loan.getTotalInterest());
        dto.setTotalRepaymentAmount(loan.getTotalRepaymentAmount());
        dto.setOutstandingPrincipal(loan.getOutstandingPrincipal());
        dto.setLoanStatus(loan.getLoanStatus());
        return dto;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getBorrowerId() { return borrowerId; }
    public void setBorrowerId(Long borrowerId) { this.borrowerId = borrowerId; }
    public String getBorrowerName() { return borrowerName; }
    public void setBorrowerName(String borrowerName) { this.borrowerName = borrowerName; }
    public String getBorrowerEmail() { return borrowerEmail; }
    public void setBorrowerEmail(String borrowerEmail) { this.borrowerEmail = borrowerEmail; }
    public LoanType getLoanType() { return loanType; }
    public void setLoanType(LoanType loanType) { this.loanType = loanType; }
    public String getLoanTypeDisplay() { return loanTypeDisplay; }
    public void setLoanTypeDisplay(String loanTypeDisplay) { this.loanTypeDisplay = loanTypeDisplay; }
    public BigDecimal getPrincipalAmount() { return principalAmount; }
    public void setPrincipalAmount(BigDecimal principalAmount) { this.principalAmount = principalAmount; }
    public BigDecimal getAnnualInterestRate() { return annualInterestRate; }
    public void setAnnualInterestRate(BigDecimal annualInterestRate) { this.annualInterestRate = annualInterestRate; }
    public Integer getTenureMonths() { return tenureMonths; }
    public void setTenureMonths(Integer tenureMonths) { this.tenureMonths = tenureMonths; }
    public LocalDate getLoanStartDate() { return loanStartDate; }
    public void setLoanStartDate(LocalDate loanStartDate) { this.loanStartDate = loanStartDate; }
    public BigDecimal getMonthlyEmiAmount() { return monthlyEmiAmount; }
    public void setMonthlyEmiAmount(BigDecimal monthlyEmiAmount) { this.monthlyEmiAmount = monthlyEmiAmount; }
    public BigDecimal getTotalInterest() { return totalInterest; }
    public void setTotalInterest(BigDecimal totalInterest) { this.totalInterest = totalInterest; }
    public BigDecimal getTotalRepaymentAmount() { return totalRepaymentAmount; }
    public void setTotalRepaymentAmount(BigDecimal totalRepaymentAmount) { this.totalRepaymentAmount = totalRepaymentAmount; }
    public BigDecimal getOutstandingPrincipal() { return outstandingPrincipal; }
    public void setOutstandingPrincipal(BigDecimal outstandingPrincipal) { this.outstandingPrincipal = outstandingPrincipal; }
    public LoanStatus getLoanStatus() { return loanStatus; }
    public void setLoanStatus(LoanStatus loanStatus) { this.loanStatus = loanStatus; }
}
