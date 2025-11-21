export interface Payment {
  id?: number;
  paymentReference: string;
  paymentAmount: number;
  principalAmount: number;
  interestAmount: number;
  lateFee?: number;
  paymentDate: string;
  dueDate: string;
  paymentMethod: PaymentMethod;
  paymentStatus: PaymentStatus;
  transactionId?: string;
  remarks?: string;
  createdAt?: string;
  updatedAt?: string;
  loanId: number;
}

export enum PaymentMethod {
  CASH = 'CASH',
  BANK_TRANSFER = 'BANK_TRANSFER',
  CHEQUE = 'CHEQUE',
  ONLINE = 'ONLINE',
  CARD = 'CARD',
  UPI = 'UPI'
}

export enum PaymentStatus {
  PENDING = 'PENDING',
  COMPLETED = 'COMPLETED',
  FAILED = 'FAILED',
  CANCELLED = 'CANCELLED',
  REFUNDED = 'REFUNDED'
}