package com.creditsociety.manager;

import com.creditsociety.model.*;
import com.creditsociety.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Component
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CreditSocietyManager {
    
    private final MemberService memberService;
    private final AccountService accountService;
    private final LoanService loanService;
    private final TransactionService transactionService;
    
    /**
     * Complete member onboarding process
     */
    public Member onboardNewMember(Member member) {
        log.info("Starting member onboarding process for: {}", member.getEmail());
        
        // Generate member number if not provided
        if (member.getMemberNumber() == null || member.getMemberNumber().isEmpty()) {
            member.setMemberNumber(memberService.generateMemberNumber());
        }
        
        // Create member
        Member savedMember = memberService.createMember(member);
        
        // Create default savings account
        Account savingsAccount = new Account();
        savingsAccount.setAccountNumber(accountService.generateAccountNumber(Account.AccountType.SAVINGS));
        savingsAccount.setAccountType(Account.AccountType.SAVINGS);
        savingsAccount.setBalance(BigDecimal.ZERO);
        savingsAccount.setInterestRate(new BigDecimal("3.5"));
        savingsAccount.setMember(savedMember);
        
        accountService.createAccount(savingsAccount);
        
        log.info("Member onboarding completed for: {}", savedMember.getEmail());
        return savedMember;
    }
    
    /**
     * Process loan application with complete workflow
     */
    public Loan processLoanApplication(Loan loan) {
        log.info("Processing loan application for member: {}", loan.getMember().getId());
        
        // Validate member eligibility
        Member member = memberService.getMemberById(loan.getMember().getId())
                .orElseThrow(() -> new IllegalArgumentException("Member not found"));
        
        if (member.getMemberStatus() != Member.MemberStatus.ACTIVE) {
            throw new IllegalStateException("Member must be active to apply for loan");
        }
        
        // Check existing loan obligations
        BigDecimal existingLoanBalance = loanService.getTotalOutstandingBalanceByMemberId(member.getId());
        BigDecimal totalAccountBalance = accountService.getTotalBalanceByMemberId(member.getId());
        
        // Simple eligibility check - total outstanding loans should not exceed 5x account balance
        if (existingLoanBalance.add(loan.getPrincipalAmount()).compareTo(totalAccountBalance.multiply(new BigDecimal("5"))) > 0) {
            throw new IllegalStateException("Loan amount exceeds eligibility criteria");
        }
        
        // Generate loan number if not provided
        if (loan.getLoanNumber() == null || loan.getLoanNumber().isEmpty()) {
            loan.setLoanNumber(loanService.generateLoanNumber(loan.getLoanType()));
        }
        
        // Create loan
        Loan savedLoan = loanService.createLoan(loan);
        
        log.info("Loan application processed successfully: {}", savedLoan.getLoanNumber());
        return savedLoan;
    }
    
    /**
     * Complete loan disbursement process
     */
    public void disburseLoan(Long loanId, Long accountId) {
        log.info("Disbursing loan: {} to account: {}", loanId, accountId);
        
        Loan loan = loanService.getLoanById(loanId)
                .orElseThrow(() -> new IllegalArgumentException("Loan not found"));
        
        if (loan.getLoanStatus() != Loan.LoanStatus.APPROVED) {
            throw new IllegalStateException("Loan must be approved before disbursement");
        }
        
        Account account = accountService.getAccountById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
        
        // Verify account belongs to loan member
        if (!account.getMember().getId().equals(loan.getMember().getId())) {
            throw new IllegalStateException("Account does not belong to loan member");
        }
        
        // Process loan disbursement transaction
        Transaction disbursementTransaction = new Transaction();
        disbursementTransaction.setTransactionNumber(transactionService.generateTransactionNumber());
        disbursementTransaction.setTransactionType(Transaction.TransactionType.LOAN_DISBURSEMENT);
        disbursementTransaction.setAmount(loan.getPrincipalAmount());
        disbursementTransaction.setDescription("Loan disbursement - " + loan.getLoanNumber());
        disbursementTransaction.setReferenceNumber(loan.getLoanNumber());
        disbursementTransaction.setAccount(account);
        
        // Update account balance
        BigDecimal newBalance = account.getBalance().add(loan.getPrincipalAmount());
        account.setBalance(newBalance);
        disbursementTransaction.setBalanceAfter(newBalance);
        
        accountService.updateAccount(account.getId(), account);
        transactionService.createTransaction(disbursementTransaction);
        
        // Activate loan
        loanService.activateLoan(loanId);
        
        log.info("Loan disbursement completed: {}", loan.getLoanNumber());
    }
    
    /**
     * Get comprehensive member financial summary
     */
    public Map<String, Object> getMemberFinancialSummary(Long memberId) {
        log.debug("Generating financial summary for member: {}", memberId);
        
        Member member = memberService.getMemberById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("Member not found"));
        
        List<Account> accounts = accountService.getAccountsByMemberId(memberId);
        List<Loan> loans = loanService.getLoansByMemberId(memberId);
        List<Transaction> recentTransactions = transactionService.getTransactionsByMemberId(memberId);
        
        BigDecimal totalAccountBalance = accountService.getTotalBalanceByMemberId(memberId);
        BigDecimal totalLoanBalance = loanService.getTotalOutstandingBalanceByMemberId(memberId);
        
        Map<String, Object> summary = new HashMap<>();
        summary.put("member", member);
        summary.put("accounts", accounts);
        summary.put("loans", loans);
        summary.put("recentTransactions", recentTransactions.stream().limit(10).toList());
        summary.put("totalAccountBalance", totalAccountBalance);
        summary.put("totalLoanBalance", totalLoanBalance);
        summary.put("netWorth", totalAccountBalance.subtract(totalLoanBalance));
        
        return summary;
    }
    
    /**
     * Get society dashboard statistics
     */
    public Map<String, Object> getSocietyDashboard() {
        log.debug("Generating society dashboard statistics");
        
        Map<String, Object> dashboard = new HashMap<>();
        
        // Member statistics
        Long totalMembers = memberService.getMemberCountByStatus(Member.MemberStatus.ACTIVE);
        Long inactiveMembers = memberService.getMemberCountByStatus(Member.MemberStatus.INACTIVE);
        List<Member> recentMembers = memberService.getRecentMembers(30);
        
        // Account statistics
        List<Account> allAccounts = accountService.getAllAccounts();
        BigDecimal totalDeposits = allAccounts.stream()
                .map(Account::getBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // Loan statistics
        List<Loan> allLoans = loanService.getAllLoans();
        List<Loan> activeLoans = loanService.getLoansByStatus(Loan.LoanStatus.ACTIVE);
        List<Loan> overdueLoans = loanService.getOverdueLoans();
        
        BigDecimal totalLoanAmount = allLoans.stream()
                .map(Loan::getPrincipalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalOutstanding = activeLoans.stream()
                .map(Loan::getOutstandingBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        dashboard.put("totalMembers", totalMembers);
        dashboard.put("inactiveMembers", inactiveMembers);
        dashboard.put("recentMembers", recentMembers.size());
        dashboard.put("totalAccounts", allAccounts.size());
        dashboard.put("totalDeposits", totalDeposits);
        dashboard.put("totalLoans", allLoans.size());
        dashboard.put("activeLoans", activeLoans.size());
        dashboard.put("overdueLoans", overdueLoans.size());
        dashboard.put("totalLoanAmount", totalLoanAmount);
        dashboard.put("totalOutstanding", totalOutstanding);
        
        return dashboard;
    }
    
    /**
     * Process monthly interest calculation for all savings accounts
     */
    public void processMonthlyInterest() {
        log.info("Processing monthly interest for all savings accounts");
        
        List<Account> savingsAccounts = accountService.getActiveAccountsByType(Account.AccountType.SAVINGS);
        
        for (Account account : savingsAccounts) {
            if (account.getBalance().compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal monthlyInterest = account.getBalance()
                        .multiply(account.getInterestRate())
                        .divide(new BigDecimal("1200"), 2, java.math.RoundingMode.HALF_UP);
                
                // Create interest credit transaction
                Transaction interestTransaction = new Transaction();
                interestTransaction.setTransactionNumber(transactionService.generateTransactionNumber());
                interestTransaction.setTransactionType(Transaction.TransactionType.INTEREST_CREDIT);
                interestTransaction.setAmount(monthlyInterest);
                interestTransaction.setDescription("Monthly interest credit");
                interestTransaction.setAccount(account);
                
                // Update account balance
                BigDecimal newBalance = account.getBalance().add(monthlyInterest);
                account.setBalance(newBalance);
                interestTransaction.setBalanceAfter(newBalance);
                
                accountService.updateAccount(account.getId(), account);
                transactionService.createTransaction(interestTransaction);
            }
        }
        
        log.info("Monthly interest processing completed");
    }
}