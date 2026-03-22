import { Component, Input, OnInit } from '@angular/core';
import { Signal, Threat } from '../../models/threat';

@Component({
  selector: 'app-threat-table',
  templateUrl: './threat-table.component.html',
  styleUrls: ['./threat-table.component.css'],
})
export class ThreatTableComponent implements OnInit {
  @Input() threats: Threat[] = [];

  private readonly defaultSignal: Signal = {
    signalType: 'UNKNOWN',
    severity: 'LOW',
    description: 'No details available',
    timestamp: '',
  };

  getColor(level: string) {
    switch (level) {
      case 'LOW':
        return 'green';
      case 'MEDIUM':
        return 'orange';
      case 'HIGH':
        return 'red';
      case 'CRITICAL':
        return 'darkred';
      default:
        return 'black';
    }
  }

  formatSignals(
    signals?:
      | Array<string | { signalType?: string; [key: string]: any }>
      | string,
  ): string {
    if (!signals) {
      return 'N/A';
    }

    if (Array.isArray(signals)) {
      const labels = signals
        .map((signal) =>
          typeof signal === 'string' ? signal : signal?.signalType,
        )
        .filter((signalType: string | undefined) => !!signalType);
      return labels.length ? labels.join(', ') : 'N/A';
    }

    try {
      const parsed = JSON.parse(signals);
      if (Array.isArray(parsed)) {
        const labels = parsed
          .map((signal: any) =>
            typeof signal === 'string' ? signal : signal?.signalType,
          )
          .filter((signalType: string | undefined) => !!signalType);
        return labels.length ? labels.join(', ') : 'N/A';
      }
      return signals;
    } catch {
      return signals;
    }
  }

  getSignalObjects(signals?: Threat['signals']): Signal[] {
    if (!signals) {
      return [];
    }

    if (Array.isArray(signals)) {
      return signals
        .map((signal) => this.toSignal(signal))
        .filter((signal): signal is Signal => signal !== null);
    }

    try {
      const parsed: unknown = JSON.parse(signals);
      if (Array.isArray(parsed)) {
        return parsed
          .map((signal) => this.toSignal(signal))
          .filter((signal): signal is Signal => signal !== null);
      }
    } catch {
      return [
        {
          ...this.defaultSignal,
          description: signals,
        },
      ];
    }

    return [];
  }

  private toSignal(signal: unknown): Signal | null {
    if (typeof signal === 'string') {
      return {
        ...this.defaultSignal,
        description: signal,
      };
    }

    if (!this.isRecord(signal)) {
      return null;
    }

    const signalType =
      this.readString(signal.signalType) ?? this.defaultSignal.signalType;
    const severity =
      this.readString(signal.severity) ?? this.defaultSignal.severity;
    const description =
      this.readString(signal.description) ?? this.defaultSignal.description;
    const timestamp =
      this.readString(signal.timestamp) ?? this.defaultSignal.timestamp;

    return {
      signalType,
      severity,
      description,
      timestamp,
    };
  }

  private isRecord(value: unknown): value is Record<string, unknown> {
    return typeof value === 'object' && value !== null;
  }

  private readString(value: unknown): string | undefined {
    return typeof value === 'string' ? value : undefined;
  }

  constructor() {}

  ngOnInit(): void {}
}
