import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { Auth } from '../../../core/services/auth';

@Component({
  selector: 'app-login',
  imports: [FormsModule, RouterLink],
  templateUrl: './login.html',
  styleUrl: './login.css'
})
export class Login {

  email = '';
  password = '';
  rememberMe = false;
  passwordVisible = false;
  submitted = false;
  errorMessage = '';
  loading = false;

  constructor(
    private auth: Auth,
    private router: Router
  ) {}

  onSubmit(): void {

    this.submitted = true;
    this.errorMessage = '';

    if (!this.email || !this.password || this.loading) {
      return;
    }

    this.loading = true;

    this.auth.login({
      email: this.email,
      password: this.password
    }).subscribe({

      next: (response) => {

        this.loading = false;

        if (response.role === 'ADMIN') {
          this.router.navigate(['/admin']);
        } else {
          this.router.navigate(['/dashboard']);
        }

      },

      error: (error) => {

        this.loading = false;

        this.errorMessage =
          error.error?.message || 'Invalid email or password';

      }

    });
  }
}