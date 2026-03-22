import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { tap } from 'rxjs/operators';
import { Router } from '@angular/router';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private baseUrl = 'http://localhost:8080/api/auth';
  
  constructor(private http: HttpClient, private router: Router) {}

  login(credentials: any): Observable<any> {
    return this.http.post<{token: string}>(`${this.baseUrl}/login`, credentials)
      .pipe(
        tap(response => {
          localStorage.setItem('sentinel_token', response.token);
        })
      );
  }

  logout() {
    localStorage.removeItem('sentinel_token');
    this.router.navigate(['/login']);
  }

  getToken() {
    return localStorage.getItem('sentinel_token');
  }

  isLoggedIn() {
    return !!this.getToken();
  }
}
