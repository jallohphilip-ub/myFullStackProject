export interface Account {
  id?: number;
  accountNumber?: string;
  accountType: AccountType;
  balance: number;
  interestRate: number;
  accountStatus: AccountStatus;
  createdAt?: string;
  updatedAt?: string;
  memberId: number;
  memberName?: string;
}

export enum AccountType {
  SAVINGS = 'SAVINGS',
  CURRENT = 'CURRENT',
  FIXED_DEPOSIT = 'FIXED_DEPOSIT',
  RECURRING_DEPOSIT = 'RECURRING_DEPOSIT'
}

export enum AccountStatus {
  ACTIVE = 'ACTIVE',
  INACTIVE = 'INACTIVE',
  CLOSED = 'CLOSED',
  FROZEN = 'FROZEN'
}