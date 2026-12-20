
import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';

import { Policy, PolicyService } from '../../core/services/policy';
import { Claim, ClaimService } from '../../core/services/claim';

@Component({
  selector: 'app-dashboard',
  imports: [CommonModule, RouterLink],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css'
})
export class Dashboard implements OnInit {

  policies: Policy[] = [];
  claims: Claim[] = [];
  recentClaims: Claim[] = [];

  totalPolicies = 0;
  activePolicies = 0;
  pendingClaims = 0;
  totalCoverage = 0;

  loading = true;
  errorMessage = '';

  private policiesLoaded = false;
  private claimsLoaded = false;

  constructor(
    private policyService: PolicyService,
    private claimService: ClaimService
  ) {}

  ngOnInit(): void {
    this.loadDashboardData();
  }

  loadDashboardData(): void {
    this.loading = true;
    this.errorMessage = '';
    this.policiesLoaded = false;
    this.claimsLoaded = false;

    // Load the logged-in customer's policies
    this.policyService.getAllPolicies().subscribe({
      next: (response) => {
        this.policies = response;

        this.totalPolicies = response.length;

        this.activePolicies = response.filter(
          policy => policy.status === 'ACTIVE'
        ).length;

        this.totalCoverage = response.reduce((total, policy) => {
          const product = (policy as Policy & {
            insuranceProduct?: { coverageAmount?: number }
          }).insuranceProduct;

          return total + (product?.coverageAmount ?? 0);
        }, 0);

        this.policiesLoaded = true;
        this.finishLoading();
      },
      error: (error) => {
        console.error('Dashboard policy error:', error);
        this.errorMessage = 'Unable to load policy information.';
        this.policiesLoaded = true;
        this.finishLoading();
      }
    });

    // Load the logged-in customer's claims
    this.claimService.getAllClaims().subscribe({
      next: (response) => {
        this.claims = response;

        this.pendingClaims = response.filter(
          claim => claim.status === 'PENDING'
        ).length;

        this.recentClaims = [...response]
          .sort((a, b) =>
            new Date(b.claimDate).getTime() -
            new Date(a.claimDate).getTime()
          )
          .slice(0, 5);

        this.claimsLoaded = true;
        this.finishLoading();
      },
      error: (error) => {
        console.error('Dashboard claim error:', error);
        this.errorMessage = this.errorMessage
          ? 'Unable to load dashboard information.'
          : 'Unable to load claim information.';

        this.claimsLoaded = true;
        this.finishLoading();
      }
    });
  }

  private finishLoading(): void {
    if (this.policiesLoaded && this.claimsLoaded) {
      this.loading = false;
    }
  }
}
