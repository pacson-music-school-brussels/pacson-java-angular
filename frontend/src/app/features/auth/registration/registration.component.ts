import { Component, inject, signal } from '@angular/core';

// Components.
import { ContainerComponent } from '@shared/ui/container/container.component';
import { PasswordComponent } from '@features/auth/shared/password/password.component';
import { ButtonComponent } from '@shared/ui/button/button.component';
import { AlertComponent } from '@shared/ui/alert/alert.component';
// Reactive Form.
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
// Router.
import { Router, RouterLink } from '@angular/router';
// Service
import { AuthService } from '../service/auth.service';
import { Account, AccountRequest } from '@features/account/model/account';

@Component({
  imports: [
    ContainerComponent,
    PasswordComponent,
    ButtonComponent,
    AlertComponent,
    ReactiveFormsModule,
    RouterLink,
  ],
  selector: 'app-registration',
  styleUrl: './registration.component.css',
  templateUrl: './registration.component.html',
})
export class RegistrationComponent {
  // Signals.
  protected readonly error = signal<string | null>(null);
  // Services.
  private service = inject(AuthService);
  /*
    export interface Account {
      accountId: number;
      email: string;
      emailVerifiedAt?: string;
      firstName: string;
      lastName: string;
      password?: string;
      telephone: string;
      profileUrl?: string;
      role?: Role;
      active: boolean;
      createdAt?: string | null;
      updatedAt?: string | null;
      lastLoginAt?: string | null;
      anonymizedAt?: string | null;
      privacyPolicyAcceptedAt?: string;
      privacyPolicyVersion?: string;
    }
  */

  // Registration Form.
  registerForm = new FormGroup({
    firstName: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.pattern(/\S/)],
    }),
    lastName: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.pattern(/\S/)],
    }),
    email: new FormControl('', {
      nonNullable: true,
      validators: [Validators.email, Validators.required],
    }),
    telephone: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required],
    }),
    password: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.minLength(8)],
    }),
    privacyPolicyAcceptedAt: new FormControl(false, {
      nonNullable: true,
      validators: [Validators.requiredTrue],
    }),
  });
  protected register() {
    // reset error.
    this.error.set(null);
    if (this.registerForm.invalid) {
      this.error.set("Please fill correctly the fields.");
      return;
    }
    // TODO mailer to send mail to activate account.
    const values =  this.registerForm.getRawValue();
    const account:AccountRequest = {...values, role:'STUDENT'};
    this.service.createAccount(account).subscribe({
      error: (err) => this.error.set(err),
      next: (response) => console.log(response)
    })
  }
}
