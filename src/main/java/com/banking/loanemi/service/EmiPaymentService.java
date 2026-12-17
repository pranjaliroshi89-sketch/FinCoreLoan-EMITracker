package com.banking.loanemi.service;

import com.banking.loanemi.dto.EmiPaymentRequestDto;
import com.banking.loanemi.dto.EmiPaymentResponseDto;
import com.banking.loanemi.enums.PaymentStatus;
import java.util.List;

public interface EmiPaymentService {
    List<EmiPaymentResponseDto> getAllPayments();
    List<EmiPaymentResponseDto> getPaymentsByLoanId(Long loanId);
    List<EmiPaymentResponseDto> getPaymentsByBorrowerId(Long borrowerId);
    List<EmiPaymentResponseDto> getPaymentsByStatus(PaymentStatus status);
    List<EmiPaymentResponseDto> getUpcomingPayments();
    List<EmiPaymentResponseDto> getOverduePayments();
    EmiPaymentResponseDto recordPayment(Long emiId, EmiPaymentRequestDto request);
    void refreshOverdueStatuses();
}
