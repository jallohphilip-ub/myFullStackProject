package com.creditsociety.repository;

import com.creditsociety.model.Loan;
import com.creditsociety.model.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface LoanRepository extends JpaRepository<Loan, Long> {
    
    // Custom finder methods
    Optional<Loan> findByLoanNumber(String loanNumber);
    
    List<Loan> findByMember(Member member);
    
    List<Loan> findByMemberId(Long memberId);
    
    List<Loan> findByLoanType(Loan.LoanType loanType);
    
    List<Loan> findByLoanStatus(Loan.LoanStatus loanStatus);
    
    @Query("SELECT l FROM Loan l WHERE l.member.id = :memberId AND l.loanStatus = :status")
    List<Loan> findByMemberIdAndLoanStatus(@Param("memberId") Long memberId, @Param("status") Loan.LoanStatus status);
    
    @Query("SELECT l FROM Loan l WHERE l.principalAmount >= :minAmount")
    List<Loan> findLoansWithMinimumAmount(@Param("minAmount") BigDecimal minAmount);
    
    @Query("SELECT l FROM Loan l WHERE l.principalAmount BETWEEN :minAmount AND :maxAmount")
    List<Loan> findLoansWithAmountBetween(@Param("minAmount") BigDecimal minAmount, @Param("maxAmount") BigDecimal maxAmount);
    
    @Query("SELECT l FROM Loan l WHERE l.endDate < :currentDate AND l.loanStatus = 'ACTIVE'")
    List<Loan> findOverdueLoans(@Param("currentDate") LocalDate currentDate);
    
    @Query("SELECT l FROM Loan l WHERE l.startDate BETWEEN :startDate AND :endDate")
    List<Loan> findLoansByDateRange(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    @Query("SELECT SUM(l.principalAmount) FROM Loan l WHERE l.loanStatus = :status")
    BigDecimal getTotalLoanAmountByStatus(@Param("status") Loan.LoanStatus status);
    
    @Query("SELECT SUM(l.outstandingBalance) FROM Loan l WHERE l.member.id = :memberId AND l.loanStatus = 'ACTIVE'")
    BigDecimal getTotalOutstandingBalanceByMemberId(@Param("memberId") Long memberId);
    
    @Query("SELECT COUNT(l) FROM Loan l WHERE l.loanStatus = :status")
    Long countByLoanStatus(@Param("status") Loan.LoanStatus status);
    
    @Query("SELECT l FROM Loan l WHERE l.member.firstName LIKE %:name% OR l.member.lastName LIKE %:name%")
    List<Loan> findLoansByMemberName(@Param("name") String name);
    
    boolean existsByLoanNumber(String loanNumber);
    
    @Query("SELECT l FROM Loan l WHERE l.loanType = :loanType AND l.loanStatus = 'ACTIVE'")
    List<Loan> findActiveLoansByType(@Param("loanType") Loan.LoanType loanType);
}