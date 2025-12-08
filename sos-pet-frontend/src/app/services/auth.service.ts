import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { BehaviorSubject, Observable, tap, catchError } from 'rxjs';
import { Router } from '@angular/router';
import { environment } from '../../environments/environment';
import { LoginRequest, RegisterRequest, AuthResponse } from '../models/auth.model';
import { UserRole } from '../models/user.model';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private apiUrl = `${environment.apiUrl}/auth`;
  private currentUserSubject = new BehaviorSubject<AuthResponse | null>(this.getUserFromStorage());
  public currentUser$ = this.currentUserSubject.asObservable();

  constructor(
    private http: HttpClient,
    private router: Router
  ) {}

  private getUserFromStorage(): AuthResponse | null {
    const token = localStorage.getItem('token');
    const userData = localStorage.getItem('user');
    
    if (token && userData) {
      return JSON.parse(userData);
    }
    return null;
  }

  get currentUserValue(): AuthResponse | null {
    return this.currentUserSubject.value;
  }

  get token(): string | null {
    return localStorage.getItem('token');
  }

  isAuthenticated(): boolean {
    return !!this.token;
  }

  hasRole(role: UserRole): boolean {
    const user = this.currentUserValue;
    return user?.role === role;
  }

  hasAnyRole(roles: UserRole[]): boolean {
    const user = this.currentUserValue;
    return user ? roles.includes(user.role) : false;
  }

  login(credentials: LoginRequest): Observable<AuthResponse> {
    const headers = new HttpHeaders({
      'Content-Type': 'application/json'
    });

    console.log('Enviando login para:', `${this.apiUrl}/login`);
    console.log('Credenciais:', credentials);

    return this.http.post<AuthResponse>(`${this.apiUrl}/login`, credentials, { headers })
      .pipe(
        tap(response => {
          console.log('Resposta do login:', response);
          localStorage.setItem('token', response.token);
          localStorage.setItem('user', JSON.stringify(response));
          this.currentUserSubject.next(response);
        }),
        catchError((error) => {
          console.error('Erro no login:', error);
          throw error;
        })
      );
  }

  register(userData: any): Observable<AuthResponse> {
    const headers = new HttpHeaders({
      'Content-Type': 'application/json'
    });

    // Garantir que o endereço está no formato correto
    const requestBody = {
  fullName: userData.name,
  email: userData.email,
  password: userData.password,
  phone: userData.phone,
  document: userData.cpfCnpj,
  role: userData.role,

  address: `${userData.address.street}, ${userData.address.number} ${userData.address.complement ?? ''} - ${userData.address.neighborhood}`,
  city: userData.address.city,
  state: userData.address.state,
  zipCode: userData.address.zipCode,
  description: userData.description || ''
};

    console.log('Enviando registro para:', `${this.apiUrl}/register`);
    console.log('Dados do registro:', JSON.stringify(requestBody, null, 2));

    return this.http.post<AuthResponse>(`${this.apiUrl}/register`, requestBody, { headers })
      .pipe(
        tap(response => {
          console.log('Resposta do registro:', response);
          if (response.token) {
            localStorage.setItem('token', response.token);
            localStorage.setItem('user', JSON.stringify(response));
            this.currentUserSubject.next(response);
          }
        }),
        catchError((error) => {
          console.error('Erro no registro:', error);
          console.error('Detalhes do erro:', error.error);
          throw error;
        })
      );
  }

  logout(): void {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    this.currentUserSubject.next(null);
    this.router.navigate(['/login']);
  }

  getRoleLabel(role: UserRole): string {
    const labels: Record<UserRole, string> = {
      [UserRole.ADOPTER]: 'Adotante',
      [UserRole.SHELTER]: 'Abrigo/ONG',
      [UserRole.PROTECTOR]: 'Protetor Independente',
      [UserRole.ADMIN]: 'Administrador'
    };
    return labels[role];
  }
}