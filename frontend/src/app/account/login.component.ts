import { Component, inject } from '@angular/core';
import { FormBuilder, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { AuthService } from '../core/auth.service';
import { errorMessage } from '../core/error-message';

@Component({
  selector: 'app-login',
  standalone: false,
  template: `
    <div class="auth">
      <div class="auth-aside vichy"><div class="stitched"><p class="h4 mb-0">Qué bueno verte de nuevo.</p></div></div>
      <form class="auth-form" [formGroup]="form" (ngSubmit)="submit()">
        <h1 class="page-title">Entrar</h1>
        @if (registered) { <div class="alert alert-success">Cuenta creada. Ya puedes entrar.</div> }
        <label class="form-label" for="email">Email</label>
        <input id="email" type="email" class="form-control mb-3" formControlName="email" autocomplete="username">
        <label class="form-label" for="password">Contraseña</label>
        <input id="password" type="password" class="form-control mb-4" formControlName="password" autocomplete="current-password">
        @if (error) { <div class="alert alert-danger">{{ error }}</div> }
        <button class="btn btn-primary btn-lg w-100" [disabled]="form.invalid || sending">Entrar</button>
        <p class="mt-3 mb-0 text-center">¿No tienes cuenta? <a routerLink="/register">Crear cuenta</a></p>
      </form>
    </div>
  `,
})
export class LoginComponent {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly query = inject(ActivatedRoute).snapshot.queryParamMap;

  readonly registered = this.query.has('registered');
  readonly form = inject(FormBuilder).nonNullable.group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', Validators.required],
  });
  sending = false;
  error = '';

  submit(): void {
    const { email, password } = this.form.getRawValue();
    this.sending = true;
    this.error = '';
    this.auth.login(email, password).subscribe({
      // navigateByUrl solo admite rutas de la propia aplicacion
      next: () => this.router.navigateByUrl(this.query.get('returnUrl') ?? '/'),
      error: e => { this.error = errorMessage(e); this.sending = false; },
    });
  }
}
