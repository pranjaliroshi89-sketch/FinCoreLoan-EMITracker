package com.banking.loanemi.service;

import com.banking.loanemi.dto.LoanRequestDto;
import com.banking.loanemi.dto.LoanResponseDto;
import com.banking.loanemi.enums.LoanStatus;
import java.util.List;

public interface LoanService {
    LoanResponseDto createLoan(LoanRequestDto request);
    LoanResponseDto getLoanById(Long id);
    List<LoanResponseDto> getAllLoans();
    List<LoanResponseDto> getLoansByBorrowerId(Long borrowerId);
    List<LoanResponseDto> getLoansByStatus(LoanStatus status);
    LoanResponseDto updateLoanStatus(Long id, LoanStatus status);
    void deleteLoan(Long id);
}
