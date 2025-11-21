package com.creditsociety.service;

import com.creditsociety.model.Member;
import com.creditsociety.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class MemberService {
    
    private final MemberRepository memberRepository;
    
    public List<Member> getAllMembers() {
        log.debug("Fetching all members");
        return memberRepository.findAll();
    }
    
    public Optional<Member> getMemberById(Long id) {
        log.debug("Fetching member with id: {}", id);
        return memberRepository.findById(id);
    }
    
    public Optional<Member> getMemberByEmail(String email) {
        log.debug("Fetching member with email: {}", email);
        return memberRepository.findByEmail(email);
    }
    
    public Optional<Member> getMemberByMemberNumber(String memberNumber) {
        log.debug("Fetching member with member number: {}", memberNumber);
        return memberRepository.findByMemberNumber(memberNumber);
    }
    
    public List<Member> getMembersByName(String name) {
        log.debug("Searching members by name: {}", name);
        return memberRepository.findByFirstNameOrLastNameContainingIgnoreCase(name);
    }
    
    public List<Member> getMembersByStatus(Member.MemberStatus status) {
        log.debug("Fetching members with status: {}", status);
        return memberRepository.findByMemberStatus(status);
    }
    
    public Member createMember(Member member) {
        log.debug("Creating new member: {}", member.getEmail());
        
        // Validate unique constraints
        if (memberRepository.existsByEmail(member.getEmail())) {
            throw new IllegalArgumentException("Member with email already exists: " + member.getEmail());
        }
        
        if (memberRepository.existsByMemberNumber(member.getMemberNumber())) {
            throw new IllegalArgumentException("Member with member number already exists: " + member.getMemberNumber());
        }
        
        if (memberRepository.existsByPhoneNumber(member.getPhoneNumber())) {
            throw new IllegalArgumentException("Member with phone number already exists: " + member.getPhoneNumber());
        }
        
        return memberRepository.save(member);
    }
    
    public Member updateMember(Long id, Member memberDetails) {
        log.debug("Updating member with id: {}", id);
        
        Member member = memberRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Member not found with id: " + id));
        
        // Check for unique constraints if values are being changed
        if (!member.getEmail().equals(memberDetails.getEmail()) && 
            memberRepository.existsByEmail(memberDetails.getEmail())) {
            throw new IllegalArgumentException("Member with email already exists: " + memberDetails.getEmail());
        }
        
        if (!member.getMemberNumber().equals(memberDetails.getMemberNumber()) && 
            memberRepository.existsByMemberNumber(memberDetails.getMemberNumber())) {
            throw new IllegalArgumentException("Member with member number already exists: " + memberDetails.getMemberNumber());
        }
        
        // Update fields
        member.setFirstName(memberDetails.getFirstName());
        member.setLastName(memberDetails.getLastName());
        member.setEmail(memberDetails.getEmail());
        member.setPhoneNumber(memberDetails.getPhoneNumber());
        member.setAddress(memberDetails.getAddress());
        member.setDateOfBirth(memberDetails.getDateOfBirth());
        member.setMemberNumber(memberDetails.getMemberNumber());
        member.setMemberStatus(memberDetails.getMemberStatus());
        
        return memberRepository.save(member);
    }
    
    public void deleteMember(Long id) {
        log.debug("Deleting member with id: {}", id);
        
        if (!memberRepository.existsById(id)) {
            throw new IllegalArgumentException("Member not found with id: " + id);
        }
        
        memberRepository.deleteById(id);
    }
    
    public List<Member> getRecentMembers(int days) {
        LocalDate cutoffDate = LocalDate.now().minusDays(days);
        return memberRepository.findMembersJoinedAfter(cutoffDate);
    }
    
    public Long getMemberCountByStatus(Member.MemberStatus status) {
        return memberRepository.countByMemberStatus(status);
    }
    
    public String generateMemberNumber() {
        String prefix = "MEM";
        String timestamp = String.valueOf(System.currentTimeMillis());
        return prefix + timestamp.substring(timestamp.length() - 8);
    }
}