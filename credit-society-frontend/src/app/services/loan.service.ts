import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from './api.service';
import { Loan, LoanType, LoanStatus } from '../models/loan.model';

@Injectable({
  providedIn: 'root'
})
export class LoanService {
  private endpoint = '/loans';

  constructor(private apiService: ApiService) {}

  getAllLoans(): Observable<Loan[]> {
    return this.apiService.get<Loan[]>(this.endpoint);
  }

  getLoanById(id: number): Observable<Loan> {
    return this.apiService.get<Loan>(`${this.endpoint}/${id}`);
  }

  getLoanByLoanNumber(loanNumber: string): Observable<Loan> {
    return this.apiService.get<Loan>(`${this.endpoint}/loan-number/${loanNumber}`);
  }

  getLoansByMemberId(memberId: number): Observable<Loan[]> {
    return this.apiService.get<Loan[]>(`${this.endpoint}/member/${memberId}`);
  }

  getLoansByType(loanType: LoanType): Observable<Loan[]> {
    return this.apiService.get<Loan[]>(`${this.endpoint}/type/${loanType}`);
  }

  getLoansByStatus(loanStatus: LoanStatus): Observable<Loan[]> {
    return this.apiService.get<Loan[]>(`${this.endpoint}/status/${loanStatus}`);
  }

  createLoan(loan: Loan): Observable<Loan> {
    return this.apiService.post<Loan>(this.endpoint, loan);
  }

  updateLoan(id: number, loan: Loan): Observable<Loan> {
    return this.apiService.put<Loan>(`${this.endpoint}/${id}`, loan);
  }

  deleteLoan(id: number): Observable<void> {
    return this.apiService.delete<void>(`${this.endpoint}/${id}`);
  }

  approveLoan(loanId: number): Observable<Loan> {
    return this.apiService.put<Loan>(`${this.endpoint}/${loanId}/approve`, {});
  }

  disburseLoan(loanId: number, accountId: number): Observable<void> {
    return this.apiService.post<void>(`${this.endpoint}/${loanId}/disburse`, { accountId });
  }

  getOverdueLoans(): Observable<Loan[]> {
    return this.apiService.get<Loan[]>(`${this.endpoint}/overdue`);
  }

  getTotalOutstandingBalanceByMemberId(memberId: number): Observable<number> {
    return this.apiService.get<number>(`${this.endpoint}/member/${memberId}/outstanding-balance`);
  }
}