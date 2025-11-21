import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { AccountService } from '../../services/account.service';
import { MemberService } from '../../services/member.service';
import { Account, AccountType, AccountStatus } from '../../models/account.model';
import { Member } from '../../models/member.model';

@Component({
  selector: 'app-accounts',
  imports: [CommonModule, FormsModule, ReactiveFormsModule],
  templateUrl: './accounts.html',
  styleUrl: './accounts.css',
})
export class Accounts implements OnInit {
  accounts = signal<Account[]>([]);
  members = signal<Member[]>([]);
  selectedAccount = signal<Account | null>(null);
  showForm = signal(false);
  isEditing = signal(false);
  loading = signal(false);
  searchTerm = signal('');
  accountForm: FormGroup;
  accountTypes = Object.values(AccountType);
  accountStatuses = Object.values(AccountStatus);

  constructor(
    private accountService: AccountService,
    private memberService: MemberService,
    private fb: FormBuilder
  ) {
    this.accountForm = this.fb.group({
      accountType: [AccountType.SAVINGS, Validators.required],
      balance: [0, [Validators.required, Validators.min(0)]],
      interestRate: [0, [Validators.required, Validators.min(0)]],
      accountStatus: [AccountStatus.ACTIVE, Validators.required],
      memberId: ['', Validators.required]
    });
  }

  ngOnInit() {
    this.loadAccounts();
    this.loadMembers();
  }

  loadAccounts() {
    this.loading.set(true);
    this.accountService.getAllAccounts().subscribe({
      next: (accounts) => {
        this.accounts.set(accounts);
        this.loading.set(false);
      },
      error: (error) => {
        console.error('Error loading accounts:', error);
        this.loading.set(false);
      }
    });
  }

  loadMembers() {
    this.memberService.getAllMembers().subscribe({
      next: (members) => this.members.set(members),
      error: (error) => console.error('Error loading members:', error)
    });
  }

  searchAccounts() {
    if (this.searchTerm().trim()) {
      const filtered = this.accounts().filter(account => 
        account.accountNumber?.toLowerCase().includes(this.searchTerm().toLowerCase()) ||
        account.memberName?.toLowerCase().includes(this.searchTerm().toLowerCase())
      );
      this.accounts.set(filtered);
    } else {
      this.loadAccounts();
    }
  }

  openCreateForm() {
    this.selectedAccount.set(null);
    this.isEditing.set(false);
    this.showForm.set(true);
    this.accountForm.reset();
    this.accountForm.patchValue({ 
      accountType: AccountType.SAVINGS,
      accountStatus: AccountStatus.ACTIVE,
      balance: 0,
      interestRate: 0
    });
  }

  openEditForm(account: Account) {
    this.selectedAccount.set(account);
    this.isEditing.set(true);
    this.showForm.set(true);
    this.accountForm.patchValue({
      accountType: account.accountType,
      balance: account.balance,
      interestRate: account.interestRate,
      accountStatus: account.accountStatus,
      memberId: account.memberId
    });
  }

  closeForm() {
    this.showForm.set(false);
    this.selectedAccount.set(null);
    this.accountForm.reset();
  }

  onSubmit() {
    if (this.accountForm.valid) {
      const accountData = this.accountForm.value;
      
      if (this.isEditing()) {
        const accountId = this.selectedAccount()?.id!;
        this.accountService.updateAccount(accountId, accountData).subscribe({
          next: () => {
            this.loadAccounts();
            this.closeForm();
          },
          error: (error) => console.error('Error updating account:', error)
        });
      } else {
        this.accountService.createAccount(accountData).subscribe({
          next: () => {
            this.loadAccounts();
            this.closeForm();
          },
          error: (error) => console.error('Error creating account:', error)
        });
      }
    }
  }

  deleteAccount(account: Account) {
    if (confirm(`Are you sure you want to delete account ${account.accountNumber}?`)) {
      this.accountService.deleteAccount(account.id!).subscribe({
        next: () => this.loadAccounts(),
        error: (error) => console.error('Error deleting account:', error)
      });
    }
  }

  updateBalance(account: Account) {
    const newBalance = prompt(`Enter new balance for account ${account.accountNumber}:`, account.balance.toString());
    if (newBalance !== null && !isNaN(Number(newBalance))) {
      this.accountService.updateBalance(account.id!, Number(newBalance)).subscribe({
        next: () => this.loadAccounts(),
        error: (error) => console.error('Error updating balance:', error)
      });
    }
  }

  getMemberName(memberId: number): string {
    const member = this.members().find(m => m.id === memberId);
    return member ? `${member.firstName} ${member.lastName}` : 'Unknown';
  }
}
