package com.creditsociety;

import com.creditsociety.model.Member;
import com.creditsociety.model.Account;
import com.creditsociety.service.MemberService;
import com.creditsociety.service.AccountService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class CrudOperationsTest {

    @Autowired
    private MemberService memberService;

    @Autowired
    private AccountService accountService;

    @Test
    public void testMemberCrudOperations() {
        // Create
        Member member = new Member();
        member.setFirstName("John");
        member.setLastName("Doe");
        member.setEmail("john.doe@example.com");
        member.setPhoneNumber("1234567890");
        member.setAddress("123 Main St");
        member.setDateOfBirth(LocalDate.of(1990, 1, 1));
        member.setMemberNumber("MEM001");

        Member savedMember = memberService.createMember(member);
        assertNotNull(savedMember.getId());
        assertEquals("John", savedMember.getFirstName());

        // Read
        Optional<Member> foundMember = memberService.getMemberById(savedMember.getId());
        assertTrue(foundMember.isPresent());
        assertEquals("john.doe@example.com", foundMember.get().getEmail());

        // Update
        foundMember.get().setFirstName("Jane");
        Member updatedMember = memberService.updateMember(savedMember.getId(), foundMember.get());
        assertEquals("Jane", updatedMember.getFirstName());

        // List
        List<Member> allMembers = memberService.getAllMembers();
        assertFalse(allMembers.isEmpty());

        // Delete
        memberService.deleteMember(savedMember.getId());
        Optional<Member> deletedMember = memberService.getMemberById(savedMember.getId());
        assertFalse(deletedMember.isPresent());
    }

    @Test
    public void testAccountCrudOperations() {
        // First create a member
        Member member = new Member();
        member.setFirstName("Test");
        member.setLastName("User");
        member.setEmail("test.user@example.com");
        member.setPhoneNumber("9876543210");
        member.setAddress("456 Test Ave");
        member.setDateOfBirth(LocalDate.of(1985, 5, 15));
        member.setMemberNumber("MEM002");

        Member savedMember = memberService.createMember(member);

        // Create Account
        Account account = new Account();
        account.setAccountNumber("ACC001");
        account.setAccountType(Account.AccountType.SAVINGS);
        account.setBalance(new BigDecimal("1000.00"));
        account.setInterestRate(new BigDecimal("3.5"));
        account.setMember(savedMember);

        Account savedAccount = accountService.createAccount(account);
        assertNotNull(savedAccount.getId());
        assertEquals(new BigDecimal("1000.00"), savedAccount.getBalance());

        // Read
        Optional<Account> foundAccount = accountService.getAccountById(savedAccount.getId());
        assertTrue(foundAccount.isPresent());
        assertEquals("ACC001", foundAccount.get().getAccountNumber());

        // Update
        foundAccount.get().setBalance(new BigDecimal("1500.00"));
        Account updatedAccount = accountService.updateAccount(savedAccount.getId(), foundAccount.get());
        assertEquals(new BigDecimal("1500.00"), updatedAccount.getBalance());

        // List
        List<Account> memberAccounts = accountService.getAccountsByMemberId(savedMember.getId());
        assertFalse(memberAccounts.isEmpty());

        // Delete
        accountService.deleteAccount(savedAccount.getId());
        Optional<Account> deletedAccount = accountService.getAccountById(savedAccount.getId());
        assertFalse(deletedAccount.isPresent());
    }
}