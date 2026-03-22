import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Threat } from '../models/threat';

@Injectable({
  providedIn: 'root',
})
export class ThreatService {
  private baseUrl = 'http://localhost:8080/api';

  constructor(private http: HttpClient) {}

  getThreats(): Observable<Threat[]> {
    return this.http.get<Threat[]>(`${this.baseUrl}/history`);
  }

  analyzeLogs(): Observable<any> {
    return this.http.get(`${this.baseUrl}/analyze`);
  }

  getBannedIps(): Observable<string[]> {
    return this.http.get<string[]>(`${this.baseUrl}/banned-ips`);
  }
}
