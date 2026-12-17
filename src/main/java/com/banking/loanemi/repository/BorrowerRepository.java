package com.banking.loanemi.repository;

import com.banking.loanemi.entity.Borrower;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BorrowerRepository extends JpaRepository<Borrower, Long> {
    boolean existsByEmailIgnoreCase(String email);
    Optional<Borrower> findByEmailIgnoreCase(String email);
    List<Borrower> findByFullNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrPhoneNumberContainingIgnoreCase(
            String fullName, String email, String phoneNumber);
    List<Borrower> findTop5ByOrderByCreatedAtDesc();
}
