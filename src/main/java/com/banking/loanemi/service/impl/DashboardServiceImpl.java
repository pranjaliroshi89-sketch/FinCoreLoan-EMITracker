package com.banking.loanemi.service.impl;

import com.banking.loanemi.dto.DashboardSummaryDto;
import com.banking.loanemi.dto.EmiPaymentResponseDto;
import com.banking.loanemi.enums.LoanStatus;
import com.banking.loanemi.enums.LoanType;
import com.banking.loanemi.enums.PaymentStatus;
import com.banking.loanemi.repository.BorrowerRepository;
import com.banking.loanemi.repository.EmiPaymentRepository;
import com.banking.loanemi.repository.LoanRepository;
import com.banking.loanemi.service.DashboardService;
import com.banking.loanemi.service.EmiPaymentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class DashboardServiceImpl implements DashboardService {

    private final BorrowerRepository borrowerRepository;
    private final LoanRepository loanRepository;
    private final EmiPaymentRepository emiPaymentRepository;
    private final EmiPaymentService emiPaymentService;

    public DashboardServiceImpl(BorrowerRepository borrowerRepository,
                                LoanRepository loanRepository,
                                EmiPaymentRepository emiPaymentRepository,
                                EmiPaymentService emiPaymentService) {
        this.borrowerRepository = borrowerRepository;
        this.loanRepository = loanRepository;
        this.emiPaymentRepository = emiPaymentRepository;
        this.emiPaymentService = emiPaymentService;
    }

    @Override
    public DashboardSummaryDto getDashboardSummary() {
        emiPaymentService.refreshOverdueStatuses();

        DashboardSummaryDto dto = new DashboardSummaryDto();
        dto.setTotalBorrowers(borrowerRepository.count());
        dto.setTotalLoans(loanRepository.count());
        dto.setActiveLoans(loanRepository.countByLoanStatus(LoanStatus.ACTIVE));
        dto.setTotalLoanAmount(loanRepository.sumTotalPrincipalAmount());
        dto.setTotalEmiCollected(emiPaymentRepository.sumTotalPaidAmount());
        dto.setPendingEmis(emiPaymentRepository.countByPaymentStatus(PaymentStatus.PENDING)
                + emiPaymentRepository.countByPaymentStatus(PaymentStatus.PARTIALLY_PAID));
        dto.setOverdueEmis(emiPaymentRepository.countByPaymentStatus(PaymentStatus.OVERDUE));
        dto.setTotalOutstandingBalance(loanRepository.sumActiveOutstandingBalance());

        // Monthly collections for chart
        List<Map<String, Object>> monthlyList = new ArrayList<>();
        for (Object[] row : emiPaymentRepository.sumMonthlyCollections()) {
            Map<String, Object> item = new HashMap<>();
            item.put("month", row[0]);
            item.put("amount", row[1]);
            monthlyList.add(item);
        }
        dto.setMonthlyCollections(monthlyList);

        // Loan distribution by type
        Map<String, Long> distribution = new LinkedHashMap<>();
        for (Object[] row : loanRepository.countLoansByType()) {
            LoanType type = (LoanType) row[0];
            Long count = (Long) row[1];
            distribution.put(type.getDisplayName(), count);
        }
        dto.setLoanDistribution(distribution);

        // Recent EMI transactions
        List<EmiPaymentResponseDto> recentTx = emiPaymentRepository
                .findTop10ByPaymentStatusInOrderByPaymentDateDesc(List.of(PaymentStatus.PAID, PaymentStatus.PARTIALLY_PAID))
                .stream()
                .map(EmiPaymentResponseDto::fromEntity)
                .collect(Collectors.toList());
        dto.setRecentTransactions(recentTx);

        // Upcoming EMI payments (top 5)
        List<EmiPaymentResponseDto> upcoming = emiPaymentRepository
                .findUpcomingInstallments(LocalDate.now())
                .stream()
                .limit(5)
                .map(EmiPaymentResponseDto::fromEntity)
                .collect(Collectors.toList());
        dto.setUpcomingPayments(upcoming);

        // Recent borrowers
        dto.setRecentBorrowers(borrowerRepository.findTop5ByOrderByCreatedAtDesc());

        return dto;
    }
}
