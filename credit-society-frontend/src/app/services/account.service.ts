import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from './api.service';
import { Account, AccountType, AccountStatus } from '../models/account.model';

@Injectable({
  providedIn: 'root'
})
export class AccountService {
  private endpoint = '/accounts';

  constructor(private apiService: ApiService) {}

  getAllAccounts(): Observable<Account[]> {
    return this.apiService.get<Account[]>(this.endpoint);
  }

  getAccountById(id: number): Observable<Account> {
    return this.apiService.get<Account>(`${this.endpoint}/${id}`);
  }

  getAccountByAccountNumber(accountNumber: string): Observable<Account> {
    return this.apiService.get<Account>(`${this.endpoint}/account-number/${accountNumber}`);
  }

  getAccountsByMemberId(memberId: number): Observable<Account[]> {
    return this.apiService.get<Account[]>(`${this.endpoint}/member/${memberId}`);
  }

  getAccountsByType(accountType: AccountType): Observable<Account[]> {
    return this.apiService.get<Account[]>(`${this.endpoint}/type/${accountType}`);
  }

  getAccountsByStatus(accountStatus: AccountStatus): Observable<Account[]> {
    return this.apiService.get<Account[]>(`${this.endpoint}/status/${accountStatus}`);
  }

  createAccount(account: Account): Observable<Account> {
    return this.apiService.post<Account>(this.endpoint, account);
  }

  updateAccount(id: number, account: Account): Observable<Account> {
    return this.apiService.put<Account>(`${this.endpoint}/${id}`, account);
  }

  deleteAccount(id: number): Observable<void> {
    return this.apiService.delete<void>(`${this.endpoint}/${id}`);
  }

  updateBalance(accountId: number, newBalance: number): Observable<Account> {
    return this.apiService.put<Account>(`${this.endpoint}/${accountId}/balance`, { balance: newBalance });
  }

  getTotalBalanceByMemberId(memberId: number): Observable<number> {
    return this.apiService.get<number>(`${this.endpoint}/member/${memberId}/total-balance`);
  }
}