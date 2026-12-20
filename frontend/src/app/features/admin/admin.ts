
import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';

import { forkJoin, of } from 'rxjs';
import { catchError, timeout } from 'rxjs/operators';

import { CustomerService } from '../../core/services/customer';
import { ProductService } from '../../core/services/product';
import { PolicyService } from '../../core/services/policy';
import { Claim, ClaimService } from '../../core/services/claim';

@Component({
  selector: 'app-admin',
  imports: [CommonModule, RouterLink],
  templateUrl: './admin.html',
  styleUrl: './admin.css'
})
export class Admin implements OnInit {

  totalCustomers = 0;
  totalProducts = 0;
  totalPolicies = 0;
  totalClaims = 0;
  pendingClaims = 0;

  recentClaims: Claim[] = [];

  loading = false;
  errorMessage = '';

  constructor(
    private customerService: CustomerService,
    private productService: ProductService,
    private policyService: PolicyService,
    private claimService: ClaimService
  ) {}

  ngOnInit(): void {
    this.loadAdminDashboard();
  }

  refreshDashboard(): void {
    window.location.reload();
  }

  loadAdminDashboard(): void {

    this.loading = true;
    this.errorMessage = '';

    forkJoin({

      customers: this.customerService.getAllCustomers().pipe(
        timeout(15000),
        catchError(error => {
          console.error('Customer loading error:', error);
          return of(null);
        })
      ),

      products: this.productService.getAllProducts().pipe(
        timeout(15000),
        catchError(error => {
          console.error('Product loading error:', error);
          return of(null);
        })
      ),

      policies: this.policyService.getAllPolicies().pipe(
        timeout(15000),
        catchError(error => {
          console.error('Policy loading error:', error);
          return of(null);
        })
      ),

      claims: this.claimService.getAllClaims().pipe(
        timeout(15000),
        catchError(error => {
          console.error('Claim loading error:', error);
          return of(null);
        })
      )

    }).subscribe({

      next: (result) => {

        let failedRequests = 0;

        if (result.customers !== null) {
          this.totalCustomers = result.customers.length;
        } else {
          failedRequests++;
        }

        if (result.products !== null) {
          this.totalProducts = result.products.length;
        } else {
          failedRequests++;
        }

        if (result.policies !== null) {
          this.totalPolicies = result.policies.length;
        } else {
          failedRequests++;
        }

        if (result.claims !== null) {

          this.totalClaims = result.claims.length;

          this.pendingClaims = result.claims.filter(
            claim => claim.status === 'PENDING'
          ).length;

          this.recentClaims = [...result.claims]
            .sort((a, b) =>
              new Date(b.claimDate).getTime() -
              new Date(a.claimDate).getTime()
            )
            .slice(0, 5);

        } else {
          failedRequests++;
        }

        if (failedRequests > 0) {
          this.errorMessage =
            `${failedRequests} dashboard section(s) could not be loaded.`;
        }

        this.loading = false;
      },

      error: (error) => {
        console.error('Dashboard loading error:', error);
        this.errorMessage = 'Unable to load the admin dashboard.';
        this.loading = false;
      }

    });
  }
}
