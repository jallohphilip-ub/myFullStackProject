package com.creditsociety.service;

import com.creditsociety.model.Account;
import com.creditsociety.model.Transaction;
import com.creditsociety.repository.AccountRepository;
import com.creditsociety.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TransactionService {
    
    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    
    public List<Transaction> getAllTransactions() {
        log.debug("Fetching all transactions");
        return transactionRepository.findAll();
    }
    
    public Optional<Transaction> getTransactionById(Long id) {
        log.debug("Fetching transaction with id: {}", id);
        return transactionRepository.findById(id);
    }
    
    public Optional<Transaction> getTransactionByTransactionNumber(String transactionNumber) {
        log.debug("Fetching transaction with transaction number: {}", transactionNumber);
        return transactionRepository.findByTransactionNumber(transactionNumber);
    }
    
    public List<Transaction> getTransactionsByAccountId(Long accountId) {
        log.debug("Fetching transactions for account id: {}", accountId);
        return transactionRepository.findByAccountIdOrderByTransactionDateDesc(accountId);
    }
    
    public List<Transaction> getTransactionsByMemberId(Long memberId) {
        log.debug("Fetching transactions for member id: {}", memberId);
        return transactionRepository.findTransactionsByMemberId(memberId);
    }
    
    public List<Transaction> getTransactionsByType(Transaction.TransactionType transactionType) {
        log.debug("Fetching transactions by type: {}", transactionType);
        return transactionRepository.findByTransactionType(transactionType);
    }
    
    public Transaction createTransaction(Transaction transaction) {
        log.debug("Creating new transaction for account id: {}", transaction.getAccount().getId());
        
        // Validate account exists
        Account account = accountRepository.findById(transaction.getAccount().getId())
                .orElseThrow(() -> new IllegalArgumentException("Account not found with id: " + transaction.getAccount().getId()));
        
        // Validate unique transaction number
        if (transactionRepository.existsByTransactionNumber(transaction.getTransactionNumber())) {
            throw new IllegalArgumentException("Transaction with transaction number already exists: " + transaction.getTransactionNumber());
        }
        
        transaction.setAccount(account);
        return transactionRepository.save(transaction);
    }
    
    public Transaction processDeposit(Long accountId, BigDecimal amount, String description) {
        log.debug("Processing deposit for account id: {} amount: {}", accountId, amount);
        
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found with id: " + accountId));
        
        if (account.getAccountStatus() != Account.AccountStatus.ACTIVE) {
            throw new IllegalStateException("Cannot deposit to inactive account");
        }
        
        // Update account balance
        BigDecimal newBalance = account.getBalance().add(amount);
        account.setBalance(newBalance);
        accountRepository.save(account);
        
        // Create transaction record
        Transaction transaction = new Transaction();
        transaction.setTransactionNumber(generateTransactionNumber());
        transaction.setTransactionType(Transaction.TransactionType.DEPOSIT);
        transaction.setAmount(amount);
        transaction.setDescription(description);
        transaction.setBalanceAfter(newBalance);
        transaction.setAccount(account);
        transaction.setTransactionStatus(Transaction.TransactionStatus.COMPLETED);
        
        return transactionRepository.save(transaction);
    }
    
    public Transaction processWithdrawal(Long accountId, BigDecimal amount, String description) {
        log.debug("Processing withdrawal for account id: {} amount: {}", accountId, amount);
        
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found with id: " + accountId));
        
        if (account.getAccountStatus() != Account.AccountStatus.ACTIVE) {
            throw new IllegalStateException("Cannot withdraw from inactive account");
        }
        
        if (account.getBalance().compareTo(amount) < 0) {
            throw new IllegalStateException("Insufficient balance for withdrawal");
        }
        
        // Update account balance
        BigDecimal newBalance = account.getBalance().subtract(amount);
        account.setBalance(newBalance);
        accountRepository.save(account);
        
        // Create transaction record
        Transaction transaction = new Transaction();
        transaction.setTransactionNumber(generateTransactionNumber());
        transaction.setTransactionType(Transaction.TransactionType.WITHDRAWAL);
        transaction.setAmount(amount);
        transaction.setDescription(description);
        transaction.setBalanceAfter(newBalance);
        transaction.setAccount(account);
        transaction.setTransactionStatus(Transaction.TransactionStatus.COMPLETED);
        
        return transactionRepository.save(transaction);
    }
    
    public void processTransfer(Long fromAccountId, Long toAccountId, BigDecimal amount, String description) {
        log.debug("Processing transfer from account {} to account {} amount: {}", fromAccountId, toAccountId, amount);
        
        // Process withdrawal from source account
        processWithdrawalForTransfer(fromAccountId, amount, "Transfer out: " + description);
        
        // Process deposit to destination account
        processDepositForTransfer(toAccountId, amount, "Transfer in: " + description);
    }
    
    private Transaction processWithdrawalForTransfer(Long accountId, BigDecimal amount, String description) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found with id: " + accountId));
        
        if (account.getBalance().compareTo(amount) < 0) {
            throw new IllegalStateException("Insufficient balance for transfer");
        }
        
        BigDecimal newBalance = account.getBalance().subtract(amount);
        account.setBalance(newBalance);
        accountRepository.save(account);
        
        Transaction transaction = new Transaction();
        transaction.setTransactionNumber(generateTransactionNumber());
        transaction.setTransactionType(Transaction.TransactionType.TRANSFER_OUT);
        transaction.setAmount(amount);
        transaction.setDescription(description);
        transaction.setBalanceAfter(newBalance);
        transaction.setAccount(account);
        transaction.setTransactionStatus(Transaction.TransactionStatus.COMPLETED);
        
        return transactionRepository.save(transaction);
    }
    
    private Transaction processDepositForTransfer(Long accountId, BigDecimal amount, String description) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found with id: " + accountId));
        
        BigDecimal newBalance = account.getBalance().add(amount);
        account.setBalance(newBalance);
        accountRepository.save(account);
        
        Transaction transaction = new Transaction();
        transaction.setTransactionNumber(generateTransactionNumber());
        transaction.setTransactionType(Transaction.TransactionType.TRANSFER_IN);
        transaction.setAmount(amount);
        transaction.setDescription(description);
        transaction.setBalanceAfter(newBalance);
        transaction.setAccount(account);
        transaction.setTransactionStatus(Transaction.TransactionStatus.COMPLETED);
        
        return transactionRepository.save(transaction);
    }
    
    public List<Transaction> getTransactionsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return transactionRepository.findTransactionsByDateRange(startDate, endDate);
    }
    
    public String generateTransactionNumber() {
        String prefix = "TXN";
        String timestamp = String.valueOf(System.currentTimeMillis());
        return prefix + timestamp.substring(timestamp.length() - 12);
    }
}