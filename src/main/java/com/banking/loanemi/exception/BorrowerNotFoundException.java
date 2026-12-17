package com.banking.loanemi.exception;

public class BorrowerNotFoundException extends RuntimeException {
    public BorrowerNotFoundException(Long id) {
        super("Borrower not found with ID: " + id);
    }

    public BorrowerNotFoundException(String message) {
        super(message);
    }
}
