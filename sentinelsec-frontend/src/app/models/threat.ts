export interface Signal {
  signalType: string;
  severity: string;
  description: string;
  timestamp: string;
}
export interface Threat {
  id?: number;
  ipAddress: string;
  riskScore: number;
  riskLevel: string;
  signals?:
    | Array<string | { signalType?: string; [key: string]: any }>
    | string;
  timestamp?: string;
}
