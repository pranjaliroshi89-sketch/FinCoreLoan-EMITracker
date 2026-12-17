package com.banking.loanemi.controller;

import com.banking.loanemi.dto.LoanRequestDto;
import com.banking.loanemi.dto.LoanResponseDto;
import com.banking.loanemi.enums.LoanStatus;
import com.banking.loanemi.service.EmiCalculator;
import com.banking.loanemi.service.LoanService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/loans")
public class LoanController {

    private final LoanService loanService;
    private final EmiCalculator emiCalculator;

    public LoanController(LoanService loanService, EmiCalculator emiCalculator) {
        this.loanService = loanService;
        this.emiCalculator = emiCalculator;
    }

    @GetMapping
    public ResponseEntity<List<LoanResponseDto>> getAllLoans(
            @RequestParam(required = false) Long borrowerId,
            @RequestParam(required = false) LoanStatus status) {
        if (borrowerId != null) {
            return ResponseEntity.ok(loanService.getLoansByBorrowerId(borrowerId));
        }
        if (status != null) {
            return ResponseEntity.ok(loanService.getLoansByStatus(status));
        }
        return ResponseEntity.ok(loanService.getAllLoans());
    }

    @GetMapping("/{id}")
    public ResponseEntity<LoanResponseDto> getLoanById(@PathVariable Long id) {
        return ResponseEntity.ok(loanService.getLoanById(id));
    }

    @PostMapping
    public ResponseEntity<LoanResponseDto> createLoan(@Valid @RequestBody LoanRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(loanService.createLoan(request));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<LoanResponseDto> updateLoanStatus(@PathVariable Long id, @RequestParam LoanStatus status) {
        return ResponseEntity.ok(loanService.updateLoanStatus(id, status));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLoan(@PathVariable Long id) {
        loanService.deleteLoan(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/calculate-emi")
    public ResponseEntity<Map<String, BigDecimal>> previewEmi(
            @RequestParam BigDecimal principal,
            @RequestParam BigDecimal rate,
            @RequestParam int tenure) {
        BigDecimal emi = emiCalculator.calculateMonthlyEmi(principal, rate, tenure);
        BigDecimal totalRepayment = emiCalculator.calculateTotalRepayment(emi, tenure);
        BigDecimal totalInterest = emiCalculator.calculateTotalInterest(totalRepayment, principal);
        return ResponseEntity.ok(Map.of(
                "monthlyEmi", emi,
                "totalInterest", totalInterest,
                "totalRepayment", totalRepayment
        ));
    }
}
