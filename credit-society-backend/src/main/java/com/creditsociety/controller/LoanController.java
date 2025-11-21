package com.creditsociety.controller;

import com.creditsociety.manager.CreditSocietyManager;
import com.creditsociety.model.Loan;
import com.creditsociety.service.LoanService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/loans")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "http://localhost:4200")
public class LoanController {
    
    private final LoanService loanService;
    private final CreditSocietyManager creditSocietyManager;
    
    @RequestMapping(method = RequestMethod.GET)
    public ResponseEntity<List<Loan>> getAllLoans() {
        log.info("GET request to fetch all loans");
        List<Loan> loans = loanService.getAllLoans();
        return ResponseEntity.ok(loans);
    }
    
    @RequestMapping(value = "/{id}", method = RequestMethod.GET)
    public ResponseEntity<Loan> getLoanById(@PathVariable Long id) {
        log.info("GET request to fetch loan with id: {}", id);
        return loanService.getLoanById(id)
                .map(loan -> ResponseEntity.ok(loan))
                .orElse(ResponseEntity.notFound().build());
    }
    
    @RequestMapping(value = "/loan-number/{loanNumber}", method = RequestMethod.GET)
    public ResponseEntity<Loan> getLoanByLoanNumber(@PathVariable String loanNumber) {
        log.info("GET request to fetch loan with loan number: {}", loanNumber);
        return loanService.getLoanByLoanNumber(loanNumber)
                .map(loan -> ResponseEntity.ok(loan))
                .orElse(ResponseEntity.notFound().build());
    }
    
    @RequestMapping(value = "/member/{memberId}", method = RequestMethod.GET)
    public ResponseEntity<List<Loan>> getLoansByMemberId(@PathVariable Long memberId) {
        log.info("GET request to fetch loans for member id: {}", memberId);
        List<Loan> loans = loanService.getLoansByMemberId(memberId);
        return ResponseEntity.ok(loans);
    }
    
    @RequestMapping(value = "/type/{loanType}", method = RequestMethod.GET)
    public ResponseEntity<List<Loan>> getLoansByType(@PathVariable Loan.LoanType loanType) {
        log.info("GET request to fetch loans by type: {}", loanType);
        List<Loan> loans = loanService.getLoansByType(loanType);
        return ResponseEntity.ok(loans);
    }
    
    @RequestMapping(value = "/status/{loanStatus}", method = RequestMethod.GET)
    public ResponseEntity<List<Loan>> getLoansByStatus(@PathVariable Loan.LoanStatus loanStatus) {
        log.info("GET request to fetch loans by status: {}", loanStatus);
        List<Loan> loans = loanService.getLoansByStatus(loanStatus);
        return ResponseEntity.ok(loans);
    }
    
    @RequestMapping(value = "/overdue", method = RequestMethod.GET)
    public ResponseEntity<List<Loan>> getOverdueLoans() {
        log.info("GET request to fetch overdue loans");
        List<Loan> overdueLoans = loanService.getOverdueLoans();
        return ResponseEntity.ok(overdueLoans);
    }
    
    @RequestMapping(method = RequestMethod.POST)
    public ResponseEntity<Loan> createLoan(@Valid @RequestBody Loan loan) {
        log.info("POST request to create new loan for member id: {}", loan.getMember().getId());
        try {
            // Generate loan number if not provided
            if (loan.getLoanNumber() == null || loan.getLoanNumber().isEmpty()) {
                loan.setLoanNumber(loanService.generateLoanNumber(loan.getLoanType()));
            }
            
            Loan createdLoan = loanService.createLoan(loan);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdLoan);
        } catch (IllegalArgumentException | IllegalStateException e) {
            log.error("Error creating loan: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @RequestMapping(value = "/apply", method = RequestMethod.POST)
    public ResponseEntity<Loan> applyForLoan(@Valid @RequestBody Loan loan) {
        log.info("POST request to apply for loan for member id: {}", loan.getMember().getId());
        try {
            Loan processedLoan = creditSocietyManager.processLoanApplication(loan);
            return ResponseEntity.status(HttpStatus.CREATED).body(processedLoan);
        } catch (IllegalArgumentException | IllegalStateException e) {
            log.error("Error processing loan application: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @RequestMapping(value = "/{id}", method = RequestMethod.PUT)
    public ResponseEntity<Loan> updateLoan(@PathVariable Long id, @Valid @RequestBody Loan loanDetails) {
        log.info("PUT request to update loan with id: {}", id);
        try {
            Loan updatedLoan = loanService.updateLoan(id, loanDetails);
            return ResponseEntity.ok(updatedLoan);
        } catch (IllegalArgumentException e) {
            log.error("Error updating loan: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
    public ResponseEntity<Void> deleteLoan(@PathVariable Long id) {
        log.info("DELETE request to delete loan with id: {}", id);
        try {
            loanService.deleteLoan(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            log.error("Error deleting loan: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    @RequestMapping(value = "/{id}/approve", method = RequestMethod.PUT)
    public ResponseEntity<Loan> approveLoan(@PathVariable Long id) {
        log.info("PUT request to approve loan with id: {}", id);
        try {
            Loan approvedLoan = loanService.approveLoan(id);
            return ResponseEntity.ok(approvedLoan);
        } catch (IllegalArgumentException e) {
            log.error("Error approving loan: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @RequestMapping(value = "/{id}/activate", method = RequestMethod.PUT)
    public ResponseEntity<Loan> activateLoan(@PathVariable Long id) {
        log.info("PUT request to activate loan with id: {}", id);
        try {
            Loan activatedLoan = loanService.activateLoan(id);
            return ResponseEntity.ok(activatedLoan);
        } catch (IllegalArgumentException | IllegalStateException e) {
            log.error("Error activating loan: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @RequestMapping(value = "/{loanId}/disburse/{accountId}", method = RequestMethod.POST)
    public ResponseEntity<Void> disburseLoan(@PathVariable Long loanId, @PathVariable Long accountId) {
        log.info("POST request to disburse loan {} to account {}", loanId, accountId);
        try {
            creditSocietyManager.disburseLoan(loanId, accountId);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException | IllegalStateException e) {
            log.error("Error disbursing loan: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @RequestMapping(value = "/member/{memberId}/total-outstanding", method = RequestMethod.GET)
    public ResponseEntity<BigDecimal> getTotalOutstandingBalanceByMemberId(@PathVariable Long memberId) {
        log.info("GET request to fetch total outstanding balance for member id: {}", memberId);
        BigDecimal totalOutstanding = loanService.getTotalOutstandingBalanceByMemberId(memberId);
        return ResponseEntity.ok(totalOutstanding);
    }
    
    @RequestMapping(value = "/generate-loan-number/{loanType}", method = RequestMethod.GET)
    public ResponseEntity<String> generateLoanNumber(@PathVariable Loan.LoanType loanType) {
        log.info("GET request to generate loan number for type: {}", loanType);
        String loanNumber = loanService.generateLoanNumber(loanType);
        return ResponseEntity.ok(loanNumber);
    }
}