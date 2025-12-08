import { Component } from '@angular/core';

@Component({
  selector: 'app-footer',
  template: `
    <footer class="bg-dark text-white py-4 mt-5">
      <div class="container">
        <div class="row">
          <div class="col-md-6">
            <h5><i class="bi bi-heart-fill text-danger me-2"></i>SosPet</h5>
            <p class="text-muted">
              Conectando pets a famílias amorosas desde 2024
            </p>
          </div>
          <div class="col-md-6 text-md-end">
            <p class="mb-0">
              <i class="bi bi-heart-fill text-danger"></i> 
              Feito com amor para os animais
            </p>
            <p class="text-muted mb-0">
              © 2024 SosPet. Todos os direitos reservados.
            </p>
          </div>
        </div>
      </div>
    </footer>
  `,
  styles: [`
    footer {
      margin-top: auto;
    }
  `]
})
export class FooterComponent {}