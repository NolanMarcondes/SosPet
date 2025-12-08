import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { AdoptionService } from '../../../services/adoption.service';
import { AdoptionApplication } from '../../../models/adoption-application.model';

@Component({
  selector: 'app-my-applications',
  templateUrl: './my-applications.component.html',
  styleUrls: ['./my-applications.component.css']
})
export class MyApplicationsComponent implements OnInit {
  applications: AdoptionApplication[] = [];
  loading = false;
  error = '';

  constructor(
    public adoptionService: AdoptionService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadApplications();
  }

  loadApplications(): void {
    this.loading = true;
    this.adoptionService.getMyApplications().subscribe({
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

  viewAnimal(animalId: number): void {
    this.router.navigate(['/animals', animalId]);
  }

  cancelApplication(id: number): void {
    if (confirm('Deseja realmente cancelar esta candidatura?')) {
      this.adoptionService.cancelApplication(id).subscribe({
        next: () => {
          this.loadApplications();
        },
        error: (error) => {
          this.error = 'Erro ao cancelar candidatura';
          console.error(error);
        }
      });
    }
  }
}