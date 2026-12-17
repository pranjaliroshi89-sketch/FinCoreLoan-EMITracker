package com.banking.loanemi.service.impl;

import com.banking.loanemi.dto.LoanRequestDto;
import com.banking.loanemi.dto.LoanResponseDto;
import com.banking.loanemi.entity.Borrower;
import com.banking.loanemi.entity.EmiPayment;
import com.banking.loanemi.entity.Loan;
import com.banking.loanemi.enums.LoanStatus;
import com.banking.loanemi.enums.PaymentStatus;
import com.banking.loanemi.exception.LoanNotFoundException;
import com.banking.loanemi.repository.EmiPaymentRepository;
import com.banking.loanemi.repository.LoanRepository;
import com.banking.loanemi.service.BorrowerService;
import com.banking.loanemi.service.EmiCalculator;
import com.banking.loanemi.service.LoanService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class LoanServiceImpl implements LoanService {

    private final LoanRepository loanRepository;
    private final EmiPaymentRepository emiPaymentRepository;
    private final BorrowerService borrowerService;
    private final EmiCalculator emiCalculator;

    public LoanServiceImpl(LoanRepository loanRepository,
                           EmiPaymentRepository emiPaymentRepository,
                           BorrowerService borrowerService,
                           EmiCalculator emiCalculator) {
        this.loanRepository = loanRepository;
        this.emiPaymentRepository = emiPaymentRepository;
        this.borrowerService = borrowerService;
        this.emiCalculator = emiCalculator;
    }

    @Override
    public LoanResponseDto createLoan(LoanRequestDto request) {
        Borrower borrower = borrowerService.getBorrowerById(request.getBorrowerId());

        BigDecimal monthlyEmi = emiCalculator.calculateMonthlyEmi(
                request.getPrincipalAmount(),
                request.getAnnualInterestRate(),
                request.getTenureMonths()
        );
        BigDecimal totalRepayment = emiCalculator.calculateTotalRepayment(monthlyEmi, request.getTenureMonths());
        BigDecimal totalInterest = emiCalculator.calculateTotalInterest(totalRepayment, request.getPrincipalAmount());

        Loan loan = new Loan();
        loan.setBorrower(borrower);
        loan.setLoanType(request.getLoanType());
        loan.setPrincipalAmount(request.getPrincipalAmount());
        loan.setAnnualInterestRate(request.getAnnualInterestRate());
        loan.setTenureMonths(request.getTenureMonths());
        loan.setLoanStartDate(request.getLoanStartDate());
        loan.setMonthlyEmiAmount(monthlyEmi);
        loan.setTotalInterest(totalInterest);
        loan.setTotalRepaymentAmount(totalRepayment);
        loan.setOutstandingPrincipal(totalRepayment);
        loan.setLoanStatus(LoanStatus.ACTIVE);

        Loan savedLoan = loanRepository.save(loan);

        // Automatically generate EMI installment schedule
        List<EmiPayment> schedule = new ArrayList<>();
        LocalDate startDate = request.getLoanStartDate();
        LocalDate today = LocalDate.now();

        for (int i = 1; i <= request.getTenureMonths(); i++) {
            EmiPayment emi = new EmiPayment();
            emi.setLoan(savedLoan);
            emi.setInstallmentNumber(i);
            LocalDate dueDate = startDate.plusMonths(i);
            emi.setDueDate(dueDate);
            emi.setEmiAmount(monthlyEmi);
            emi.setPaidAmount(BigDecimal.ZERO);
            emi.setPaymentStatus(dueDate.isBefore(today) ? PaymentStatus.OVERDUE : PaymentStatus.PENDING);
            schedule.add(emi);
        }
        emiPaymentRepository.saveAll(schedule);

        return LoanResponseDto.fromEntity(savedLoan);
    }

    @Override
    @Transactional(readOnly = true)
    public LoanResponseDto getLoanById(Long id) {
        Loan loan = loanRepository.findById(id)
                .orElseThrow(() -> new LoanNotFoundException(id));
        return LoanResponseDto.fromEntity(loan);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoanResponseDto> getAllLoans() {
        return loanRepository.findAll().stream()
                .map(LoanResponseDto::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoanResponseDto> getLoansByBorrowerId(Long borrowerId) {
        borrowerService.getBorrowerById(borrowerId);
        return loanRepository.findByBorrowerId(borrowerId).stream()
                .map(LoanResponseDto::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoanResponseDto> getLoansByStatus(LoanStatus status) {
        return loanRepository.findByLoanStatus(status).stream()
                .map(LoanResponseDto::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public LoanResponseDto updateLoanStatus(Long id, LoanStatus status) {
        Loan loan = loanRepository.findById(id)
                .orElseThrow(() -> new LoanNotFoundException(id));
        loan.setLoanStatus(status);
        return LoanResponseDto.fromEntity(loanRepository.save(loan));
    }

    @Override
    public void deleteLoan(Long id) {
        Loan loan = loanRepository.findById(id)
                .orElseThrow(() -> new LoanNotFoundException(id));
        loanRepository.delete(loan);
    }
}
