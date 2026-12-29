import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { ActivatedRouteSnapshot, Router, RouterStateSnapshot, UrlTree, provideRouter } from '@angular/router';
import { environment } from '../../environments/environment';
import { authInterceptor } from './auth.interceptor';
import { adminGuard, authGuard } from './guards';

function storeSession(type: 'USER' | 'ADMIN', secondsLeft = 600): string {
  const payload = btoa(JSON.stringify({ exp: Math.floor(Date.now() / 1000) + secondsLeft }));
  const token = `Bearer x.${payload}.y`;
  localStorage.setItem('session', JSON.stringify({ id: 1, token, type }));
  return token;
}

describe('sesion, interceptor y guards', () => {
  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
      ],
    });
  });

  const runAuthGuard = () => TestBed.runInInjectionContext(() =>
    authGuard({} as ActivatedRouteSnapshot, { url: '/orders' } as RouterStateSnapshot));
  const runAdminGuard = () => TestBed.runInInjectionContext(() => adminGuard({}, []));

  it('envia el token solo a la API', () => {
    const token = storeSession('USER');
    const http = TestBed.inject(HttpClient);
    const backend = TestBed.inject(HttpTestingController);

    http.get(`${environment.apiUrl}/orders`).subscribe();
    http.get('https://otro.example/x').subscribe();

    expect(backend.expectOne(`${environment.apiUrl}/orders`).request.headers.get('Authorization')).toBe(token);
    expect(backend.expectOne('https://otro.example/x').request.headers.has('Authorization')).toBeFalse();
  });

  it('cierra la sesion ante un 401', () => {
    storeSession('USER');
    spyOn(TestBed.inject(Router), 'navigate');
    TestBed.inject(HttpClient).get(`${environment.apiUrl}/orders`).subscribe({ error: () => {} });
    TestBed.inject(HttpTestingController).expectOne(`${environment.apiUrl}/orders`)
      .flush(null, { status: 401, statusText: 'Unauthorized' });

    expect(localStorage.getItem('session')).toBeNull();
  });

  it('authGuard redirige sin sesion o con token caducado', () => {
    expect(runAuthGuard() instanceof UrlTree).toBeTrue();
    storeSession('USER', -10);
    expect(runAuthGuard() instanceof UrlTree).toBeTrue();
  });

  it('adminGuard rechaza a un USER', () => {
    storeSession('USER');
    expect(runAdminGuard() instanceof UrlTree).toBeTrue();
  });

  it('adminGuard admite a un ADMIN', () => {
    storeSession('ADMIN');
    expect(runAdminGuard()).toBeTrue();
  });
});
