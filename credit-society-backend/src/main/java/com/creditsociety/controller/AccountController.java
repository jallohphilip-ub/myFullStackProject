package com.creditsociety.controller;

import com.creditsociety.model.Account;
import com.creditsociety.service.AccountService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/accounts")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "http://localhost:4200")
public class AccountController {
    
    private final AccountService accountService;
    
    @RequestMapping(method = RequestMethod.GET)
    public ResponseEntity<List<Account>> getAllAccounts() {
        log.info("GET request to fetch all accounts");
        List<Account> accounts = accountService.getAllAccounts();
        return ResponseEntity.ok(accounts);
    }
    
    @RequestMapping(value = "/{id}", method = RequestMethod.GET)
    public ResponseEntity<Account> getAccountById(@PathVariable Long id) {
        log.info("GET request to fetch account with id: {}", id);
        return accountService.getAccountById(id)
                .map(account -> ResponseEntity.ok(account))
                .orElse(ResponseEntity.notFound().build());
    }
    
    @RequestMapping(value = "/account-number/{accountNumber}", method = RequestMethod.GET)
    public ResponseEntity<Account> getAccountByAccountNumber(@PathVariable String accountNumber) {
        log.info("GET request to fetch account with account number: {}", accountNumber);
        return accountService.getAccountByAccountNumber(accountNumber)
                .map(account -> ResponseEntity.ok(account))
                .orElse(ResponseEntity.notFound().build());
    }
    
    @RequestMapping(value = "/member/{memberId}", method = RequestMethod.GET)
    public ResponseEntity<List<Account>> getAccountsByMemberId(@PathVariable Long memberId) {
        log.info("GET request to fetch accounts for member id: {}", memberId);
        List<Account> accounts = accountService.getAccountsByMemberId(memberId);
        return ResponseEntity.ok(accounts);
    }
    
    @RequestMapping(value = "/type/{accountType}", method = RequestMethod.GET)
    public ResponseEntity<List<Account>> getAccountsByType(@PathVariable Account.AccountType accountType) {
        log.info("GET request to fetch accounts by type: {}", accountType);
        List<Account> accounts = accountService.getAccountsByType(accountType);
        return ResponseEntity.ok(accounts);
    }
    
    @RequestMapping(value = "/status/{accountStatus}", method = RequestMethod.GET)
    public ResponseEntity<List<Account>> getAccountsByStatus(@PathVariable Account.AccountStatus accountStatus) {
        log.info("GET request to fetch accounts by status: {}", accountStatus);
        List<Account> accounts = accountService.getAccountsByStatus(accountStatus);
        return ResponseEntity.ok(accounts);
    }
    
    @RequestMapping(value = "/active/type/{accountType}", method = RequestMethod.GET)
    public ResponseEntity<List<Account>> getActiveAccountsByType(@PathVariable Account.AccountType accountType) {
        log.info("GET request to fetch active accounts by type: {}", accountType);
        List<Account> accounts = accountService.getActiveAccountsByType(accountType);
        return ResponseEntity.ok(accounts);
    }
    
    @RequestMapping(method = RequestMethod.POST)
    public ResponseEntity<Account> createAccount(@Valid @RequestBody Account account) {
        log.info("POST request to create new account for member id: {}", account.getMember().getId());
        try {
            // Generate account number if not provided
            if (account.getAccountNumber() == null || account.getAccountNumber().isEmpty()) {
                account.setAccountNumber(accountService.generateAccountNumber(account.getAccountType()));
            }
            
            Account createdAccount = accountService.createAccount(account);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdAccount);
        } catch (IllegalArgumentException e) {
            log.error("Error creating account: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @RequestMapping(value = "/{id}", method = RequestMethod.PUT)
    public ResponseEntity<Account> updateAccount(@PathVariable Long id, @Valid @RequestBody Account accountDetails) {
        log.info("PUT request to update account with id: {}", id);
        try {
            Account updatedAccount = accountService.updateAccount(id, accountDetails);
            return ResponseEntity.ok(updatedAccount);
        } catch (IllegalArgumentException e) {
            log.error("Error updating account: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
    public ResponseEntity<Void> deleteAccount(@PathVariable Long id) {
        log.info("DELETE request to delete account with id: {}", id);
        try {
            accountService.deleteAccount(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            log.error("Error deleting account: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    @RequestMapping(value = "/{id}/balance", method = RequestMethod.PUT)
    public ResponseEntity<Account> updateAccountBalance(@PathVariable Long id, @RequestBody java.util.Map<String, BigDecimal> request) {
        log.info("PUT request to update balance for account id: {} to: {}", id, request.get("balance"));
        try {
            BigDecimal newBalance = request.get("balance");
            Account updatedAccount = accountService.updateBalance(id, newBalance);
            return ResponseEntity.ok(updatedAccount);
        } catch (IllegalArgumentException e) {
            log.error("Error updating account balance: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @RequestMapping(value = "/member/{memberId}/total-balance", method = RequestMethod.GET)
    public ResponseEntity<BigDecimal> getTotalBalanceByMemberId(@PathVariable Long memberId) {
        log.info("GET request to fetch total balance for member id: {}", memberId);
        BigDecimal totalBalance = accountService.getTotalBalanceByMemberId(memberId);
        return ResponseEntity.ok(totalBalance);
    }
    
    @RequestMapping(value = "/minimum-balance", method = RequestMethod.GET)
    public ResponseEntity<List<Account>> getAccountsWithMinimumBalance(@RequestParam BigDecimal minBalance) {
        log.info("GET request to fetch accounts with minimum balance: {}", minBalance);
        List<Account> accounts = accountService.getAccountsWithMinimumBalance(minBalance);
        return ResponseEntity.ok(accounts);
    }
    
    @RequestMapping(value = "/generate-account-number/{accountType}", method = RequestMethod.GET)
    public ResponseEntity<String> generateAccountNumber(@PathVariable Account.AccountType accountType) {
        log.info("GET request to generate account number for type: {}", accountType);
        String accountNumber = accountService.generateAccountNumber(accountType);
        return ResponseEntity.ok(accountNumber);
    }
}