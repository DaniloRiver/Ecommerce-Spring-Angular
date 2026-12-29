import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { environment } from '../../environments/environment';
import { NewUser, Session } from './models';

const KEY = 'session';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly session = signal<Session | null>(readSession());

  readonly isLoggedIn = computed(() => this.session() !== null);
  readonly isAdmin = computed(() => this.session()?.type === 'ADMIN');
  readonly userId = computed(() => this.session()?.id ?? 0);

  /** Cabecera Authorization, o null si no hay sesion vigente. */
  token(): string | null {
    const current = this.session();
    if (current && isExpired(current.token)) {
      this.logout();
      return null;
    }
    return current?.token ?? null;
  }

  login(email: string, password: string): Observable<Session> {
    return this.http
      .post<Session>(`${environment.apiUrl}/security/login`, { username: email, password })
      .pipe(tap(session => {
        localStorage.setItem(KEY, JSON.stringify(session));
        this.session.set(session);
      }));
  }

  register(user: NewUser): Observable<unknown> {
    return this.http.post(`${environment.apiUrl}/security/register`, user);
  }

  logout(): void {
    localStorage.removeItem(KEY);
    this.session.set(null);
  }
}

function readSession(): Session | null {
  try {
    const session = JSON.parse(localStorage.getItem(KEY) ?? 'null') as Session | null;
    return session && !isExpired(session.token) ? session : null;
  } catch {
    return null;
  }
}

/** Solo evita enviar tokens caducados; la validacion real la hace la API. */
function isExpired(token: string): boolean {
  try {
    const payload = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
    return JSON.parse(atob(payload)).exp * 1000 <= Date.now();
  } catch {
    return true;
  }
}
