import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { AdoptionApplication, ApplicationStatus } from '../models/adoption-application.model';

@Injectable({
  providedIn: 'root'
})
export class AdoptionService {
  private apiUrl = `${environment.apiUrl}/adoption-applications`;

  constructor(private http: HttpClient) {}

  // Criar candidatura (ADOPTER)
  createApplication(application: AdoptionApplication): Observable<AdoptionApplication> {
    return this.http.post<AdoptionApplication>(this.apiUrl, application);
  }

  // Listar minhas candidaturas (ADOPTER)
  getMyApplications(): Observable<AdoptionApplication[]> {
    return this.http.get<AdoptionApplication[]>(`${this.apiUrl}/my-applications`);
  }

  // Listar candidaturas dos meus animais (SHELTER/PROTECTOR)
  getMyAnimalsApplications(): Observable<AdoptionApplication[]> {
    return this.http.get<AdoptionApplication[]>(`${this.apiUrl}/my-animals-applications`);
  }

  // Obter candidatura por ID
  getApplicationById(id: number): Observable<AdoptionApplication> {
    return this.http.get<AdoptionApplication>(`${this.apiUrl}/${id}`);
  }

  // Avaliar candidatura (SHELTER/PROTECTOR/ADMIN)
  evaluateApplication(id: number, status: ApplicationStatus, comments?: string): Observable<AdoptionApplication> {
    return this.http.put<AdoptionApplication>(`${this.apiUrl}/${id}/evaluate`, {
      status,
      evaluatorComments: comments
    });
  }

  // Cancelar candidatura (ADOPTER)
  cancelApplication(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  // Helper para labels de status
  getStatusLabel(status: ApplicationStatus): string {
    const labels: Record<ApplicationStatus, string> = {
      [ApplicationStatus.PENDING]: 'Pendente',
      [ApplicationStatus.UNDER_REVIEW]: 'Em Análise',
      [ApplicationStatus.APPROVED]: 'Aprovada',
      [ApplicationStatus.REJECTED]: 'Recusada',
      [ApplicationStatus.CANCELLED]: 'Cancelada'
    };
    return labels[status];
  }

  getStatusColor(status: ApplicationStatus): string {
    const colors: Record<ApplicationStatus, string> = {
      [ApplicationStatus.PENDING]: 'secondary',
      [ApplicationStatus.UNDER_REVIEW]: 'info',
      [ApplicationStatus.APPROVED]: 'success',
      [ApplicationStatus.REJECTED]: 'danger',
      [ApplicationStatus.CANCELLED]: 'dark'
    };
    return colors[status];
  }

  getStatusIcon(status: ApplicationStatus): string {
    const icons: Record<ApplicationStatus, string> = {
      [ApplicationStatus.PENDING]: 'clock',
      [ApplicationStatus.UNDER_REVIEW]: 'hourglass-split',
      [ApplicationStatus.APPROVED]: 'check-circle',
      [ApplicationStatus.REJECTED]: 'x-circle',
      [ApplicationStatus.CANCELLED]: 'slash-circle'
    };
    return icons[status];
  }
}