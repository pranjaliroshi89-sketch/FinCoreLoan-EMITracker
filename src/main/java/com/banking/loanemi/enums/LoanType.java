package com.banking.loanemi.enums;

public enum LoanType {
    PERSONAL_LOAN("Personal Loan"),
    HOME_LOAN("Home Loan"),
    EDUCATION_LOAN("Education Loan"),
    VEHICLE_LOAN("Vehicle Loan"),
    BUSINESS_LOAN("Business Loan");

    private final String displayName;

    LoanType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
