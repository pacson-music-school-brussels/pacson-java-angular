import { Component, signal, input } from '@angular/core';
import { FormControl, ReactiveFormsModule} from '@angular/forms';
// Lucide icon
import {LucideEye, LucideEyeOff} from '@lucide/angular';

@Component({
  imports: [LucideEye, LucideEyeOff,ReactiveFormsModule ],
  selector: 'div[app-password]',
  host:{},
  templateUrl: './password.component.html',
})
export class PasswordComponent {
  public control = input.required<FormControl>();
  protected readonly isHidden = signal(true);
}
