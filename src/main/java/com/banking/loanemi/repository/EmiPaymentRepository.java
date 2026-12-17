package com.banking.loanemi.repository;

import com.banking.loanemi.entity.EmiPayment;
import com.banking.loanemi.enums.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface EmiPaymentRepository extends JpaRepository<EmiPayment, Long> {
    List<EmiPayment> findByLoanIdOrderByInstallmentNumberAsc(Long loanId);
    List<EmiPayment> findByPaymentStatusOrderByDueDateAsc(PaymentStatus status);
    List<EmiPayment> findByLoanBorrowerIdOrderByDueDateDesc(Long borrowerId);

    long countByPaymentStatus(PaymentStatus status);

    @Query("SELECT COALESCE(SUM(e.paidAmount), 0) FROM EmiPayment e")
    BigDecimal sumTotalPaidAmount();

    @Query("SELECT e FROM EmiPayment e WHERE e.paymentStatus IN ('PENDING', 'PARTIALLY_PAID') AND e.dueDate < :today")
    List<EmiPayment> findOverdueInstallments(@Param("today") LocalDate today);

    @Query("SELECT e FROM EmiPayment e WHERE e.paymentStatus IN ('PENDING', 'PARTIALLY_PAID') AND e.dueDate >= :today ORDER BY e.dueDate ASC")
    List<EmiPayment> findUpcomingInstallments(@Param("today") LocalDate today);

    List<EmiPayment> findTop10ByPaymentStatusInOrderByPaymentDateDesc(List<PaymentStatus> statuses);

    @Query("SELECT FUNCTION('DATE_FORMAT', e.paymentDate, '%Y-%m') as month, COALESCE(SUM(e.paidAmount), 0) " +
           "FROM EmiPayment e WHERE e.paymentDate IS NOT NULL " +
           "GROUP BY FUNCTION('DATE_FORMAT', e.paymentDate, '%Y-%m') ORDER BY month ASC")
    List<Object[]> sumMonthlyCollections();
}
