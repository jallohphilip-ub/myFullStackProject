import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { LoanService } from '../../services/loan.service';
import { MemberService } from '../../services/member.service';
import { AccountService } from '../../services/account.service';
import { Loan, LoanType, LoanStatus } from '../../models/loan.model';
import { Member } from '../../models/member.model';
import { Account } from '../../models/account.model';

@Component({
  selector: 'app-loans',
  imports: [CommonModule, FormsModule, ReactiveFormsModule],
  templateUrl: './loans.html',
  styleUrl: './loans.css',
})
export class Loans implements OnInit {
  loans = signal<Loan[]>([]);
  members = signal<Member[]>([]);
  accounts = signal<Account[]>([]);
  selectedLoan = signal<Loan | null>(null);
  showForm = signal(false);
  showDisbursementForm = signal(false);
  isEditing = signal(false);
  loading = signal(false);
  searchTerm = signal('');
  loanForm: FormGroup;
  disbursementForm: FormGroup;
  loanTypes = Object.values(LoanType);
  loanStatuses = Object.values(LoanStatus);

  constructor(
    private loanService: LoanService,
    private memberService: MemberService,
    private accountService: AccountService,
    private fb: FormBuilder
  ) {
    this.loanForm = this.fb.group({
      loanType: [LoanType.PERSONAL, Validators.required],
      principalAmount: ['', [Validators.required, Validators.min(1000)]],
      interestRate: ['', [Validators.required, Validators.min(0.1), Validators.max(50)]],
      loanTermMonths: ['', [Validators.required, Validators.min(1), Validators.max(360)]],
      startDate: ['', Validators.required],
      loanStatus: [LoanStatus.PENDING, Validators.required],
      purpose: ['', Validators.maxLength(500)],
      memberId: ['', Validators.required]
    });

    this.disbursementForm = this.fb.group({
      accountId: ['', Validators.required]
    });
  }

  ngOnInit() {
    this.loadLoans();
    this.loadMembers();
    this.loadAccounts();
  }

  loadLoans() {
    this.loading.set(true);
    this.loanService.getAllLoans().subscribe({
      next: (loans) => {
        this.loans.set(loans);
        this.loading.set(false);
      },
      error: (error) => {
        console.error('Error loading loans:', error);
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

  loadAccounts() {
    this.accountService.getAllAccounts().subscribe({
      next: (accounts) => this.accounts.set(accounts),
      error: (error) => console.error('Error loading accounts:', error)
    });
  }

  searchLoans() {
    if (this.searchTerm().trim()) {
      const filtered = this.loans().filter(loan => 
        loan.loanNumber?.toLowerCase().includes(this.searchTerm().toLowerCase()) ||
        loan.memberName?.toLowerCase().includes(this.searchTerm().toLowerCase()) ||
        loan.purpose?.toLowerCase().includes(this.searchTerm().toLowerCase())
      );
      this.loans.set(filtered);
    } else {
      this.loadLoans();
    }
  }

  openCreateForm() {
    this.selectedLoan.set(null);
    this.isEditing.set(false);
    this.showForm.set(true);
    this.loanForm.reset();
    this.loanForm.patchValue({ 
      loanType: LoanType.PERSONAL,
      loanStatus: LoanStatus.PENDING,
      startDate: new Date().toISOString().split('T')[0]
    });
  }

  openEditForm(loan: Loan) {
    this.selectedLoan.set(loan);
    this.isEditing.set(true);
    this.showForm.set(true);
    this.loanForm.patchValue({
      loanType: loan.loanType,
      principalAmount: loan.principalAmount,
      interestRate: loan.interestRate,
      loanTermMonths: loan.loanTermMonths,
      startDate: loan.startDate,
      loanStatus: loan.loanStatus,
      purpose: loan.purpose,
      memberId: loan.memberId
    });
  }

  openDisbursementForm(loan: Loan) {
    this.selectedLoan.set(loan);
    this.showDisbursementForm.set(true);
    this.disbursementForm.reset();
  }

  closeForm() {
    this.showForm.set(false);
    this.showDisbursementForm.set(false);
    this.selectedLoan.set(null);
    this.loanForm.reset();
    this.disbursementForm.reset();
  }

  onSubmit() {
    if (this.loanForm.valid) {
      const loanData = this.loanForm.value;
      
      if (this.isEditing()) {
        const loanId = this.selectedLoan()?.id!;
        this.loanService.updateLoan(loanId, loanData).subscribe({
          next: () => {
            this.loadLoans();
            this.closeForm();
          },
          error: (error) => console.error('Error updating loan:', error)
        });
      } else {
        this.loanService.createLoan(loanData).subscribe({
          next: () => {
            this.loadLoans();
            this.closeForm();
          },
          error: (error) => console.error('Error creating loan:', error)
        });
      }
    }
  }

  onDisbursement() {
    if (this.disbursementForm.valid && this.selectedLoan()) {
      const { accountId } = this.disbursementForm.value;
      const loanId = this.selectedLoan()!.id!;
      
      this.loanService.disburseLoan(loanId, accountId).subscribe({
        next: () => {
          this.loadLoans();
          this.closeForm();
        },
        error: (error) => console.error('Error disbursing loan:', error)
      });
    }
  }

  approveLoan(loan: Loan) {
    if (confirm(`Are you sure you want to approve loan ${loan.loanNumber}?`)) {
      this.loanService.approveLoan(loan.id!).subscribe({
        next: () => this.loadLoans(),
        error: (error) => console.error('Error approving loan:', error)
      });
    }
  }

  deleteLoan(loan: Loan) {
    if (confirm(`Are you sure you want to delete loan ${loan.loanNumber}?`)) {
      this.loanService.deleteLoan(loan.id!).subscribe({
        next: () => this.loadLoans(),
        error: (error) => console.error('Error deleting loan:', error)
      });
    }
  }

  getMemberName(memberId: number): string {
    const member = this.members().find(m => m.id === memberId);
    return member ? `${member.firstName} ${member.lastName}` : 'Unknown';
  }

  getMemberAccounts(memberId: number): Account[] {
    return this.accounts().filter(account => account.memberId === memberId);
  }

  calculateMonthlyPayment(principal: number, rate: number, months: number): number {
    if (rate === 0) return principal / months;
    const monthlyRate = rate / 1200;
    const power = Math.pow(1 + monthlyRate, months);
    return (principal * monthlyRate * power) / (power - 1);
  }
}
