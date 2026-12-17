package com.banking.loanemi.config;

import com.banking.loanemi.dto.EmiPaymentRequestDto;
import com.banking.loanemi.dto.LoanRequestDto;
import com.banking.loanemi.dto.LoanResponseDto;
import com.banking.loanemi.entity.AdminUser;
import com.banking.loanemi.entity.Borrower;
import com.banking.loanemi.enums.LoanType;
import com.banking.loanemi.repository.AdminUserRepository;
import com.banking.loanemi.repository.BorrowerRepository;
import com.banking.loanemi.service.BorrowerService;
import com.banking.loanemi.service.EmiPaymentService;
import com.banking.loanemi.service.LoanService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Seeds initial Admin account and sample banking data if database is empty.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final AdminUserRepository adminUserRepository;
    private final BorrowerRepository borrowerRepository;
    private final BorrowerService borrowerService;
    private final LoanService loanService;
    private final EmiPaymentService emiPaymentService;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(AdminUserRepository adminUserRepository,
                           BorrowerRepository borrowerRepository,
                           BorrowerService borrowerService,
                           LoanService loanService,
                           EmiPaymentService emiPaymentService,
                           PasswordEncoder passwordEncoder) {
        this.adminUserRepository = adminUserRepository;
        this.borrowerRepository = borrowerRepository;
        this.borrowerService = borrowerService;
        this.loanService = loanService;
        this.emiPaymentService = emiPaymentService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (adminUserRepository.count() == 0) {
            AdminUser admin = new AdminUser(
                    "admin",
                    passwordEncoder.encode("admin123"),
                    "Bank Administrator"
            );
            adminUserRepository.save(admin);
        }

        if (borrowerRepository.count() == 0) {
            Borrower b1 = borrowerService.createBorrower(new Borrower(
                    "Aarav Sharma", "aarav.sharma@example.com", "+91-9876543210",
                    "42 MG Road, Bengaluru, Karnataka", LocalDate.of(1992, 5, 14), "PAN-ABCS1234F"));
            Borrower b2 = borrowerService.createBorrower(new Borrower(
                    "Priya Nair", "priya.nair@example.com", "+91-9822334455",
                    "18 Marine Drive, Mumbai, Maharashtra", LocalDate.of(1989, 11, 22), "PAN-XYZP9876K"));
            Borrower b3 = borrowerService.createBorrower(new Borrower(
                    "Rohan Verma", "rohan.verma@example.com", "+91-9911223344",
                    "75 Park Street, Kolkata, West Bengal", LocalDate.of(1995, 2, 8), "PAN-LMNV5432Q"));
            Borrower b4 = borrowerService.createBorrower(new Borrower(
                    "Sneha Reddy", "sneha.reddy@example.com", "+91-9848012345",
                    "12 Banjara Hills, Hyderabad, Telangana", LocalDate.of(1991, 8, 19), "PAN-SNHR8821M"));
            Borrower b5 = borrowerService.createBorrower(new Borrower(
                    "Vikram Patel", "vikram.patel@example.com", "+91-9725098765",
                    "88 CG Road, Ahmedabad, Gujarat", LocalDate.of(1987, 1, 30), "PAN-VKMP4410N"));
            Borrower b6 = borrowerService.createBorrower(new Borrower(
                    "Ananya Iyer", "ananya.iyer@example.com", "+91-9840112233",
                    "5 Boat Club Road, Chennai, Tamil Nadu", LocalDate.of(1993, 10, 5), "PAN-ANYI7732P"));

            // Create sample loans
            LoanRequestDto l1 = new LoanRequestDto();
            l1.setBorrowerId(b1.getId());
            l1.setLoanType(LoanType.HOME_LOAN);
            l1.setPrincipalAmount(new BigDecimal("500000.00"));
            l1.setAnnualInterestRate(new BigDecimal("8.50"));
            l1.setTenureMonths(24);
            l1.setLoanStartDate(LocalDate.now().minusMonths(4));
            LoanResponseDto savedL1 = loanService.createLoan(l1);

            LoanRequestDto l2 = new LoanRequestDto();
            l2.setBorrowerId(b2.getId());
            l2.setLoanType(LoanType.VEHICLE_LOAN);
            l2.setPrincipalAmount(new BigDecimal("250000.00"));
            l2.setAnnualInterestRate(new BigDecimal("9.25"));
            l2.setTenureMonths(12);
            l2.setLoanStartDate(LocalDate.now().minusMonths(2));
            LoanResponseDto savedL2 = loanService.createLoan(l2);

            LoanRequestDto l3 = new LoanRequestDto();
            l3.setBorrowerId(b3.getId());
            l3.setLoanType(LoanType.EDUCATION_LOAN);
            l3.setPrincipalAmount(new BigDecimal("150000.00"));
            l3.setAnnualInterestRate(new BigDecimal("7.00"));
            l3.setTenureMonths(18);
            l3.setLoanStartDate(LocalDate.now().minusMonths(1));
            loanService.createLoan(l3);

            LoanRequestDto l4 = new LoanRequestDto();
            l4.setBorrowerId(b4.getId());
            l4.setLoanType(LoanType.PERSONAL_LOAN);
            l4.setPrincipalAmount(new BigDecimal("100000.00"));
            l4.setAnnualInterestRate(new BigDecimal("11.50"));
            l4.setTenureMonths(12);
            l4.setLoanStartDate(LocalDate.now().minusMonths(3));
            LoanResponseDto savedL4 = loanService.createLoan(l4);

            LoanRequestDto l5 = new LoanRequestDto();
            l5.setBorrowerId(b5.getId());
            l5.setLoanType(LoanType.BUSINESS_LOAN);
            l5.setPrincipalAmount(new BigDecimal("750000.00"));
            l5.setAnnualInterestRate(new BigDecimal("10.25"));
            l5.setTenureMonths(36);
            l5.setLoanStartDate(LocalDate.now().minusMonths(2));
            LoanResponseDto savedL5 = loanService.createLoan(l5);

            LoanRequestDto l6 = new LoanRequestDto();
            l6.setBorrowerId(b6.getId());
            l6.setLoanType(LoanType.PERSONAL_LOAN);
            l6.setPrincipalAmount(new BigDecimal("80000.00"));
            l6.setAnnualInterestRate(new BigDecimal("0.00"));
            l6.setTenureMonths(8);
            l6.setLoanStartDate(LocalDate.now().minusMonths(1));
            loanService.createLoan(l6);

            // Record a couple of sample EMI payments
            var l1Emis = emiPaymentService.getPaymentsByLoanId(savedL1.getId());
            if (l1Emis.size() >= 2) {
                EmiPaymentRequestDto p1 = new EmiPaymentRequestDto();
                p1.setAmount(l1Emis.get(0).getEmiAmount());
                p1.setPaymentDate(LocalDate.now().minusMonths(3));
                p1.setTransactionReference("TXN-SEED-001");
                emiPaymentService.recordPayment(l1Emis.get(0).getId(), p1);

                EmiPaymentRequestDto p2 = new EmiPaymentRequestDto();
                p2.setAmount(l1Emis.get(1).getEmiAmount());
                p2.setPaymentDate(LocalDate.now().minusMonths(2));
                p2.setTransactionReference("TXN-SEED-002");
                emiPaymentService.recordPayment(l1Emis.get(1).getId(), p2);
            }

            var l2Emis = emiPaymentService.getPaymentsByLoanId(savedL2.getId());
            if (!l2Emis.isEmpty()) {
                EmiPaymentRequestDto p3 = new EmiPaymentRequestDto();
                p3.setAmount(l2Emis.get(0).getEmiAmount());
                p3.setPaymentDate(LocalDate.now().minusMonths(1));
                p3.setTransactionReference("TXN-SEED-003");
                emiPaymentService.recordPayment(l2Emis.get(0).getId(), p3);
            }

            var l4Emis = emiPaymentService.getPaymentsByLoanId(savedL4.getId());
            if (l4Emis.size() >= 2) {
                EmiPaymentRequestDto p4 = new EmiPaymentRequestDto();
                p4.setAmount(l4Emis.get(0).getEmiAmount());
                p4.setPaymentDate(LocalDate.now().minusMonths(2));
                p4.setTransactionReference("TXN-SEED-004");
                emiPaymentService.recordPayment(l4Emis.get(0).getId(), p4);
            }

            var l5Emis = emiPaymentService.getPaymentsByLoanId(savedL5.getId());
            if (!l5Emis.isEmpty()) {
                EmiPaymentRequestDto p5 = new EmiPaymentRequestDto();
                p5.setAmount(l5Emis.get(0).getEmiAmount());
                p5.setPaymentDate(LocalDate.now().minusMonths(1));
                p5.setTransactionReference("TXN-SEED-005");
                emiPaymentService.recordPayment(l5Emis.get(0).getId(), p5);
            }
        }
    }
}
