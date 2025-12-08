import { Component, Input, Output, EventEmitter } from '@angular/core';
import { AdoptionApplication } from '../../../models/adoption-application.model';
import { AdoptionService } from '../../../services/adoption.service';

@Component({
  selector: 'app-application-card',
  template: `
    <div class="card application-card mb-3">
      <div class="card-body">
        <div class="d-flex justify-content-between align-items-start mb-3">
          <div>
            <h5 class="card-title mb-1">{{ application.animalName }}</h5>
            <p class="text-muted mb-0">
              <i class="bi bi-person me-1"></i>
              {{ application.applicantName }}
            </p>
          </div>
          <span 
            class="badge bg-{{adoptionService.getStatusColor(application.status)}}"
          >
            <i class="bi bi-{{adoptionService.getStatusIcon(application.status)}} me-1"></i>
            {{ adoptionService.getStatusLabel(application.status) }}
          </span>
        </div>

        <div class="application-info">
          <div class="info-row">
            <span class="label">Idade:</span>
            <span>{{ application.applicantAge }} anos</span>
          </div>
          <div class="info-row">
            <span class="label">Ocupação:</span>
            <span>{{ application.occupation }}</span>
          </div>
          <div class="info-row">
            <span class="label">Tempo disponível:</span>
            <span>{{ application.availableTime }}h por dia</span>
          </div>
        </div>

        <div class="mt-3">
          <button 
            class="btn btn-sm btn-primary"
            (click)="onView.emit(application)"
          >
            Ver Detalhes
          </button>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .application-card {
      transition: transform 0.2s;
      cursor: pointer;
    }
    .application-card:hover {
      transform: translateY(-2px);
      box-shadow: 0 4px 12px rgba(0,0,0,0.1);
    }
    .application-info {
      font-size: 0.9rem;
    }
    .info-row {
      display: flex;
      justify-content: space-between;
      padding: 0.5rem 0;
      border-bottom: 1px solid #f0f0f0;
    }
    .info-row:last-child {
      border-bottom: none;
    }
    .label {
      font-weight: 600;
      color: #666;
    }
  `]
})
export class ApplicationCardComponent {
  @Input() application!: AdoptionApplication;
  @Output() onView = new EventEmitter<AdoptionApplication>();

  constructor(public adoptionService: AdoptionService) {}
}