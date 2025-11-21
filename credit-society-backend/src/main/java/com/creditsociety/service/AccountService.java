package com.creditsociety.service;

import com.creditsociety.model.Account;
import com.creditsociety.model.Member;
import com.creditsociety.repository.AccountRepository;
import com.creditsociety.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AccountService {
    
    private final AccountRepository accountRepository;
    private final MemberRepository memberRepository;
    
    public List<Account> getAllAccounts() {
        log.debug("Fetching all accounts");
        return accountRepository.findAll();
    }
    
    public Optional<Account> getAccountById(Long id) {
        log.debug("Fetching account with id: {}", id);
        return accountRepository.findById(id);
    }
    
    public Optional<Account> getAccountByAccountNumber(String accountNumber) {
        log.debug("Fetching account with account number: {}", accountNumber);
        return accountRepository.findByAccountNumber(accountNumber);
    }
    
    public List<Account> getAccountsByMemberId(Long memberId) {
        log.debug("Fetching accounts for member id: {}", memberId);
        return accountRepository.findByMemberId(memberId);
    }
    
    public List<Account> getAccountsByType(Account.AccountType accountType) {
        log.debug("Fetching accounts by type: {}", accountType);
        return accountRepository.findByAccountType(accountType);
    }
    
    public List<Account> getAccountsByStatus(Account.AccountStatus accountStatus) {
        log.debug("Fetching accounts by status: {}", accountStatus);
        return accountRepository.findByAccountStatus(accountStatus);
    }
    
    public Account createAccount(Account account) {
        log.debug("Creating new account for member id: {}", account.getMember().getId());
        
        // Validate member exists
        Member member = memberRepository.findById(account.getMember().getId())
                .orElseThrow(() -> new IllegalArgumentException("Member not found with id: " + account.getMember().getId()));
        
        // Validate unique account number
        if (accountRepository.existsByAccountNumber(account.getAccountNumber())) {
            throw new IllegalArgumentException("Account with account number already exists: " + account.getAccountNumber());
        }
        
        account.setMember(member);
        return accountRepository.save(account);
    }
    
    public Account updateAccount(Long id, Account accountDetails) {
        log.debug("Updating account with id: {}", id);
        
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Account not found with id: " + id));
        
        // Check for unique account number if it's being changed
        if (!account.getAccountNumber().equals(accountDetails.getAccountNumber()) && 
            accountRepository.existsByAccountNumber(accountDetails.getAccountNumber())) {
            throw new IllegalArgumentException("Account with account number already exists: " + accountDetails.getAccountNumber());
        }
        
        // Update fields
        account.setAccountNumber(accountDetails.getAccountNumber());
        account.setAccountType(accountDetails.getAccountType());
        account.setBalance(accountDetails.getBalance());
        account.setInterestRate(accountDetails.getInterestRate());
        account.setAccountStatus(accountDetails.getAccountStatus());
        
        return accountRepository.save(account);
    }
    
    public void deleteAccount(Long id) {
        log.debug("Deleting account with id: {}", id);
        
        if (!accountRepository.existsById(id)) {
            throw new IllegalArgumentException("Account not found with id: " + id);
        }
        
        accountRepository.deleteById(id);
    }
    
    public Account updateBalance(Long accountId, BigDecimal newBalance) {
        log.debug("Updating balance for account id: {} to: {}", accountId, newBalance);
        
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found with id: " + accountId));
        
        account.setBalance(newBalance);
        return accountRepository.save(account);
    }
    
    public BigDecimal getTotalBalanceByMemberId(Long memberId) {
        BigDecimal total = accountRepository.getTotalBalanceByMemberId(memberId);
        return total != null ? total : BigDecimal.ZERO;
    }
    
    public List<Account> getAccountsWithMinimumBalance(BigDecimal minBalance) {
        return accountRepository.findAccountsWithMinimumBalance(minBalance);
    }
    
    public List<Account> getActiveAccountsByType(Account.AccountType accountType) {
        return accountRepository.findActiveAccountsByType(accountType);
    }
    
    public String generateAccountNumber(Account.AccountType accountType) {
        String prefix = switch (accountType) {
            case SAVINGS -> "SAV";
            case CURRENT -> "CUR";
            case FIXED_DEPOSIT -> "FD";
            case RECURRING_DEPOSIT -> "RD";
        };
        
        String timestamp = String.valueOf(System.currentTimeMillis());
        return prefix + timestamp.substring(timestamp.length() - 10);
    }
}