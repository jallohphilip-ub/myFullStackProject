export interface Savings {
  id?: number;
  accountNumber: string;
  accountType: SavingsAccountType;
  currentBalance: number;
  minimumBalance?: number;
  interestRate: number;
  openingDate: string;
  maturityDate?: string;
  lastTransactionDate?: string;
  status: SavingsStatus;
  createdAt?: string;
  updatedAt?: string;
  memberId: number;
}

export enum SavingsAccountType {
  REGULAR = 'REGULAR',
  FIXED_DEPOSIT = 'FIXED_DEPOSIT',
  RECURRING_DEPOSIT = 'RECURRING_DEPOSIT',
  PENSION = 'PENSION'
}

export enum SavingsStatus {
  ACTIVE = 'ACTIVE',
  INACTIVE = 'INACTIVE',
  CLOSED = 'CLOSED',
  FROZEN = 'FROZEN'
}