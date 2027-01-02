import { Component, inject, signal } from '@angular/core';
// Components.
import { ContainerComponent } from '@shared/ui/container/container.component';
import { ButtonComponent } from '@shared/ui/button/button.component';
import { AlertComponent } from '@shared/ui/alert/alert.component';
import { PasswordComponent } from '../shared/password/password.component';
// Reactive Form.
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
// Router.
import { Router, RouterLink} from '@angular/router';

@Component({
  imports: [ContainerComponent, ButtonComponent, PasswordComponent, AlertComponent, ReactiveFormsModule, RouterLink],
  selector: 'app-login',
  styleUrl: './login.component.css',
  templateUrl: './login.component.html',
})
export class LoginComponent {
  // Router.
  private router = inject(Router);
  // Signals.
  protected readonly error = signal('');
  // Login Form.
  loginForm = new FormGroup({
    email: new FormControl('', {
      validators: [Validators.email, Validators.required],
    }),
    password: new FormControl('', {
      validators: [Validators.required],
    }),
  });
  
  // Login Events
  login() {
    // Values.
    const { email, password } = this.loginForm.value;
    const params = { email: email!, pwd: password! };
    console.log('login', email);
  }
}
