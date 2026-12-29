
import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import { Policy, PolicyRequest, PolicyService } from '../../core/services/policy';
import { Customer, CustomerService } from '../../core/services/customer';
import { Product, ProductService } from '../../core/services/product';

@Component({
  selector: 'app-policies',
  imports: [CommonModule, FormsModule],
  templateUrl: './policies.html',
  styleUrl: './policies.css'
})
export class Policies implements OnInit {

  policies: Policy[] = [];
  customers: Customer[] = [];
  products: Product[] = [];

  loading = false;
  saving = false;

  errorMessage = '';
  successMessage = '';

  searchTerm = '';
  statusFilter = 'ALL';

  showForm = false;

  policyForm: PolicyRequest = this.emptyForm();

  isAdmin = localStorage.getItem('role') === 'ADMIN';

  constructor(
    private policyService: PolicyService,
    private customerService: CustomerService,
    private productService: ProductService
  ) {}

  ngOnInit(): void {
    this.loadPolicies();
    this.loadCustomers();
    this.loadProducts();
  }

  emptyForm(): PolicyRequest {
    return {
      customerId: 0,
      productId: 0,
      startDate: '',
      endDate: ''
    };
  }

  loadPolicies(): void {
    this.loading = true;
    this.errorMessage = '';

    this.policyService.getAllPolicies().subscribe({
      next: (response) => {
        this.policies = response;
        this.loading = false;
      },
      error: (error) => {
        console.error('Policy loading error:', error);
        this.errorMessage =
          error.error?.message || 'Unable to load policies.';
        this.loading = false;
      }
    });
  }

  loadCustomers(): void {
    this.customerService.getAllCustomers().subscribe({
      next: (response) => {
        this.customers = response;
      },
      error: (error) => {
        console.error('Customer loading error:', error);
      }
    });
  }

  loadProducts(): void {
    this.productService.getAllProducts().subscribe({
      next: (response) => {
        this.products = response;
      },
      error: (error) => {
        console.error('Product loading error:', error);
      }
    });
  }

  get filteredPolicies(): Policy[] {
    const search = this.searchTerm.toLowerCase();

    return this.policies.filter(policy => {
      const customerName = policy.customer?.name || '';
      const productName = policy.insuranceProduct?.productName || '';

      const matchesSearch =
        customerName.toLowerCase().includes(search) ||
        productName.toLowerCase().includes(search) ||
        String(policy.policyId).includes(search);

      const matchesStatus =
        this.statusFilter === 'ALL' ||
        policy.status === this.statusFilter;

      return matchesSearch && matchesStatus;
    });
  }

  openAddForm(): void {
    this.policyForm = this.emptyForm();
    this.errorMessage = '';
    this.showForm = true;
  }

  closeForm(): void {
    this.showForm = false;
    this.policyForm = this.emptyForm();
  }

  savePolicy(): void {
    this.errorMessage = '';
    this.successMessage = '';

    if (
      !this.policyForm.customerId ||
      !this.policyForm.productId ||
      !this.policyForm.startDate ||
      !this.policyForm.endDate
    ) {
      this.errorMessage = 'Please fill in all policy details.';
      return;
    }

    if (this.policyForm.endDate <= this.policyForm.startDate) {
      this.errorMessage = 'End date must be after start date.';
      return;
    }

    this.saving = true;

    this.policyService.createPolicy(this.policyForm).subscribe({
      next: () => {
        this.saving = false;
        this.closeForm();
        this.successMessage = 'Policy created successfully.';
        this.loadPolicies();
      },
      error: (error) => {
        console.error('Policy creation error:', error);
        this.saving = false;
        this.errorMessage =
          error.error?.message || 'Unable to create policy.';
      }
    });
  }

  changeStatus(policy: Policy, status: string): void {
    this.errorMessage = '';
    this.successMessage = '';

    this.policyService.updatePolicyStatus(
      policy.policyId,
      status
    ).subscribe({
      next: () => {
        this.successMessage = 'Policy status updated successfully.';
        this.loadPolicies();
      },
      error: (error) => {
        console.error('Policy status error:', error);
        this.errorMessage =
          error.error?.message || 'Unable to update policy status.';
      }
    });
  }

  deletePolicy(policy: Policy): void {
    const confirmed = window.confirm(
      `Are you sure you want to delete policy #${policy.policyId}?`
    );

    if (!confirmed) {
      return;
    }

    this.errorMessage = '';
    this.successMessage = '';

    this.policyService.deletePolicy(policy.policyId).subscribe({
      next: () => {
        this.successMessage = 'Policy deleted successfully.';
        this.loadPolicies();
      },
      error: (error) => {
        console.error('Policy deletion error:', error);
        this.errorMessage =
          error.error?.message || 'Unable to delete policy.';
      }
    });
  }
}
