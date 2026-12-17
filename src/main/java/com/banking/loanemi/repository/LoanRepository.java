package com.banking.loanemi.repository;

import com.banking.loanemi.entity.Loan;
import com.banking.loanemi.enums.LoanStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface LoanRepository extends JpaRepository<Loan, Long> {
    List<Loan> findByBorrowerId(Long borrowerId);
    List<Loan> findByLoanStatus(LoanStatus status);
    long countByLoanStatus(LoanStatus status);

    @Query("SELECT COALESCE(SUM(l.principalAmount), 0) FROM Loan l")
    BigDecimal sumTotalPrincipalAmount();

    @Query("SELECT COALESCE(SUM(l.outstandingPrincipal), 0) FROM Loan l WHERE l.loanStatus = 'ACTIVE'")
    BigDecimal sumActiveOutstandingBalance();

    @Query("SELECT l.loanType, COUNT(l) FROM Loan l GROUP BY l.loanType")
    List<Object[]> countLoansByType();
}
