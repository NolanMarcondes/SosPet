
import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { AnimalService, AnimalFilter } from '../../../services/animal.service';
import { Animal, AnimalType, Size, AdoptionStatus } from '../../../models/animal.model';
import { AuthService } from '../../../services/auth.service';
import { UserRole } from '../../../models/user.model';

@Component({
  selector: 'app-animal-list',
  templateUrl: './animal-list.component.html',
  styleUrls: ['./animal-list.component.css']
})
export class AnimalListComponent implements OnInit {
  animals: Animal[] = [];
  filteredAnimals: Animal[] = [];
  loading = false;
  error = '';
  
  filter: AnimalFilter = {
    searchTerm: '',
    type: undefined,
    size: undefined,
    status: AdoptionStatus.AVAILABLE
  };

  showFilters = false;
  
  // Enums para template
  animalTypes = Object.values(AnimalType);
  sizes = Object.values(Size);
  statuses = Object.values(AdoptionStatus);

  constructor(
    public animalService: AnimalService,
    public authService: AuthService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadAnimals();
  }

  loadAnimals(): void {
    this.loading = true;
    this.error = '';

    this.animalService.getAvailableAnimals().subscribe({
      next: (animals) => {
        this.animals = animals;
        this.filteredAnimals = animals;
        this.applyFilters();
        this.loading = false;
      },
      error: (error) => {
        this.error = 'Erro ao carregar animais';
        this.loading = false;
        console.error(error);
      }
    });
  }

  applyFilters(): void {
    this.filteredAnimals = this.animals.filter(animal => {
      const matchesSearch = !this.filter.searchTerm || 
        animal.name.toLowerCase().includes(this.filter.searchTerm.toLowerCase()) ||
        animal.breed.toLowerCase().includes(this.filter.searchTerm.toLowerCase());
      
      const matchesType = !this.filter.type || animal.type === this.filter.type;
      const matchesSize = !this.filter.size || animal.size === this.filter.size;
      const matchesStatus = !this.filter.status || animal.adoptionStatus === this.filter.status;

      return matchesSearch && matchesType && matchesSize && matchesStatus;
    });
  }

  onSearchChange(term: string): void {
    this.filter.searchTerm = term;
    this.applyFilters();
  }

  clearFilters(): void {
    this.filter = {
      searchTerm: '',
      type: undefined,
      size: undefined,
      status: AdoptionStatus.AVAILABLE
    };
    this.applyFilters();
  }

  viewDetails(animal: Animal): void {
    this.router.navigate(['/animals', animal.id]);
  }

  canManageAnimals(): boolean {
    return this.authService.hasAnyRole([
      UserRole.SHELTER,
      UserRole.PROTECTOR,
      UserRole.ADMIN
    ]);
  }

  navigateToAddAnimal(): void {
    if (!this.authService.isAuthenticated()) {
      this.router.navigate(['/login']);
      return;
    }
    this.router.navigate(['/animals/new']);
  }
}