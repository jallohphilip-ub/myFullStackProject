export interface Transaction {
  id?: number;
  transactionNumber?: string;
  transactionType: TransactionType;
  amount: number;
  description?: string;
  referenceNumber?: string;
  transactionStatus: TransactionStatus;
  balanceAfter?: number;
  transactionDate?: string;
  createdAt?: string;
  accountId: number;
  accountNumber?: string;
}

export enum TransactionType {
  DEPOSIT = 'DEPOSIT',
  WITHDRAWAL = 'WITHDRAWAL',
  TRANSFER_IN = 'TRANSFER_IN',
  TRANSFER_OUT = 'TRANSFER_OUT',
  INTEREST_CREDIT = 'INTEREST_CREDIT',
  FEE_DEBIT = 'FEE_DEBIT',
  LOAN_DISBURSEMENT = 'LOAN_DISBURSEMENT',
  LOAN_PAYMENT = 'LOAN_PAYMENT'
}

export enum TransactionStatus {
  PENDING = 'PENDING',
  COMPLETED = 'COMPLETED',
  FAILED = 'FAILED',
  CANCELLED = 'CANCELLED'
}