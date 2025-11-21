import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MemberService } from '../../services/member.service';
import { AccountService } from '../../services/account.service';
import { LoanService } from '../../services/loan.service';
import { TransactionService } from '../../services/transaction.service';
import { MemberStatus } from '../../models/member.model';
import { LoanStatus } from '../../models/loan.model';

@Component({
  selector: 'app-dashboard',
  imports: [CommonModule],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css',
})
export class Dashboard implements OnInit {
  loading = signal(false);
  stats = signal({
    totalMembers: 0,
    activeMembers: 0,
    totalAccounts: 0,
    totalDeposits: 0,
    totalLoans: 0,
    activeLoans: 0,
    overdueLoans: 0,
    totalTransactions: 0
  });

  constructor(
    private memberService: MemberService,
    private accountService: AccountService,
    private loanService: LoanService,
    private transactionService: TransactionService
  ) {}

  ngOnInit() {
    this.loadDashboardStats();
  }

  loadDashboardStats() {
    this.loading.set(true);
    
    // Load member stats
    this.memberService.getAllMembers().subscribe({
      next: (members) => {
        const activeMembers = members.filter(m => m.memberStatus === MemberStatus.ACTIVE).length;
        this.stats.update(stats => ({
          ...stats,
          totalMembers: members.length,
          activeMembers
        }));
      },
      error: (error) => console.error('Error loading members:', error)
    });

    // Load account stats
    this.accountService.getAllAccounts().subscribe({
      next: (accounts) => {
        const totalDeposits = accounts.reduce((sum, account) => sum + account.balance, 0);
        this.stats.update(stats => ({
          ...stats,
          totalAccounts: accounts.length,
          totalDeposits
        }));
      },
      error: (error) => console.error('Error loading accounts:', error)
    });

    // Load loan stats
    this.loanService.getAllLoans().subscribe({
      next: (loans) => {
        const activeLoans = loans.filter(l => l.loanStatus === LoanStatus.ACTIVE).length;
        this.stats.update(stats => ({
          ...stats,
          totalLoans: loans.length,
          activeLoans
        }));
      },
      error: (error) => console.error('Error loading loans:', error)
    });

    // Load overdue loans
    this.loanService.getOverdueLoans().subscribe({
      next: (overdueLoans) => {
        this.stats.update(stats => ({
          ...stats,
          overdueLoans: overdueLoans.length
        }));
      },
      error: (error) => console.error('Error loading overdue loans:', error)
    });

    // Load transaction stats
    this.transactionService.getAllTransactions().subscribe({
      next: (transactions) => {
        this.stats.update(stats => ({
          ...stats,
          totalTransactions: transactions.length
        }));
        this.loading.set(false);
      },
      error: (error) => {
        console.error('Error loading transactions:', error);
        this.loading.set(false);
      }
    });
  }

  getCurrentDate(): string {
    return new Date().toLocaleDateString();
  }
}
