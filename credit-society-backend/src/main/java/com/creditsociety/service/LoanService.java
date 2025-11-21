package com.creditsociety.service;

import com.creditsociety.model.Loan;
import com.creditsociety.model.Member;
import com.creditsociety.repository.LoanRepository;
import com.creditsociety.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class LoanService {
    
    private final LoanRepository loanRepository;
    private final MemberRepository memberRepository;
    
    public List<Loan> getAllLoans() {
        log.debug("Fetching all loans");
        return loanRepository.findAll();
    }
    
    public Optional<Loan> getLoanById(Long id) {
        log.debug("Fetching loan with id: {}", id);
        return loanRepository.findById(id);
    }
    
    public Optional<Loan> getLoanByLoanNumber(String loanNumber) {
        log.debug("Fetching loan with loan number: {}", loanNumber);
        return loanRepository.findByLoanNumber(loanNumber);
    }
    
    public List<Loan> getLoansByMemberId(Long memberId) {
        log.debug("Fetching loans for member id: {}", memberId);
        return loanRepository.findByMemberId(memberId);
    }
    
    public List<Loan> getLoansByType(Loan.LoanType loanType) {
        log.debug("Fetching loans by type: {}", loanType);
        return loanRepository.findByLoanType(loanType);
    }
    
    public List<Loan> getLoansByStatus(Loan.LoanStatus loanStatus) {
        log.debug("Fetching loans by status: {}", loanStatus);
        return loanRepository.findByLoanStatus(loanStatus);
    }
    
    public Loan createLoan(Loan loan) {
        log.debug("Creating new loan for member id: {}", loan.getMember().getId());
        
        // Validate member exists
        Member member = memberRepository.findById(loan.getMember().getId())
                .orElseThrow(() -> new IllegalArgumentException("Member not found with id: " + loan.getMember().getId()));
        
        // Validate unique loan number
        if (loanRepository.existsByLoanNumber(loan.getLoanNumber())) {
            throw new IllegalArgumentException("Loan with loan number already exists: " + loan.getLoanNumber());
        }
        
        // Calculate monthly payment using EMI formula
        BigDecimal monthlyPayment = calculateMonthlyPayment(
            loan.getPrincipalAmount(), 
            loan.getInterestRate(), 
            loan.getLoanTermMonths()
        );
        
        loan.setMember(member);
        loan.setMonthlyPayment(monthlyPayment);
        loan.setOutstandingBalance(loan.getPrincipalAmount());
        
        if (loan.getEndDate() == null) {
            loan.setEndDate(loan.getStartDate().plusMonths(loan.getLoanTermMonths()));
        }
        
        return loanRepository.save(loan);
    }
    
    public Loan updateLoan(Long id, Loan loanDetails) {
        log.debug("Updating loan with id: {}", id);
        
        Loan loan = loanRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Loan not found with id: " + id));
        
        // Check for unique loan number if it's being changed
        if (!loan.getLoanNumber().equals(loanDetails.getLoanNumber()) && 
            loanRepository.existsByLoanNumber(loanDetails.getLoanNumber())) {
            throw new IllegalArgumentException("Loan with loan number already exists: " + loanDetails.getLoanNumber());
        }
        
        // Update fields
        loan.setLoanNumber(loanDetails.getLoanNumber());
        loan.setLoanType(loanDetails.getLoanType());
        loan.setPrincipalAmount(loanDetails.getPrincipalAmount());
        loan.setInterestRate(loanDetails.getInterestRate());
        loan.setLoanTermMonths(loanDetails.getLoanTermMonths());
        loan.setLoanStatus(loanDetails.getLoanStatus());
        loan.setPurpose(loanDetails.getPurpose());
        
        // Recalculate monthly payment if loan terms changed
        BigDecimal monthlyPayment = calculateMonthlyPayment(
            loan.getPrincipalAmount(), 
            loan.getInterestRate(), 
            loan.getLoanTermMonths()
        );
        loan.setMonthlyPayment(monthlyPayment);
        
        return loanRepository.save(loan);
    }
    
    public void deleteLoan(Long id) {
        log.debug("Deleting loan with id: {}", id);
        
        if (!loanRepository.existsById(id)) {
            throw new IllegalArgumentException("Loan not found with id: " + id);
        }
        
        loanRepository.deleteById(id);
    }
    
    public Loan approveLoan(Long loanId) {
        log.debug("Approving loan with id: {}", loanId);
        
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new IllegalArgumentException("Loan not found with id: " + loanId));
        
        loan.setLoanStatus(Loan.LoanStatus.APPROVED);
        return loanRepository.save(loan);
    }
    
    public Loan activateLoan(Long loanId) {
        log.debug("Activating loan with id: {}", loanId);
        
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new IllegalArgumentException("Loan not found with id: " + loanId));
        
        if (loan.getLoanStatus() != Loan.LoanStatus.APPROVED) {
            throw new IllegalStateException("Loan must be approved before activation");
        }
        
        loan.setLoanStatus(Loan.LoanStatus.ACTIVE);
        return loanRepository.save(loan);
    }
    
    public List<Loan> getOverdueLoans() {
        return loanRepository.findOverdueLoans(LocalDate.now());
    }
    
    public BigDecimal getTotalOutstandingBalanceByMemberId(Long memberId) {
        BigDecimal total = loanRepository.getTotalOutstandingBalanceByMemberId(memberId);
        return total != null ? total : BigDecimal.ZERO;
    }
    
    public String generateLoanNumber(Loan.LoanType loanType) {
        String prefix = switch (loanType) {
            case PERSONAL -> "PL";
            case HOME -> "HL";
            case VEHICLE -> "VL";
            case EDUCATION -> "EL";
            case BUSINESS -> "BL";
            case GOLD -> "GL";
            case AGRICULTURE -> "AL";
        };
        
        String timestamp = String.valueOf(System.currentTimeMillis());
        return prefix + timestamp.substring(timestamp.length() - 10);
    }
    
    private BigDecimal calculateMonthlyPayment(BigDecimal principal, BigDecimal annualRate, Integer termMonths) {
        if (annualRate.compareTo(BigDecimal.ZERO) == 0) {
            return principal.divide(BigDecimal.valueOf(termMonths), 2, RoundingMode.HALF_UP);
        }
        
        BigDecimal monthlyRate = annualRate.divide(BigDecimal.valueOf(1200), 10, RoundingMode.HALF_UP);
        BigDecimal onePlusRate = BigDecimal.ONE.add(monthlyRate);
        BigDecimal power = onePlusRate.pow(termMonths);
        
        BigDecimal numerator = principal.multiply(monthlyRate).multiply(power);
        BigDecimal denominator = power.subtract(BigDecimal.ONE);
        
        return numerator.divide(denominator, 2, RoundingMode.HALF_UP);
    }
}