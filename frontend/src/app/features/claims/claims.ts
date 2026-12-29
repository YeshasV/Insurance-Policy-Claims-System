
import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import { Claim, ClaimRequest, ClaimService } from '../../core/services/claim';
import { Policy, PolicyService } from '../../core/services/policy';

type ClaimStatus = 'PENDING' | 'APPROVED' | 'REJECTED';

@Component({
  selector: 'app-claims',
  imports: [CommonModule, FormsModule],
  templateUrl: './claims.html',
  styleUrl: './claims.css'
})
export class Claims implements OnInit {

  claims: Claim[] = [];
  policies: Policy[] = [];

  loading = false;
  saving = false;

  errorMessage = '';
  successMessage = '';

  searchTerm = '';
  statusFilter = 'ALL';

  showForm = false;

  isAdmin = localStorage.getItem('role') === 'ADMIN';

  claimForm: ClaimRequest = this.emptyForm();

  constructor(
    private claimService: ClaimService,
    private policyService: PolicyService
  ) {}

  ngOnInit(): void {
    this.loadClaims();
    this.loadPolicies();
  }

  emptyForm(): ClaimRequest {
    return {
      policyId: 0,
      claimAmount: 0,
      description: ''
    };
  }

  // Load claims
  loadClaims(): void {
    this.loading = true;
    this.errorMessage = '';

    this.claimService.getAllClaims().subscribe({
      next: (response) => {
        this.claims = response;
        this.loading = false;
      },
      error: (error) => {
        console.error('Claim loading error:', error);

        this.errorMessage =
          error.error?.message || 'Unable to load claims.';

        this.loading = false;
      }
    });
  }

  // Load active policies
  loadPolicies(): void {
    this.policyService.getAllPolicies().subscribe({
      next: (response) => {
        this.policies = response.filter(
          policy => policy.status === 'ACTIVE'
        );
      },
      error: (error) => {
        console.error('Policy loading error:', error);
        this.errorMessage = 'Unable to load active policies.';
      }
    });
  }

  // Search and filter claims
  get filteredClaims(): Claim[] {
    const search = this.searchTerm.toLowerCase().trim();

    return this.claims.filter(claim => {

      const policyId = String(claim.policy?.policyId ?? '');
      const description = claim.description || '';

      const matchesSearch =
        String(claim.claimId).includes(search) ||
        policyId.includes(search) ||
        description.toLowerCase().includes(search);

      const matchesStatus =
        this.statusFilter === 'ALL' ||
        claim.status === this.statusFilter;

      return matchesSearch && matchesStatus;
    });
  }

  // Open form
  openForm(): void {
    this.claimForm = this.emptyForm();
    this.errorMessage = '';
    this.successMessage = '';
    this.showForm = true;
  }

  // Close form
  closeForm(): void {
    this.showForm = false;
    this.claimForm = this.emptyForm();
  }

  // Submit claim
  submitClaim(): void {

    if (this.saving) {
      return;
    }

    this.errorMessage = '';
    this.successMessage = '';

    if (this.policies.length === 0) {
      this.errorMessage = 'No active policies available.';
      return;
    }

    if (
      !this.claimForm.policyId ||
      this.claimForm.claimAmount <= 0 ||
      !this.claimForm.description.trim()
    ) {
      this.errorMessage = 'Please enter valid claim details.';
      return;
    }

    const payload: ClaimRequest = {
      policyId: Number(this.claimForm.policyId),
      claimAmount: Number(this.claimForm.claimAmount),
      description: this.claimForm.description.trim()
    };

    this.saving = true;

    this.claimService.submitClaim(payload).subscribe({
      next: () => {
        this.saving = false;
        this.closeForm();

        this.successMessage = 'Claim submitted successfully.';

        this.loadClaims();
      },

      error: (error) => {
        console.error('Claim submission error:', error);

        this.saving = false;

        this.errorMessage =
          error.error?.message || 'Unable to submit claim.';
      }
    });
  }

  // Update claim status (Admin only)
  changeStatus(claim: Claim, status: string): void {

    if (!this.isAdmin) {
      return;
    }

    this.errorMessage = '';
    this.successMessage = '';

    this.claimService.updateClaimStatus(
      claim.claimId,
      status as ClaimStatus
    ).subscribe({
      next: () => {
        this.successMessage =
          'Claim status updated successfully.';

        this.loadClaims();
      },

      error: (error) => {
        console.error('Claim status error:', error);

        this.errorMessage =
          error.error?.message || 'Unable to update claim status.';
      }
    });
  }

  // Delete claim (Admin only)
  deleteClaim(claim: Claim): void {

    if (!this.isAdmin) {
      return;
    }

    const confirmed = window.confirm(
      `Are you sure you want to delete claim #${claim.claimId}?`
    );

    if (!confirmed) {
      return;
    }

    this.errorMessage = '';
    this.successMessage = '';

    this.claimService.deleteClaim(claim.claimId).subscribe({
      next: () => {
        this.successMessage = 'Claim deleted successfully.';
        this.loadClaims();
      },

      error: (error) => {
        console.error('Claim deletion error:', error);

        this.errorMessage =
          error.error?.message || 'Unable to delete claim.';
      }
    });
  }
}
