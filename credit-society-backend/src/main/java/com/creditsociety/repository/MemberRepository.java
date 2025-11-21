package com.creditsociety.repository;

import com.creditsociety.model.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface MemberRepository extends JpaRepository<Member, Long> {
    
    // Custom finder methods
    Optional<Member> findByEmail(String email);
    
    Optional<Member> findByMemberNumber(String memberNumber);
    
    List<Member> findByFirstNameContainingIgnoreCase(String firstName);
    
    List<Member> findByLastNameContainingIgnoreCase(String lastName);
    
    @Query("SELECT m FROM Member m WHERE LOWER(m.firstName) LIKE LOWER(CONCAT('%', :name, '%')) OR LOWER(m.lastName) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Member> findByFirstNameOrLastNameContainingIgnoreCase(@Param("name") String name);
    
    List<Member> findByMemberStatus(Member.MemberStatus memberStatus);
    
    List<Member> findByJoinDateBetween(LocalDate startDate, LocalDate endDate);
    
    @Query("SELECT m FROM Member m WHERE m.phoneNumber = :phoneNumber")
    Optional<Member> findByPhoneNumber(@Param("phoneNumber") String phoneNumber);
    
    @Query("SELECT COUNT(m) FROM Member m WHERE m.memberStatus = :status")
    Long countByMemberStatus(@Param("status") Member.MemberStatus status);
    
    @Query("SELECT m FROM Member m WHERE m.joinDate >= :date")
    List<Member> findMembersJoinedAfter(@Param("date") LocalDate date);
    
    boolean existsByEmail(String email);
    
    boolean existsByMemberNumber(String memberNumber);
    
    boolean existsByPhoneNumber(String phoneNumber);
}