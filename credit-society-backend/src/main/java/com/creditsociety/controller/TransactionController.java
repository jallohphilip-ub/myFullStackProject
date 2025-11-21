package com.creditsociety.controller;

import com.creditsociety.model.Transaction;
import com.creditsociety.service.TransactionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/transactions")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "http://localhost:4200")
public class TransactionController {
    
    private final TransactionService transactionService;
    
    @RequestMapping(method = RequestMethod.GET)
    public ResponseEntity<List<Transaction>> getAllTransactions() {
        log.info("GET request to fetch all transactions");
        List<Transaction> transactions = transactionService.getAllTransactions();
        return ResponseEntity.ok(transactions);
    }
    
    @RequestMapping(value = "/{id}", method = RequestMethod.GET)
    public ResponseEntity<Transaction> getTransactionById(@PathVariable Long id) {
        log.info("GET request to fetch transaction with id: {}", id);
        return transactionService.getTransactionById(id)
                .map(transaction -> ResponseEntity.ok(transaction))
                .orElse(ResponseEntity.notFound().build());
    }
    
    @RequestMapping(value = "/transaction-number/{transactionNumber}", method = RequestMethod.GET)
    public ResponseEntity<Transaction> getTransactionByTransactionNumber(@PathVariable String transactionNumber) {
        log.info("GET request to fetch transaction with transaction number: {}", transactionNumber);
        return transactionService.getTransactionByTransactionNumber(transactionNumber)
                .map(transaction -> ResponseEntity.ok(transaction))
                .orElse(ResponseEntity.notFound().build());
    }
    
    @RequestMapping(value = "/account/{accountId}", method = RequestMethod.GET)
    public ResponseEntity<List<Transaction>> getTransactionsByAccountId(@PathVariable Long accountId) {
        log.info("GET request to fetch transactions for account id: {}", accountId);
        List<Transaction> transactions = transactionService.getTransactionsByAccountId(accountId);
        return ResponseEntity.ok(transactions);
    }
    
    @RequestMapping(value = "/member/{memberId}", method = RequestMethod.GET)
    public ResponseEntity<List<Transaction>> getTransactionsByMemberId(@PathVariable Long memberId) {
        log.info("GET request to fetch transactions for member id: {}", memberId);
        List<Transaction> transactions = transactionService.getTransactionsByMemberId(memberId);
        return ResponseEntity.ok(transactions);
    }
    
    @RequestMapping(value = "/type/{transactionType}", method = RequestMethod.GET)
    public ResponseEntity<List<Transaction>> getTransactionsByType(@PathVariable Transaction.TransactionType transactionType) {
        log.info("GET request to fetch transactions by type: {}", transactionType);
        List<Transaction> transactions = transactionService.getTransactionsByType(transactionType);
        return ResponseEntity.ok(transactions);
    }
    
    @RequestMapping(value = "/date-range", method = RequestMethod.GET)
    public ResponseEntity<List<Transaction>> getTransactionsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        log.info("GET request to fetch transactions between {} and {}", startDate, endDate);
        List<Transaction> transactions = transactionService.getTransactionsByDateRange(startDate, endDate);
        return ResponseEntity.ok(transactions);
    }
    
    @RequestMapping(method = RequestMethod.POST)
    public ResponseEntity<Transaction> createTransaction(@Valid @RequestBody Transaction transaction) {
        log.info("POST request to create new transaction for account id: {}", transaction.getAccount().getId());
        try {
            // Generate transaction number if not provided
            if (transaction.getTransactionNumber() == null || transaction.getTransactionNumber().isEmpty()) {
                transaction.setTransactionNumber(transactionService.generateTransactionNumber());
            }
            
            Transaction createdTransaction = transactionService.createTransaction(transaction);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdTransaction);
        } catch (IllegalArgumentException e) {
            log.error("Error creating transaction: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @RequestMapping(value = "/deposit", method = RequestMethod.POST)
    public ResponseEntity<Transaction> processDeposit(@RequestBody Map<String, Object> depositRequest) {
        log.info("POST request to process deposit");
        try {
            Long accountId = Long.valueOf(depositRequest.get("accountId").toString());
            BigDecimal amount = new BigDecimal(depositRequest.get("amount").toString());
            String description = depositRequest.get("description").toString();
            
            Transaction transaction = transactionService.processDeposit(accountId, amount, description);
            return ResponseEntity.status(HttpStatus.CREATED).body(transaction);
        } catch (IllegalArgumentException | IllegalStateException e) {
            log.error("Error processing deposit: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @RequestMapping(value = "/withdrawal", method = RequestMethod.POST)
    public ResponseEntity<Transaction> processWithdrawal(@RequestBody Map<String, Object> withdrawalRequest) {
        log.info("POST request to process withdrawal");
        try {
            Long accountId = Long.valueOf(withdrawalRequest.get("accountId").toString());
            BigDecimal amount = new BigDecimal(withdrawalRequest.get("amount").toString());
            String description = withdrawalRequest.get("description").toString();
            
            Transaction transaction = transactionService.processWithdrawal(accountId, amount, description);
            return ResponseEntity.status(HttpStatus.CREATED).body(transaction);
        } catch (IllegalArgumentException | IllegalStateException e) {
            log.error("Error processing withdrawal: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @RequestMapping(value = "/transfer", method = RequestMethod.POST)
    public ResponseEntity<Void> processTransfer(@RequestBody Map<String, Object> transferRequest) {
        log.info("POST request to process transfer");
        try {
            Long fromAccountId = Long.valueOf(transferRequest.get("fromAccountId").toString());
            Long toAccountId = Long.valueOf(transferRequest.get("toAccountId").toString());
            BigDecimal amount = new BigDecimal(transferRequest.get("amount").toString());
            String description = transferRequest.get("description").toString();
            
            transactionService.processTransfer(fromAccountId, toAccountId, amount, description);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException | IllegalStateException e) {
            log.error("Error processing transfer: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @RequestMapping(value = "/generate-transaction-number", method = RequestMethod.GET)
    public ResponseEntity<String> generateTransactionNumber() {
        log.info("GET request to generate transaction number");
        String transactionNumber = transactionService.generateTransactionNumber();
        return ResponseEntity.ok(transactionNumber);
    }
}