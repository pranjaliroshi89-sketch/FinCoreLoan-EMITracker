package com.banking.loanemi.service;

import com.banking.loanemi.entity.Borrower;
import java.util.List;

public interface BorrowerService {
    Borrower createBorrower(Borrower borrower);
    Borrower getBorrowerById(Long id);
    List<Borrower> getAllBorrowers();
    List<Borrower> searchBorrowers(String query);
    Borrower updateBorrower(Long id, Borrower updatedBorrower);
    void deleteBorrower(Long id);
}
