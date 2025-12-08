import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Report, ReportType, Urgency, ReportStatus } from '../models/report.model';

@Injectable({
  providedIn: 'root'
})
export class ReportService {
  private apiUrl = `${environment.apiUrl}/reports`;

  constructor(private http: HttpClient) {}

  // Criar denúncia (público ou autenticado)
  createReport(report: Report): Observable<Report> {
    return this.http.post<Report>(this.apiUrl, report);
  }

  // Listar denúncias abertas
  getOpenReports(): Observable<Report[]> {
    return this.http.get<Report[]>(`${this.apiUrl}/open`);
  }

  // Listar todas as denúncias (SHELTER/PROTECTOR/ADMIN)
  getAllReports(): Observable<Report[]> {
    return this.http.get<Report[]>(this.apiUrl);
  }

  // Obter denúncia por ID
  getReportById(id: number): Observable<Report> {
    return this.http.get<Report>(`${this.apiUrl}/${id}`);
  }

  // Listar minhas denúncias
  getMyReports(): Observable<Report[]> {
    return this.http.get<Report[]>(`${this.apiUrl}/my-reports`);
  }

  // Atualizar status (SHELTER/PROTECTOR/ADMIN)
  updateStatus(id: number, status: ReportStatus): Observable<Report> {
    return this.http.patch<Report>(`${this.apiUrl}/${id}/status`, { status });
  }

  // Upload de foto
  uploadPhoto(reportId: number, file: File): Observable<{ photoUrl: string }> {
    const formData = new FormData();
    formData.append('photo', file);
    return this.http.post<{ photoUrl: string }>(`${this.apiUrl}/${reportId}/photo`, formData);
  }

  // Helpers para labels
  getTypeLabel(type: ReportType): string {
    const labels: Record<ReportType, string> = {
      [ReportType.ABUSE]: 'Maus-Tratos',
      [ReportType.ABANDONMENT]: 'Abandono',
      [ReportType.LOST_ANIMAL]: 'Animal Perdido',
      [ReportType.FOUND_ANIMAL]: 'Animal Encontrado',
      [ReportType.OTHER]: 'Outro'
    };
    return labels[type];
  }

  getUrgencyLabel(urgency: Urgency): string {
    const labels: Record<Urgency, string> = {
      [Urgency.LOW]: 'Baixa',
      [Urgency.MEDIUM]: 'Média',
      [Urgency.HIGH]: 'Alta',
      [Urgency.CRITICAL]: 'Crítica'
    };
    return labels[urgency];
  }

  getUrgencyColor(urgency: Urgency): string {
    const colors: Record<Urgency, string> = {
      [Urgency.LOW]: 'info',
      [Urgency.MEDIUM]: 'warning',
      [Urgency.HIGH]: 'danger',
      [Urgency.CRITICAL]: 'dark'
    };
    return colors[urgency];
  }

  getStatusLabel(status: ReportStatus): string {
    const labels: Record<ReportStatus, string> = {
      [ReportStatus.OPEN]: 'Aberta',
      [ReportStatus.IN_PROGRESS]: 'Em Andamento',
      [ReportStatus.RESOLVED]: 'Resolvida',
      [ReportStatus.CLOSED]: 'Fechada'
    };
    return labels[status];
  }

  getStatusColor(status: ReportStatus): string {
    const colors: Record<ReportStatus, string> = {
      [ReportStatus.OPEN]: 'danger',
      [ReportStatus.IN_PROGRESS]: 'warning',
      [ReportStatus.RESOLVED]: 'success',
      [ReportStatus.CLOSED]: 'secondary'
    };
    return colors[status];
  }
}