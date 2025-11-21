package com.creditsociety.repository;

import com.creditsociety.model.Account;
import com.creditsociety.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    
    // Custom finder methods
    Optional<Transaction> findByTransactionNumber(String transactionNumber);
    
    List<Transaction> findByAccount(Account account);
    
    List<Transaction> findByAccountId(Long accountId);
    
    List<Transaction> findByTransactionType(Transaction.TransactionType transactionType);
    
    List<Transaction> findByTransactionStatus(Transaction.TransactionStatus transactionStatus);
    
    @Query("SELECT t FROM Transaction t WHERE t.account.id = :accountId AND t.transactionType = :type")
    List<Transaction> findByAccountIdAndTransactionType(@Param("accountId") Long accountId, @Param("type") Transaction.TransactionType type);
    
    @Query("SELECT t FROM Transaction t WHERE t.transactionDate BETWEEN :startDate AND :endDate")
    List<Transaction> findTransactionsByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT t FROM Transaction t WHERE t.account.id = :accountId AND t.transactionDate BETWEEN :startDate AND :endDate")
    List<Transaction> findByAccountIdAndDateRange(@Param("accountId") Long accountId, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT t FROM Transaction t WHERE t.amount >= :minAmount")
    List<Transaction> findTransactionsWithMinimumAmount(@Param("minAmount") BigDecimal minAmount);
    
    @Query("SELECT t FROM Transaction t WHERE t.amount BETWEEN :minAmount AND :maxAmount")
    List<Transaction> findTransactionsWithAmountBetween(@Param("minAmount") BigDecimal minAmount, @Param("maxAmount") BigDecimal maxAmount);
    
    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.account.id = :accountId AND t.transactionType = :type")
    BigDecimal getTotalAmountByAccountIdAndType(@Param("accountId") Long accountId, @Param("type") Transaction.TransactionType type);
    
    @Query("SELECT COUNT(t) FROM Transaction t WHERE t.transactionStatus = :status")
    Long countByTransactionStatus(@Param("status") Transaction.TransactionStatus status);
    
    @Query("SELECT t FROM Transaction t WHERE t.account.member.id = :memberId ORDER BY t.transactionDate DESC")
    List<Transaction> findTransactionsByMemberId(@Param("memberId") Long memberId);
    
    @Query("SELECT t FROM Transaction t WHERE t.referenceNumber = :referenceNumber")
    Optional<Transaction> findByReferenceNumber(@Param("referenceNumber") String referenceNumber);
    
    boolean existsByTransactionNumber(String transactionNumber);
    
    @Query("SELECT t FROM Transaction t WHERE t.account.id = :accountId ORDER BY t.transactionDate DESC")
    List<Transaction> findByAccountIdOrderByTransactionDateDesc(@Param("accountId") Long accountId);
}