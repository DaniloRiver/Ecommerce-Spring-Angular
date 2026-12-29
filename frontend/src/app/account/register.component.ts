import { Component, inject } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../core/auth.service';
import { errorMessage } from '../core/error-message';

@Component({
  selector: 'app-register',
  standalone: false,
  template: `
    <div class="auth">
      <div class="auth-aside vichy"><div class="stitched"><p class="h4 mb-0">Con tu cuenta compras y sigues tus pedidos.</p></div></div>
      <form class="auth-form" [formGroup]="form" (ngSubmit)="submit()">
        <h1 class="page-title">Crear cuenta</h1>
        <div class="field-grid">
          @for (field of fields; track field.name) {
            <div class="mb-3" [class.wide]="field.name === 'username' || field.name === 'email' || field.name === 'password'">
              <label class="form-label" [for]="field.name">{{ field.label }}</label>
              <input class="form-control" [id]="field.name" [type]="field.type" [formControlName]="field.name">
            </div>
          }
        </div>
        @if (error) { <div class="alert alert-danger">{{ error }}</div> }
        <button class="btn btn-primary btn-lg w-100" [disabled]="form.invalid || sending">Crear cuenta</button>
        <p class="mt-3 mb-0 text-center">¿Ya tienes cuenta? <a routerLink="/login">Entrar</a></p>
      </form>
    </div>
  `,
})
export class RegisterComponent {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  readonly fields = [
    { name: 'username', label: 'Usuario', type: 'text' },
    { name: 'firstname', label: 'Nombre', type: 'text' },
    { name: 'lastname', label: 'Apellido', type: 'text' },
    { name: 'email', label: 'Email', type: 'email' },
    { name: 'address', label: 'Dirección', type: 'text' },
    { name: 'cellphone', label: 'Teléfono', type: 'tel' },
    { name: 'password', label: 'Contraseña (mínimo 6 caracteres)', type: 'password' },
  ];
  readonly form = inject(FormBuilder).nonNullable.group({
    username: ['', Validators.required],
    firstname: ['', Validators.required],
    lastname: ['', Validators.required],
    email: ['', [Validators.required, Validators.email]],
    address: [''],
    cellphone: [''],
    password: ['', [Validators.required, Validators.minLength(6)]],
  });
  sending = false;
  error = '';

  submit(): void {
    this.sending = true;
    this.error = '';
    this.auth.register(this.form.getRawValue()).subscribe({
      next: () => this.router.navigate(['/login'], { queryParams: { registered: true } }),
      error: e => { this.error = errorMessage(e); this.sending = false; },
    });
  }
}
