
import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import { Customer, CustomerService } from '../../core/services/customer';

@Component({
  selector: 'app-customers',
  imports: [CommonModule, FormsModule],
  templateUrl: './customers.html',
  styleUrl: './customers.css'
})
export class Customers implements OnInit {
  today = new Date().toISOString().split('T')[0];

  customers: Customer[] = [];

  searchTerm = '';
  loading = false;
  saving = false;

  errorMessage = '';
  successMessage = '';

  showForm = false;
  isEditing = false;

  selectedCustomerId: number | null = null;

  isAdmin = localStorage.getItem('role') === 'ADMIN';

  customerForm: Customer = this.emptyCustomer();

  constructor(private customerService: CustomerService) {}

  ngOnInit(): void {
    this.loadCustomers();
  }

  emptyCustomer(): Customer {
    return {
      name: '',
      email: '',
      phone: '',
      address: '',
      dateOfBirth: ''
    };
  }

  getCustomerId(customer: Customer): number | null {
    return customer.customerId ?? customer.id ?? null;
  }

  loadCustomers(): void {
    this.loading = true;
    this.errorMessage = '';

    this.customerService.getAllCustomers().subscribe({
      next: (response) => {
        this.customers = response;
        this.loading = false;
      },
      error: (error) => {
        console.error('Customer loading error:', error);
        this.errorMessage =
          error.error?.message || 'Unable to load customers.';
        this.loading = false;
      }
    });
  }

  get filteredCustomers(): Customer[] {
    const search = this.searchTerm.toLowerCase();

    return this.customers.filter(customer =>
      customer.name.toLowerCase().includes(search) ||
      customer.email.toLowerCase().includes(search) ||
      customer.phone.toLowerCase().includes(search)
    );
  }

  openAddForm(): void {
    this.customerForm = this.emptyCustomer();
    this.selectedCustomerId = null;
    this.isEditing = false;
    this.showForm = true;
    this.errorMessage = '';
    this.successMessage = '';
  }

  openEditForm(customer: Customer): void {
    const id = this.getCustomerId(customer);

    if (id === null) {
      this.errorMessage = 'Customer ID not found.';
      return;
    }

    this.customerForm = { ...customer };
    this.selectedCustomerId = id;
    this.isEditing = true;
    this.showForm = true;
    this.errorMessage = '';
    this.successMessage = '';
  }

  closeForm(): void {
    this.showForm = false;
    this.customerForm = this.emptyCustomer();
    this.selectedCustomerId = null;
  }

  saveCustomer(): void {
    this.errorMessage = '';
    this.successMessage = '';

    if (
      !this.customerForm.name.trim() ||
      !this.customerForm.email.trim() ||
      !this.customerForm.phone.trim() ||
      !this.customerForm.address.trim() ||
      !this.customerForm.dateOfBirth
    ) {
      this.errorMessage = 'Please fill in all customer details.';
      return;
    }

    if (new Date(this.customerForm.dateOfBirth) >= new Date()) {
      this.errorMessage = 'Date of birth must be in the past.';
      return;
    }

    const payload: Customer = {
      name: this.customerForm.name.trim(),
      email: this.customerForm.email.trim(),
      phone: this.customerForm.phone.trim(),
      address: this.customerForm.address.trim(),
      dateOfBirth: this.customerForm.dateOfBirth
    };

    this.saving = true;

    const request = this.isEditing && this.selectedCustomerId !== null
      ? this.customerService.updateCustomer(this.selectedCustomerId, payload)
      : this.customerService.createCustomer(payload);

    request.subscribe({
      next: () => {
        const wasEditing = this.isEditing;

        this.saving = false;
        this.closeForm();

        this.successMessage = wasEditing
          ? 'Customer updated successfully.'
          : 'Customer added successfully.';

        this.loadCustomers();
      },
      error: (error) => {
        console.error('Customer save error:', error);
        this.saving = false;
        this.errorMessage =
          error.error?.message || 'Unable to save customer.';
      }
    });
  }

  deleteCustomer(customer: Customer): void {
    const id = this.getCustomerId(customer);

    if (id === null) {
      this.errorMessage = 'Customer ID not found.';
      return;
    }

    const confirmed = window.confirm(
      `Are you sure you want to delete ${customer.name}?`
    );

    if (!confirmed) {
      return;
    }

    this.errorMessage = '';
    this.successMessage = '';

    this.customerService.deleteCustomer(id).subscribe({
      next: () => {
        this.successMessage = 'Customer deleted successfully.';
        this.loadCustomers();
      },
      error: (error) => {
        console.error('Customer deletion error:', error);
        this.errorMessage =
          error.error?.message || 'Unable to delete customer.';
      }
    });
  }
}
