export interface Loan {
  id?: number;
  loanNumber?: string;
  loanType: LoanType;
  principalAmount: number;
  interestRate: number;
  loanTermMonths: number;
  outstandingBalance?: number;
  monthlyPayment?: number;
  startDate: string;
  endDate?: string;
  loanStatus: LoanStatus;
  purpose?: string;
  createdAt?: string;
  updatedAt?: string;
  memberId: number;
  memberName?: string;
}

export enum LoanType {
  PERSONAL = 'PERSONAL',
  HOME = 'HOME',
  VEHICLE = 'VEHICLE',
  EDUCATION = 'EDUCATION',
  BUSINESS = 'BUSINESS',
  GOLD = 'GOLD',
  AGRICULTURE = 'AGRICULTURE'
}

export enum LoanStatus {
  PENDING = 'PENDING',
  APPROVED = 'APPROVED',
  ACTIVE = 'ACTIVE',
  COMPLETED = 'COMPLETED',
  DEFAULTED = 'DEFAULTED',
  REJECTED = 'REJECTED'
}