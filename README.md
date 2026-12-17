# Loan and EMI Tracker — Full-Stack Java OOP Web Application

A complete, production-structured **Banking & Finance Loan and EMI Tracker** built with **Java, Spring Boot, Spring Data JPA, Hibernate, Spring Security, MySQL, Bootstrap 5, and Chart.js**.

## Architecture & OOP Concepts Demonstrated

- **Layered Architecture**: `Controller` -> `Service` -> `Repository` -> `Entity` -> `DTO`
- **Encapsulation**: Private fields, constructors, getters/setters with input normalization & Bean Validation (`@Valid`)
- **Inheritance**: `BaseEntity` (`@MappedSuperclass`) providing common `id`, `createdAt`, and `updatedAt` audit fields
- **Abstraction**: Service interfaces (`BorrowerService`, `LoanService`, `EmiPaymentService`, `DashboardService`, `EmiCalculator`)
- **Polymorphism**: `ReducingBalanceEmiCalculator` implementing `EmiCalculator` with `BigDecimal` precision and zero-interest loan handling
- **Association**: `Borrower (1) <-> (Many) Loan (1) <-> (Many) EmiPayment`
- **Exception Handling**: Custom exceptions (`BorrowerNotFoundException`, `LoanNotFoundException`, `InvalidPaymentException`, `DuplicateResourceException`) + `GlobalExceptionHandler`

## Local Development Setup

1. **MySQL Database**:
   - Ensure MySQL Server 8.0+ is running on `localhost:3306`.
   - Update `spring.datasource.username` and `spring.datasource.password` in `src/main/resources/application.properties` if your MySQL credentials differ from `root`/`root`.
   - Optionally run `database/schema.sql` (or let Spring Boot auto-create `loan_emi_tracker` on startup).

2. **Run the Application**:
   ```bash
   mvn spring-boot:run
   ```
   (Or run `LoanEmiTrackerApplication.java` directly from IntelliJ IDEA / Eclipse / VS Code.)

3. **Access & Default Admin Credentials**:
   - URL: `http://localhost:8080`
   - Username: `admin`
   - Password: `admin123`
   - Sample borrowers, loans, and EMI schedules are automatically seeded on first startup by `DataInitializer.java`.
