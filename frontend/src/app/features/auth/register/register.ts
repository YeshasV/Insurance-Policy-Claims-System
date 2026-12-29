import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { Auth } from '../../../core/services/auth';

@Component({
  selector: 'app-register',
  imports: [FormsModule, RouterLink],
  templateUrl: './register.html',
  styleUrl: './register.css'
})
export class Register {
  today = new Date().toISOString().split('T')[0];
  name = '';
  email = '';
  phone = '';
  address = '';
  dateOfBirth = '';
  password = '';
  confirmPassword = '';

  loading = false;
  errorMessage = '';
  successMessage = '';

  constructor(private auth: Auth) {}

  onSubmit(): void {

    this.errorMessage = '';
    this.successMessage = '';

    if (this.password !== this.confirmPassword) {
      this.errorMessage = 'Passwords do not match!';
      return;
    }

    if (new Date(this.dateOfBirth) >= new Date()) {
      this.errorMessage = 'Date of birth must be in the past.';
      return;
    }

    if (this.loading) {
      return;
    }

    this.loading = true;

    this.auth.register({
      name: this.name,
      email: this.email,
      password: this.password,
      phone: this.phone,
      address: this.address,
      dateOfBirth: this.dateOfBirth
    }).subscribe({

      next: (response) => {
        this.loading = false;

        this.successMessage =
          response?.message || 'Registration successful! You can now login.';

        this.name = '';
        this.email = '';
        this.phone = '';
        this.address = '';
        this.dateOfBirth = '';
        this.password = '';
        this.confirmPassword = '';
      },

      error: (error) => {
        this.loading = false;

        this.errorMessage =
          error.error?.message || 'Registration failed. Please try again.';
      }

    });
  }
}