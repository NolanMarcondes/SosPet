import { Component, OnInit } from '@angular/core';
import { AdoptionService } from '../../../services/adoption.service';
import { AdoptionApplication, ApplicationStatus } from '../../../models/adoption-application.model';

@Component({
  selector: 'app-applications-management',
  templateUrl: './applications-management.component.html',
  styleUrls: ['./applications-management.component.css']
})
export class ApplicationsManagementComponent implements OnInit {
  applications: AdoptionApplication[] = [];
  loading = false;
  error = '';
  selectedApplication: AdoptionApplication | null = null;
  evaluationComments = '';

  constructor(public adoptionService: AdoptionService) {}

  ngOnInit(): void {
    this.loadApplications();
  }

  loadApplications(): void {
    this.loading = true;
    this.adoptionService.getMyAnimalsApplications().subscribe({
      next: (applications) => {
        this.applications = applications;
        this.loading = false;
      },
      error: (error) => {
        this.error = 'Erro ao carregar candidaturas';
        this.loading = false;
        console.error(error);
      }
    });
  }

  viewApplication(application: AdoptionApplication): void {
    this.selectedApplication = application;
    this.evaluationComments = application.evaluatorComments || '';
  }

  closeModal(): void {
    this.selectedApplication = null;
    this.evaluationComments = '';
  }

evaluateApplication(status: string): void {
  if (!this.selectedApplication?.id) return;

  console.log('📝 Avaliando candidatura:', this.selectedApplication.id, 'Status:', status);

  this.adoptionService.evaluateApplication(
    this.selectedApplication.id,
    status as ApplicationStatus,
    this.evaluationComments
  ).subscribe({
    next: (response) => {
      console.log('✅ Candidatura avaliada com sucesso!', response);
      this.closeModal();
      this.loadApplications();
    },
    error: (error) => {
      console.error('❌ Erro ao avaliar candidatura:', error);
      this.error = 'Erro ao avaliar candidatura: ' + (error.error?.message || error.message);
    }
  });
}
}