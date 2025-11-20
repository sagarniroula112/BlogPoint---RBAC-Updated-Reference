import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { LoginResponse } from '../models/LoginResponse';

@Component({
  selector: 'app-login-component',
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './login-component.html',
  styleUrl: './login-component.css',
})
export class LoginComponent {
  email = '';
  password = '';

  constructor(private http: HttpClient, private router: Router) {}

  login() {
    const body = {
      email: this.email,
      password: this.password,
    };

    this.http.post<LoginResponse>('http://localhost:8080/api/login', body).subscribe({
      next: (res) => {
        console.log('Access Token:', res.accessToken);
        console.log('Refresh Token:', res.refreshToken);

        // Save tokens in localStorage
        localStorage.setItem('accessToken', res.accessToken);
        localStorage.setItem('refreshToken', res.refreshToken);

        // Redirect after login
        this.router.navigate(['/posts']);
      },
      error: (err) => {
        console.error('Login failed', err);
      },
    });
  }

  loginWithGoogle() {
    window.location.href = 'http://localhost:8080/oauth2/authorization/google';
  }
}
