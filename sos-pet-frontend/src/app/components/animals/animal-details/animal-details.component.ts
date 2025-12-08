import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { Animal } from '../../../models/animal.model';
import { AnimalService } from '../../../services/animal.service';
import { AuthService } from '../../../services/auth.service';
import { UserRole } from '../../../models/user.model';

@Component({
  selector: 'app-animal-details',
  templateUrl: './animal-details.component.html',
  styleUrls: ['./animal-details.component.css']
})
export class AnimalDetailsComponent implements OnInit {
  animal: Animal | null = null;
  loading = false;  // ← Certifique-se de que existe
  error = '';
  showDeleteModal = false;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    public animalService: AnimalService,
    public authService: AuthService
  ) {}

  ngOnInit(): void {
    this.loadAnimal();
  }

  loadAnimal(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (!id) {
      this.router.navigate(['/animals']);
      return;
    }

    this.loading = true;
    this.animalService.getAnimalById(+id).subscribe({
      next: (animal) => {
        this.animal = animal;
        this.loading = false;
      },
      error: (error) => {
        this.error = 'Animal não encontrado';
        this.loading = false;
        console.error(error);
      }
    });
  }

  canEdit(): boolean {
    return this.authService.hasAnyRole([
      UserRole.SHELTER,
      UserRole.PROTECTOR,
      UserRole.ADMIN
    ]);
  }

  canAdopt(): boolean {
    return this.authService.hasRole(UserRole.ADOPTER);
  }

  editAnimal(): void {
    if (this.animal?.id) {
      this.router.navigate(['/animals/edit', this.animal.id]);
    }
  }

  confirmDelete(): void {
    this.showDeleteModal = true;
  }

  cancelDelete(): void {
    this.showDeleteModal = false;
  }

deleteAnimal(): void {
  if (!this.animal?.id) return;

  console.log('🗑️ Deletando animal ID:', this.animal.id);
  this.loading = true;
  
  this.animalService.deleteAnimal(this.animal.id).subscribe({
    next: () => {
      console.log('✅ DELETE bem-sucedido no backend');
      this.showDeleteModal = false;
      this.loading = false;
      
      console.log('➡️ Redirecionando para /my-animals');
      this.router.navigate(['/my-animals']);
    },
    error: (error) => {
      console.error('❌ Erro ao deletar:', error);
      this.loading = false;
      this.error = 'Erro ao deletar animal';
      this.showDeleteModal = false;
    }
  });
}

  applyForAdoption(): void {
    if (!this.authService.isAuthenticated()) {
      this.router.navigate(['/login']);
      return;
    }

    if (this.animal?.id) {
      this.router.navigate(['/adoptions/apply', this.animal.id]);
    }
  }

  goBack(): void {
    this.router.navigate(['/animals']);
  }

  contactWhatsApp(): void {
    if (this.animal?.userName) {
      const message = `Olá! Tenho interesse em adotar o(a) ${this.animal.name}.`;
      // Implementar lógica de contato via WhatsApp
      alert('Funcionalidade de contato será implementada');
    }
  }
}