import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { TransactionService } from '../../services/transaction.service';
import { AccountService } from '../../services/account.service';
import { Transaction, TransactionType, TransactionStatus } from '../../models/transaction.model';
import { Account } from '../../models/account.model';

@Component({
  selector: 'app-transactions',
  imports: [CommonModule, FormsModule, ReactiveFormsModule],
  templateUrl: './transactions.html',
  styleUrl: './transactions.css',
})
export class Transactions implements OnInit {
  transactions = signal<Transaction[]>([]);
  accounts = signal<Account[]>([]);
  selectedTransaction = signal<Transaction | null>(null);
  showForm = signal(false);
  showDepositForm = signal(false);
  showWithdrawalForm = signal(false);
  showTransferForm = signal(false);
  loading = signal(false);
  searchTerm = signal('');
  transactionForm: FormGroup;
  depositForm: FormGroup;
  withdrawalForm: FormGroup;
  transferForm: FormGroup;
  transactionTypes = Object.values(TransactionType);
  transactionStatuses = Object.values(TransactionStatus);

  constructor(
    private transactionService: TransactionService,
    private accountService: AccountService,
    private fb: FormBuilder
  ) {
    this.transactionForm = this.fb.group({
      transactionType: [TransactionType.DEPOSIT, Validators.required],
      amount: ['', [Validators.required, Validators.min(0.01)]],
      description: [''],
      referenceNumber: [''],
      transactionStatus: [TransactionStatus.COMPLETED, Validators.required],
      accountId: ['', Validators.required]
    });

    this.depositForm = this.fb.group({
      accountId: ['', Validators.required],
      amount: ['', [Validators.required, Validators.min(0.01)]],
      description: ['', Validators.required]
    });

    this.withdrawalForm = this.fb.group({
      accountId: ['', Validators.required],
      amount: ['', [Validators.required, Validators.min(0.01)]],
      description: ['', Validators.required]
    });

    this.transferForm = this.fb.group({
      fromAccountId: ['', Validators.required],
      toAccountId: ['', Validators.required],
      amount: ['', [Validators.required, Validators.min(0.01)]],
      description: ['', Validators.required]
    });
  }

  ngOnInit() {
    this.loadTransactions();
    this.loadAccounts();
  }

  loadTransactions() {
    this.loading.set(true);
    this.transactionService.getAllTransactions().subscribe({
      next: (transactions) => {
        this.transactions.set(transactions);
        this.loading.set(false);
      },
      error: (error) => {
        console.error('Error loading transactions:', error);
        this.loading.set(false);
      }
    });
  }

  loadAccounts() {
    this.accountService.getAllAccounts().subscribe({
      next: (accounts) => this.accounts.set(accounts),
      error: (error) => console.error('Error loading accounts:', error)
    });
  }

  searchTransactions() {
    if (this.searchTerm().trim()) {
      const filtered = this.transactions().filter(transaction => 
        transaction.transactionNumber?.toLowerCase().includes(this.searchTerm().toLowerCase()) ||
        transaction.description?.toLowerCase().includes(this.searchTerm().toLowerCase()) ||
        transaction.referenceNumber?.toLowerCase().includes(this.searchTerm().toLowerCase())
      );
      this.transactions.set(filtered);
    } else {
      this.loadTransactions();
    }
  }

  openCreateForm() {
    this.selectedTransaction.set(null);
    this.showForm.set(true);
    this.transactionForm.reset();
    this.transactionForm.patchValue({ 
      transactionType: TransactionType.DEPOSIT,
      transactionStatus: TransactionStatus.COMPLETED
    });
  }

  openDepositForm() {
    this.showDepositForm.set(true);
    this.depositForm.reset();
  }

  openWithdrawalForm() {
    this.showWithdrawalForm.set(true);
    this.withdrawalForm.reset();
  }

  openTransferForm() {
    this.showTransferForm.set(true);
    this.transferForm.reset();
  }

  closeForm() {
    this.showForm.set(false);
    this.showDepositForm.set(false);
    this.showWithdrawalForm.set(false);
    this.showTransferForm.set(false);
    this.selectedTransaction.set(null);
    this.transactionForm.reset();
    this.depositForm.reset();
    this.withdrawalForm.reset();
    this.transferForm.reset();
  }

  onSubmit() {
    if (this.transactionForm.valid) {
      const transactionData = this.transactionForm.value;
      this.transactionService.createTransaction(transactionData).subscribe({
        next: () => {
          this.loadTransactions();
          this.closeForm();
        },
        error: (error) => console.error('Error creating transaction:', error)
      });
    }
  }

  onDeposit() {
    if (this.depositForm.valid) {
      const { accountId, amount, description } = this.depositForm.value;
      this.transactionService.processDeposit(accountId, amount, description).subscribe({
        next: () => {
          this.loadTransactions();
          this.closeForm();
        },
        error: (error) => console.error('Error processing deposit:', error)
      });
    }
  }

  onWithdrawal() {
    if (this.withdrawalForm.valid) {
      const { accountId, amount, description } = this.withdrawalForm.value;
      this.transactionService.processWithdrawal(accountId, amount, description).subscribe({
        next: () => {
          this.loadTransactions();
          this.closeForm();
        },
        error: (error) => console.error('Error processing withdrawal:', error)
      });
    }
  }

  onTransfer() {
    if (this.transferForm.valid) {
      const { fromAccountId, toAccountId, amount, description } = this.transferForm.value;
      if (fromAccountId === toAccountId) {
        alert('Source and destination accounts cannot be the same');
        return;
      }
      
      this.transactionService.processTransfer(fromAccountId, toAccountId, amount, description).subscribe({
        next: () => {
          this.loadTransactions();
          this.closeForm();
        },
        error: (error) => console.error('Error processing transfer:', error)
      });
    }
  }

  getAccountInfo(accountId: number): string {
    const account = this.accounts().find(a => a.id === accountId);
    return account ? `${account.accountNumber} (${account.accountType})` : 'Unknown Account';
  }

  getTransactionTypeClass(type: TransactionType): string {
    switch (type) {
      case TransactionType.DEPOSIT:
      case TransactionType.TRANSFER_IN:
      case TransactionType.INTEREST_CREDIT:
      case TransactionType.LOAN_DISBURSEMENT:
        return 'transaction-credit';
      case TransactionType.WITHDRAWAL:
      case TransactionType.TRANSFER_OUT:
      case TransactionType.FEE_DEBIT:
      case TransactionType.LOAN_PAYMENT:
        return 'transaction-debit';
      default:
        return '';
    }
  }
}
