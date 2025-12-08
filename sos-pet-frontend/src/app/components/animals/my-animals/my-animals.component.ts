import { Component, OnInit, OnDestroy } from '@angular/core';
import { Router } from '@angular/router';
import { Subscription } from 'rxjs';
import { AnimalService } from '../../../services/animal.service';
import { Animal } from '../../../models/animal.model';

@Component({
  selector: 'app-my-animals',
  templateUrl: './my-animals.component.html',
  styleUrls: ['./my-animals.component.css']
})
export class MyAnimalsComponent implements OnInit, OnDestroy {
  animals: Animal[] = [];
  loading = false;
  error = '';
  private refreshSubscription?: Subscription;

  constructor(
    public animalService: AnimalService,
    private router: Router
  ) {}

  ngOnInit(): void {
    console.log('🔵 MyAnimalsComponent inicializado');
    
    // Carrega animais na inicialização
    this.loadMyAnimals();

    // Inscreve-se para recarregar quando um animal for deletado
    this.refreshSubscription = this.animalService.refreshAnimals$.subscribe(() => {
      console.log('🔔 Recebeu sinal de refresh dos animais!');
      this.loadMyAnimals();
    });
  }

  ngOnDestroy(): void {
    console.log('🔴 MyAnimalsComponent destruído');
    if (this.refreshSubscription) {
      this.refreshSubscription.unsubscribe();
    }
  }

  loadMyAnimals(): void {
    console.log('📥 Carregando animais...');
    this.loading = true;
    this.error = '';
    
    this.animalService.getMyAnimals().subscribe({
      next: (animals) => {
        console.log('✅ Recebidos', animals.length, 'animais do backend');
        console.log('📋 Animais:', animals);
        this.animals = [...animals]; // Cria novo array para forçar detecção de mudança
        this.loading = false;
        
        // Log adicional para debug
        setTimeout(() => {
          console.log('🔍 Verificação após 100ms - animals.length:', this.animals.length);
        }, 100);
      },
      error: (error) => {
        console.error('❌ Erro:', error);
        this.error = 'Erro ao carregar animais';
        this.loading = false;
        this.animals = [];
      }
    });
  }

  viewDetails(animal: Animal): void {
    this.router.navigate(['/animals', animal.id]);
  }

  editAnimal(animal: Animal): void {
    this.router.navigate(['/animals/edit', animal.id]);
  }

  addNewAnimal(): void {
    this.router.navigate(['/animals/new']);
  }
}