import { Routes } from '@angular/router';

import { Login } from './features/auth/login/login';
import { Register } from './features/auth/register/register';
import { Layout } from './shared/layout/layout';

import { Dashboard } from './features/dashboard/dashboard';
import { Admin } from './features/admin/admin';
import { Customers } from './features/customers/customers';
import { Products } from './features/products/products';
import { Policies } from './features/policies/policies';
import { Claims } from './features/claims/claims';

import { authGuard } from './core/guards/auth.guard';
import { adminGuard } from './core/guards/admin.guard';


export const routes: Routes = [
  { path: '', redirectTo: 'login', pathMatch: 'full' },

  { path: 'login', component: Login },
  { path: 'register', component: Register },

  {
    path: '',
    component: Layout,
    canActivate: [authGuard],
    children: [
      { path: 'dashboard', component: Dashboard },
      { path: 'customers', component: Customers },
      { path: 'products', component: Products },
      { path: 'policies', component: Policies },
      { path: 'claims', component: Claims },

      {
        path: 'admin',
        component: Admin,
        canActivate: [adminGuard]
      }
    ]
  },

  { path: '**', redirectTo: 'login' }
];