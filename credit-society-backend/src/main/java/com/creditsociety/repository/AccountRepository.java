package com.creditsociety.repository;

import com.creditsociety.model.Account;
import com.creditsociety.model.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {
    
    // Custom finder methods
    Optional<Account> findByAccountNumber(String accountNumber);
    
    List<Account> findByMember(Member member);
    
    List<Account> findByMemberId(Long memberId);
    
    List<Account> findByAccountType(Account.AccountType accountType);
    
    List<Account> findByAccountStatus(Account.AccountStatus accountStatus);
    
    @Query("SELECT a FROM Account a WHERE a.member.id = :memberId AND a.accountType = :accountType")
    List<Account> findByMemberIdAndAccountType(@Param("memberId") Long memberId, @Param("accountType") Account.AccountType accountType);
    
    @Query("SELECT a FROM Account a WHERE a.balance >= :minBalance")
    List<Account> findAccountsWithMinimumBalance(@Param("minBalance") BigDecimal minBalance);
    
    @Query("SELECT a FROM Account a WHERE a.balance BETWEEN :minBalance AND :maxBalance")
    List<Account> findAccountsWithBalanceBetween(@Param("minBalance") BigDecimal minBalance, @Param("maxBalance") BigDecimal maxBalance);
    
    @Query("SELECT SUM(a.balance) FROM Account a WHERE a.member.id = :memberId")
    BigDecimal getTotalBalanceByMemberId(@Param("memberId") Long memberId);
    
    @Query("SELECT COUNT(a) FROM Account a WHERE a.accountStatus = :status")
    Long countByAccountStatus(@Param("status") Account.AccountStatus status);
    
    @Query("SELECT a FROM Account a WHERE a.member.firstName LIKE %:name% OR a.member.lastName LIKE %:name%")
    List<Account> findAccountsByMemberName(@Param("name") String name);
    
    boolean existsByAccountNumber(String accountNumber);
    
    @Query("SELECT a FROM Account a WHERE a.accountType = :accountType AND a.accountStatus = 'ACTIVE'")
    List<Account> findActiveAccountsByType(@Param("accountType") Account.AccountType accountType);
}