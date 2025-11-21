package com.creditsociety.controller;

import com.creditsociety.manager.CreditSocietyManager;
import com.creditsociety.model.Member;
import com.creditsociety.service.MemberService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/members")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "http://localhost:4200")
public class MemberController {
    
    private final MemberService memberService;
    private final CreditSocietyManager creditSocietyManager;
    
    @RequestMapping(method = RequestMethod.GET)
    public ResponseEntity<List<Member>> getAllMembers() {
        log.info("GET request to fetch all members");
        List<Member> members = memberService.getAllMembers();
        return ResponseEntity.ok(members);
    }
    
    @RequestMapping(value = "/{id}", method = RequestMethod.GET)
    public ResponseEntity<Member> getMemberById(@PathVariable Long id) {
        log.info("GET request to fetch member with id: {}", id);
        return memberService.getMemberById(id)
                .map(member -> ResponseEntity.ok(member))
                .orElse(ResponseEntity.notFound().build());
    }
    
    @RequestMapping(value = "/email/{email}", method = RequestMethod.GET)
    public ResponseEntity<Member> getMemberByEmail(@PathVariable String email) {
        log.info("GET request to fetch member with email: {}", email);
        return memberService.getMemberByEmail(email)
                .map(member -> ResponseEntity.ok(member))
                .orElse(ResponseEntity.notFound().build());
    }
    
    @RequestMapping(value = "/member-number/{memberNumber}", method = RequestMethod.GET)
    public ResponseEntity<Member> getMemberByMemberNumber(@PathVariable String memberNumber) {
        log.info("GET request to fetch member with member number: {}", memberNumber);
        return memberService.getMemberByMemberNumber(memberNumber)
                .map(member -> ResponseEntity.ok(member))
                .orElse(ResponseEntity.notFound().build());
    }
    
    @RequestMapping(value = "/search", method = RequestMethod.GET)
    public ResponseEntity<List<Member>> searchMembersByName(@RequestParam String name) {
        log.info("GET request to search members by name: {}", name);
        List<Member> members = memberService.getMembersByName(name);
        return ResponseEntity.ok(members);
    }
    
    @RequestMapping(value = "/status/{status}", method = RequestMethod.GET)
    public ResponseEntity<List<Member>> getMembersByStatus(@PathVariable Member.MemberStatus status) {
        log.info("GET request to fetch members with status: {}", status);
        List<Member> members = memberService.getMembersByStatus(status);
        return ResponseEntity.ok(members);
    }
    
    @RequestMapping(method = RequestMethod.POST)
    public ResponseEntity<Member> createMember(@Valid @RequestBody Member member) {
        log.info("POST request to create new member: {}", member.getEmail());
        try {
            Member createdMember = memberService.createMember(member);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdMember);
        } catch (IllegalArgumentException e) {
            log.error("Error creating member: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @RequestMapping(value = "/onboard", method = RequestMethod.POST)
    public ResponseEntity<Member> onboardMember(@Valid @RequestBody Member member) {
        log.info("POST request to onboard new member: {}", member.getEmail());
        try {
            Member onboardedMember = creditSocietyManager.onboardNewMember(member);
            return ResponseEntity.status(HttpStatus.CREATED).body(onboardedMember);
        } catch (IllegalArgumentException e) {
            log.error("Error onboarding member: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @RequestMapping(value = "/{id}", method = RequestMethod.PUT)
    public ResponseEntity<Member> updateMember(@PathVariable Long id, @Valid @RequestBody Member memberDetails) {
        log.info("PUT request to update member with id: {}", id);
        try {
            Member updatedMember = memberService.updateMember(id, memberDetails);
            return ResponseEntity.ok(updatedMember);
        } catch (IllegalArgumentException e) {
            log.error("Error updating member: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @RequestMapping(value = "/{id}", method = RequestMethod.DELETE)
    public ResponseEntity<Void> deleteMember(@PathVariable Long id) {
        log.info("DELETE request to delete member with id: {}", id);
        try {
            memberService.deleteMember(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            log.error("Error deleting member: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    @RequestMapping(value = "/{id}/financial-summary", method = RequestMethod.GET)
    public ResponseEntity<Map<String, Object>> getMemberFinancialSummary(@PathVariable Long id) {
        log.info("GET request to fetch financial summary for member: {}", id);
        try {
            Map<String, Object> summary = creditSocietyManager.getMemberFinancialSummary(id);
            return ResponseEntity.ok(summary);
        } catch (IllegalArgumentException e) {
            log.error("Error fetching financial summary: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    @RequestMapping(value = "/recent", method = RequestMethod.GET)
    public ResponseEntity<List<Member>> getRecentMembers(@RequestParam(defaultValue = "30") int days) {
        log.info("GET request to fetch recent members from last {} days", days);
        List<Member> recentMembers = memberService.getRecentMembers(days);
        return ResponseEntity.ok(recentMembers);
    }
    
    @RequestMapping(value = "/count/{status}", method = RequestMethod.GET)
    public ResponseEntity<Long> getMemberCountByStatus(@PathVariable Member.MemberStatus status) {
        log.info("GET request to count members with status: {}", status);
        Long count = memberService.getMemberCountByStatus(status);
        return ResponseEntity.ok(count);
    }
}