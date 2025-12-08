import { Component } from '@angular/core';
import { Router } from '@angular/router';

@Component({
  selector: 'app-unauthorized',
  template: `
    <div class="container py-5">
      <div class="row justify-content-center">
        <div class="col-md-6 text-center">
          <i class="bi bi-shield-exclamation display-1 text-danger"></i>
          <h1 class="mt-4">Acesso Negado</h1>
          <p class="text-muted">
            Você não tem permissão para acessar esta página.
          </p>
          <button class="btn btn-primary mt-3" (click)="goHome()">
            <i class="bi bi-house me-2"></i>
            Voltar para Início
          </button>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .display-1 {
      font-size: 5rem;
    }
  `]
})
export class UnauthorizedComponent {
  constructor(private router: Router) {}

  goHome(): void {
    this.router.navigate(['/']);
  }
}
