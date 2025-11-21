import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from './api.service';
import { Member, MemberStatus } from '../models/member.model';

@Injectable({
  providedIn: 'root'
})
export class MemberService {
  private endpoint = '/members';

  constructor(private apiService: ApiService) {}

  getAllMembers(): Observable<Member[]> {
    return this.apiService.get<Member[]>(this.endpoint);
  }

  getMemberById(id: number): Observable<Member> {
    return this.apiService.get<Member>(`${this.endpoint}/${id}`);
  }

  getMemberByEmail(email: string): Observable<Member> {
    return this.apiService.get<Member>(`${this.endpoint}/email/${email}`);
  }

  getMemberByMemberNumber(memberNumber: string): Observable<Member> {
    return this.apiService.get<Member>(`${this.endpoint}/member-number/${memberNumber}`);
  }

  searchMembersByName(name: string): Observable<Member[]> {
    return this.apiService.get<Member[]>(`${this.endpoint}/search`, { name });
  }

  getMembersByStatus(status: MemberStatus): Observable<Member[]> {
    return this.apiService.get<Member[]>(`${this.endpoint}/status/${status}`);
  }

  createMember(member: Member): Observable<Member> {
    return this.apiService.post<Member>(this.endpoint, member);
  }

  onboardMember(member: Member): Observable<Member> {
    return this.apiService.post<Member>(`${this.endpoint}/onboard`, member);
  }

  updateMember(id: number, member: Member): Observable<Member> {
    return this.apiService.put<Member>(`${this.endpoint}/${id}`, member);
  }

  deleteMember(id: number): Observable<void> {
    return this.apiService.delete<void>(`${this.endpoint}/${id}`);
  }

  getMemberFinancialSummary(id: number): Observable<any> {
    return this.apiService.get<any>(`${this.endpoint}/${id}/financial-summary`);
  }

  getRecentMembers(days: number = 30): Observable<Member[]> {
    return this.apiService.get<Member[]>(`${this.endpoint}/recent`, { days });
  }

  getMemberCountByStatus(status: MemberStatus): Observable<number> {
    return this.apiService.get<number>(`${this.endpoint}/count/${status}`);
  }
}