package com.banking.loanemi.controller;

import com.banking.loanemi.dto.EmiPaymentRequestDto;
import com.banking.loanemi.dto.EmiPaymentResponseDto;
import com.banking.loanemi.enums.PaymentStatus;
import com.banking.loanemi.service.EmiPaymentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/emis")
public class EmiPaymentController {

    private final EmiPaymentService emiPaymentService;

    public EmiPaymentController(EmiPaymentService emiPaymentService) {
        this.emiPaymentService = emiPaymentService;
    }

    @GetMapping
    public ResponseEntity<List<EmiPaymentResponseDto>> getEmis(
            @RequestParam(required = false) Long loanId,
            @RequestParam(required = false) Long borrowerId,
            @RequestParam(required = false) PaymentStatus status,
            @RequestParam(required = false) String filter) {
        if (loanId != null) {
            return ResponseEntity.ok(emiPaymentService.getPaymentsByLoanId(loanId));
        }
        if (borrowerId != null) {
            return ResponseEntity.ok(emiPaymentService.getPaymentsByBorrowerId(borrowerId));
        }
        if ("upcoming".equalsIgnoreCase(filter)) {
            return ResponseEntity.ok(emiPaymentService.getUpcomingPayments());
        }
        if ("overdue".equalsIgnoreCase(filter)) {
            return ResponseEntity.ok(emiPaymentService.getOverduePayments());
        }
        if (status != null) {
            return ResponseEntity.ok(emiPaymentService.getPaymentsByStatus(status));
        }
        return ResponseEntity.ok(emiPaymentService.getAllPayments());
    }

    @PostMapping("/{id}/pay")
    public ResponseEntity<EmiPaymentResponseDto> recordPayment(
            @PathVariable Long id,
            @Valid @RequestBody EmiPaymentRequestDto request) {
        return ResponseEntity.ok(emiPaymentService.recordPayment(id, request));
    }
}
