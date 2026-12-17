package com.banking.loanemi.service.impl;

import com.banking.loanemi.entity.Borrower;
import com.banking.loanemi.exception.BorrowerNotFoundException;
import com.banking.loanemi.exception.DuplicateResourceException;
import com.banking.loanemi.repository.BorrowerRepository;
import com.banking.loanemi.service.BorrowerService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class BorrowerServiceImpl implements BorrowerService {

    private final BorrowerRepository borrowerRepository;

    public BorrowerServiceImpl(BorrowerRepository borrowerRepository) {
        this.borrowerRepository = borrowerRepository;
    }

    @Override
    public Borrower createBorrower(Borrower borrower) {
        if (borrowerRepository.existsByEmailIgnoreCase(borrower.getEmail())) {
            throw new DuplicateResourceException("A borrower with email '" + borrower.getEmail() + "' already exists.");
        }
        if (borrower.getRegistrationDate() == null) {
            borrower.setRegistrationDate(LocalDate.now());
        }
        return borrowerRepository.save(borrower);
    }

    @Override
    @Transactional(readOnly = true)
    public Borrower getBorrowerById(Long id) {
        return borrowerRepository.findById(id)
                .orElseThrow(() -> new BorrowerNotFoundException(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Borrower> getAllBorrowers() {
        return borrowerRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Borrower> searchBorrowers(String query) {
        if (query == null || query.trim().isEmpty()) {
            return borrowerRepository.findAll();
        }
        String q = query.trim();
        return borrowerRepository.findByFullNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrPhoneNumberContainingIgnoreCase(q, q, q);
    }

    @Override
    public Borrower updateBorrower(Long id, Borrower updatedBorrower) {
        Borrower existing = getBorrowerById(id);

        if (!existing.getEmail().equalsIgnoreCase(updatedBorrower.getEmail())
                && borrowerRepository.existsByEmailIgnoreCase(updatedBorrower.getEmail())) {
            throw new DuplicateResourceException("A borrower with email '" + updatedBorrower.getEmail() + "' already exists.");
        }

        existing.setFullName(updatedBorrower.getFullName());
        existing.setEmail(updatedBorrower.getEmail());
        existing.setPhoneNumber(updatedBorrower.getPhoneNumber());
        existing.setAddress(updatedBorrower.getAddress());
        existing.setDateOfBirth(updatedBorrower.getDateOfBirth());
        existing.setGovernmentIdRef(updatedBorrower.getGovernmentIdRef());

        return borrowerRepository.save(existing);
    }

    @Override
    public void deleteBorrower(Long id) {
        Borrower existing = getBorrowerById(id);
        borrowerRepository.delete(existing);
    }
}
