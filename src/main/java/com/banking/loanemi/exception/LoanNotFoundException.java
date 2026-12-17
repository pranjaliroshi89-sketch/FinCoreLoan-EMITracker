package com.banking.loanemi.exception;

public class LoanNotFoundException extends RuntimeException {
    public LoanNotFoundException(Long id) {
        super("Loan not found with ID: " + id);
    }

    public LoanNotFoundException(String message) {
        super(message);
    }
}
