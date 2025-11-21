import { Routes } from '@angular/router';
import { Dashboard } from './components/dashboard/dashboard';
import { Members } from './components/members/members';
import { Accounts } from './components/accounts/accounts';
import { Loans } from './components/loans/loans';
import { Transactions } from './components/transactions/transactions';
import { Login } from './components/login/login';
import { AuthGuard } from './guards/auth.guard';

export const routes: Routes = [
  { path: '', redirectTo: '/dashboard', pathMatch: 'full' },
  { path: 'login', component: Login },
  { path: 'dashboard', component: Dashboard, canActivate: [AuthGuard] },
  { path: 'members', component: Members, canActivate: [AuthGuard] },
  { path: 'accounts', component: Accounts, canActivate: [AuthGuard] },
  { path: 'loans', component: Loans, canActivate: [AuthGuard] },
  { path: 'transactions', component: Transactions, canActivate: [AuthGuard] }
];
