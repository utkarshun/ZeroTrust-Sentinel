import { Component, OnInit, OnDestroy } from '@angular/core';
import { finalize } from 'rxjs/operators';
import { ThreatService } from 'src/app/core/threat.service';
import { AuthService } from '../../core/auth.service';
import { Threat } from '../../models/threat';
import { webSocket, WebSocketSubject } from 'rxjs/webSocket';

@Component({
  selector: 'app-dashboard',
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.css'],
})
export class DashboardComponent implements OnInit, OnDestroy {
  threats: Threat[] = [];
  bannedIps: string[] = [];
  loading = false;
  errorMessage = '';
  private socket$!: WebSocketSubject<any>;

  constructor(private threatService: ThreatService, private authService: AuthService) {}

  ngOnInit(): void {
    this.loadThreats();
    this.loadBannedIps();
    this.socket$ = webSocket('ws://localhost:8080/ws');
    this.socket$.subscribe({
      next: (msg) => {
        if (msg && msg.type === 'NEW_THREAT') {
          this.loadThreats();
          this.loadBannedIps();
        }
      },
      error: (err) => console.log('WebSocket error:', err)
    });
  }

  ngOnDestroy(): void {
    if (this.socket$) {
      this.socket$.complete();
    }
  }

  logout() {
    this.authService.logout();
  }

  loadThreats() {
    this.threatService.getThreats().subscribe({
      next: (data) => {
        this.threats = this.normalizeThreats(data);
      },
      error: () => {
        this.errorMessage = 'Could not load threat history from backend.';
      },
    });
  }

  loadBannedIps() {
    this.threatService.getBannedIps().subscribe({
      next: (data) => {
        this.bannedIps = data;
      },
      error: () => {
        console.error('Could not load banned IPs from backend.');
      },
    });
  }

  analyze() {
    this.loading = true;
    this.errorMessage = '';
    this.threatService
      .analyzeLogs()
      .pipe(finalize(() => (this.loading = false)))
      .subscribe({
        next: () => {
          this.loadThreats();
          this.loadBannedIps();
        },
        error: () => {
          this.errorMessage = 'Analysis request failed. Check backend logs.';
        },
      });
  }

  private normalizeThreats(data: unknown): Threat[] {
    if (Array.isArray(data)) {
      return data as Threat[];
    }
    if (
      typeof data === 'object' &&
      data !== null &&
      Array.isArray((data as { content?: unknown[] }).content)
    ) {
      return (data as { content: Threat[] }).content;
    }
    return [];
  }

  getCount(level: string) {
    return this.threats.filter((t) => t.riskLevel === level).length;
  }
}
