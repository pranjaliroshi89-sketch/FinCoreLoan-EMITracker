package com.banking.loanemi.service.impl;

import com.banking.loanemi.dto.EmiPaymentRequestDto;
import com.banking.loanemi.dto.EmiPaymentResponseDto;
import com.banking.loanemi.entity.EmiPayment;
import com.banking.loanemi.entity.Loan;
import com.banking.loanemi.enums.LoanStatus;
import com.banking.loanemi.enums.PaymentStatus;
import com.banking.loanemi.exception.InvalidPaymentException;
import com.banking.loanemi.repository.EmiPaymentRepository;
import com.banking.loanemi.repository.LoanRepository;
import com.banking.loanemi.service.EmiPaymentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class EmiPaymentServiceImpl implements EmiPaymentService {

    private final EmiPaymentRepository emiPaymentRepository;
    private final LoanRepository loanRepository;

    public EmiPaymentServiceImpl(EmiPaymentRepository emiPaymentRepository, LoanRepository loanRepository) {
        this.emiPaymentRepository = emiPaymentRepository;
        this.loanRepository = loanRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmiPaymentResponseDto> getAllPayments() {
        return emiPaymentRepository.findAll().stream()
                .map(EmiPaymentResponseDto::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmiPaymentResponseDto> getPaymentsByLoanId(Long loanId) {
        return emiPaymentRepository.findByLoanIdOrderByInstallmentNumberAsc(loanId).stream()
                .map(EmiPaymentResponseDto::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmiPaymentResponseDto> getPaymentsByBorrowerId(Long borrowerId) {
        return emiPaymentRepository.findByLoanBorrowerIdOrderByDueDateDesc(borrowerId).stream()
                .map(EmiPaymentResponseDto::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmiPaymentResponseDto> getPaymentsByStatus(PaymentStatus status) {
        return emiPaymentRepository.findByPaymentStatusOrderByDueDateAsc(status).stream()
                .map(EmiPaymentResponseDto::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmiPaymentResponseDto> getUpcomingPayments() {
        return emiPaymentRepository.findUpcomingInstallments(LocalDate.now()).stream()
                .map(EmiPaymentResponseDto::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public List<EmiPaymentResponseDto> getOverduePayments() {
        refreshOverdueStatuses();
        return emiPaymentRepository.findByPaymentStatusOrderByDueDateAsc(PaymentStatus.OVERDUE).stream()
                .map(EmiPaymentResponseDto::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public EmiPaymentResponseDto recordPayment(Long emiId, EmiPaymentRequestDto request) {
        EmiPayment emi = emiPaymentRepository.findById(emiId)
                .orElseThrow(() -> new InvalidPaymentException("EMI installment not found with ID: " + emiId));

        if (emi.getPaymentStatus() == PaymentStatus.PAID) {
            throw new InvalidPaymentException("This EMI installment (#" + emi.getInstallmentNumber() + ") is already fully paid.");
        }

        BigDecimal paymentAmount = request.getAmount();
        if (paymentAmount == null || paymentAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidPaymentException("Payment amount must be greater than zero.");
        }

        BigDecimal remainingDue = emi.getEmiAmount().subtract(emi.getPaidAmount());
        if (paymentAmount.compareTo(remainingDue) > 0) {
            throw new InvalidPaymentException("Payment amount (" + paymentAmount + ") exceeds remaining due (" + remainingDue + ").");
        }

        // Update EMI payment record
        BigDecimal newPaidAmount = emi.getPaidAmount().add(paymentAmount);
        emi.setPaidAmount(newPaidAmount);
        emi.setPaymentDate(request.getPaymentDate() != null ? request.getPaymentDate() : LocalDate.now());

        String ref = request.getTransactionReference();
        if (ref == null || ref.trim().isEmpty()) {
            ref = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        }
        emi.setTransactionReference(ref.trim());

        if (newPaidAmount.compareTo(emi.getEmiAmount()) >= 0) {
            emi.setPaymentStatus(PaymentStatus.PAID);
        } else {
            emi.setPaymentStatus(PaymentStatus.PARTIALLY_PAID);
        }

        EmiPayment savedEmi = emiPaymentRepository.save(emi);

        // Update Loan outstanding balance and status
        Loan loan = emi.getLoan();
        BigDecimal newOutstanding = loan.getOutstandingPrincipal().subtract(paymentAmount);
        if (newOutstanding.compareTo(BigDecimal.ZERO) <= 0) {
            newOutstanding = BigDecimal.ZERO;
            loan.setLoanStatus(LoanStatus.COMPLETED);
        }
        loan.setOutstandingPrincipal(newOutstanding);
        loanRepository.save(loan);

        return EmiPaymentResponseDto.fromEntity(savedEmi);
    }

    @Override
    public void refreshOverdueStatuses() {
        List<EmiPayment> overdueList = emiPaymentRepository.findOverdueInstallments(LocalDate.now());
        if (!overdueList.isEmpty()) {
            for (EmiPayment emi : overdueList) {
                emi.setPaymentStatus(PaymentStatus.OVERDUE);
            }
            emiPaymentRepository.saveAll(overdueList);
        }
    }
}
