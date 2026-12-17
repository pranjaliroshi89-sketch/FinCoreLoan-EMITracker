package com.banking.loanemi.dto;

import com.banking.loanemi.entity.EmiPayment;
import com.banking.loanemi.enums.PaymentStatus;
import java.math.BigDecimal;
import java.time.LocalDate;

public class EmiPaymentResponseDto {
    private Long id;
    private Long loanId;
    private Long borrowerId;
    private String borrowerName;
    private String loanType;
    private Integer installmentNumber;
    private LocalDate dueDate;
    private BigDecimal emiAmount;
    private BigDecimal paidAmount;
    private BigDecimal remainingAmount;
    private LocalDate paymentDate;
    private PaymentStatus paymentStatus;
    private String transactionReference;

    public static EmiPaymentResponseDto fromEntity(EmiPayment emi) {
        EmiPaymentResponseDto dto = new EmiPaymentResponseDto();
        dto.setId(emi.getId());
        dto.setLoanId(emi.getLoan().getId());
        dto.setBorrowerId(emi.getLoan().getBorrower().getId());
        dto.setBorrowerName(emi.getLoan().getBorrower().getFullName());
        dto.setLoanType(emi.getLoan().getLoanType().getDisplayName());
        dto.setInstallmentNumber(emi.getInstallmentNumber());
        dto.setDueDate(emi.getDueDate());
        dto.setEmiAmount(emi.getEmiAmount());
        dto.setPaidAmount(emi.getPaidAmount());
        dto.setRemainingAmount(emi.getEmiAmount().subtract(emi.getPaidAmount()));
        dto.setPaymentDate(emi.getPaymentDate());
        dto.setPaymentStatus(emi.getPaymentStatus());
        dto.setTransactionReference(emi.getTransactionReference());
        return dto;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getLoanId() { return loanId; }
    public void setLoanId(Long loanId) { this.loanId = loanId; }
    public Long getBorrowerId() { return borrowerId; }
    public void setBorrowerId(Long borrowerId) { this.borrowerId = borrowerId; }
    public String getBorrowerName() { return borrowerName; }
    public void setBorrowerName(String borrowerName) { this.borrowerName = borrowerName; }
    public String getLoanType() { return loanType; }
    public void setLoanType(String loanType) { this.loanType = loanType; }
    public Integer getInstallmentNumber() { return installmentNumber; }
    public void setInstallmentNumber(Integer installmentNumber) { this.installmentNumber = installmentNumber; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public BigDecimal getEmiAmount() { return emiAmount; }
    public void setEmiAmount(BigDecimal emiAmount) { this.emiAmount = emiAmount; }
    public BigDecimal getPaidAmount() { return paidAmount; }
    public void setPaidAmount(BigDecimal paidAmount) { this.paidAmount = paidAmount; }
    public BigDecimal getRemainingAmount() { return remainingAmount; }
    public void setRemainingAmount(BigDecimal remainingAmount) { this.remainingAmount = remainingAmount; }
    public LocalDate getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDate paymentDate) { this.paymentDate = paymentDate; }
    public PaymentStatus getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(PaymentStatus paymentStatus) { this.paymentStatus = paymentStatus; }
    public String getTransactionReference() { return transactionReference; }
    public void setTransactionReference(String transactionReference) { this.transactionReference = transactionReference; }
}
