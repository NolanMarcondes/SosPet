export interface Report {
  id?: number;
  title: string;
  description: string;
  reportType: ReportType;
  incidentDate: Date;
  location: string;
  urgency: Urgency;
  contactName?: string;
  contactPhone?: string;
  contactEmail?: string;
  anonymous: boolean;
  status: ReportStatus;
  photoUrl?: string;
  userId?: number;
  createdAt?: Date;
  updatedAt?: Date;
}

export enum ReportType {
  ABUSE = 'ABUSE',
  ABANDONMENT = 'ABANDONMENT',
  LOST_ANIMAL = 'LOST_ANIMAL',
  FOUND_ANIMAL = 'FOUND_ANIMAL',
  OTHER = 'OTHER'
}

export enum Urgency {
  LOW = 'LOW',
  MEDIUM = 'MEDIUM',
  HIGH = 'HIGH',
  CRITICAL = 'CRITICAL'
}

export enum ReportStatus {
  OPEN = 'OPEN',
  IN_PROGRESS = 'IN_PROGRESS',
  RESOLVED = 'RESOLVED',
  CLOSED = 'CLOSED'
}