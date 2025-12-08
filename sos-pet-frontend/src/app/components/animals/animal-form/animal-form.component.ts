// src/app/components/animals/animal-form/animal-form.component.ts - SEM UPLOAD

import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { AnimalService } from '../../../services/animal.service';
import { Animal, AnimalType, Size, Gender, AdoptionStatus } from '../../../models/animal.model';

@Component({
  selector: 'app-animal-form',
  templateUrl: './animal-form.component.html',
  styleUrls: ['./animal-form.component.css']
})
export class AnimalFormComponent implements OnInit {
  animalForm: FormGroup;
  isEditMode = false;
  animalId: number | null = null;
  loading = false;
  error = '';
  selectedFile: File | null = null;
  imagePreview: string | null = null;

  animalTypes = Object.values(AnimalType);
  sizes = Object.values(Size);
  genders = Object.values(Gender);

  constructor(
    private fb: FormBuilder,
    private animalService: AnimalService,
    private router: Router,
    private route: ActivatedRoute
  ) {
    this.animalForm = this.fb.group({
      name: ['', [Validators.required, Validators.minLength(2)]],
      type: ['DOG', Validators.required],
      breed: ['', [Validators.required, Validators.minLength(2)]],
      age: [1, [Validators.required, Validators.min(0), Validators.max(30)]],
      gender: ['MALE', Validators.required],
      size: ['MEDIUM', Validators.required],
      weight: [5, [Validators.required, Validators.min(0.1), Validators.max(200)]],
      color: ['', Validators.required],
      description: ['', [Validators.required, Validators.minLength(20)]],
      healthInfo: [''],
      rescueHistory: [''],
      location: ['', Validators.required]
    });
  }

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    
    if (this.router.url.includes('/animals/new')) {
      this.isEditMode = false;
      this.animalId = null;
      return;
    }
    
    if (id && id !== 'new') {
      const numericId = Number(id);
      
      if (!isNaN(numericId) && numericId > 0) {
        this.isEditMode = true;
        this.animalId = numericId;
        this.loadAnimal();
      } else {
        this.error = 'ID de animal inválido';
        this.router.navigate(['/animals']);
      }
    } else {
      this.isEditMode = false;
      this.animalId = null;
    }
  }

  loadAnimal(): void {
    if (!this.animalId || this.animalId <= 0) return;

    this.loading = true;
    this.error = '';

    this.animalService.getAnimalById(this.animalId).subscribe({
      next: (animal) => {
        this.animalForm.patchValue(animal);
        this.imagePreview = animal.photoUrl || null;
        this.loading = false;
      },
      error: (error) => {
        if (error.status === 403) {
          this.error = 'Você não tem permissão para editar este animal.';
        } else if (error.status === 404) {
          this.error = 'Animal não encontrado.';
        } else {
          this.error = 'Erro ao carregar animal.';
        }
        
        this.loading = false;
        
        if (error.status === 404 || error.status === 403) {
          setTimeout(() => this.router.navigate(['/my-animals']), 2000);
        }
      }
    });
  }

  onFileSelected(event: Event): void {
    const target = event.target as HTMLInputElement;
    const file = target.files?.[0];
    
    if (file) {
      if (!file.type.startsWith('image/')) {
        this.error = 'Por favor, selecione apenas imagens.';
        return;
      }

      if (file.size > 5 * 1024 * 1024) {
        this.error = 'A imagem deve ter no máximo 5MB.';
        return;
      }

      this.selectedFile = file;
      this.error = '';
      
      const reader = new FileReader();
      reader.onload = (e) => {
        this.imagePreview = e.target?.result as string;
      };
      reader.readAsDataURL(file);
    }
  }

  async onSubmit(): Promise<void> {
    if (this.animalForm.invalid) {
      this.animalForm.markAllAsTouched();
      this.error = 'Por favor, preencha todos os campos obrigatórios.';
      return;
    }

    this.loading = true;
    this.error = '';

    const formValue = this.animalForm.value;

    const animalData: any = {
      name: formValue.name,
      type: formValue.type,
      breed: formValue.breed,
      age: Number(formValue.age),
      gender: formValue.gender,
      size: formValue.size,
      weight: Number(formValue.weight),
      color: formValue.color,
      description: formValue.description,
      healthInfo: formValue.healthInfo || '',
      rescueHistory: formValue.rescueHistory || '',
      location: formValue.location,
      adoptionStatus: 'AVAILABLE'
    };

    console.log('JSON enviado:', JSON.stringify(animalData, null, 2));

    const saveAnimal$ = this.isEditMode && this.animalId
      ? this.animalService.updateAnimal(this.animalId, animalData)
      : this.animalService.createAnimal(animalData);

    saveAnimal$.subscribe({
      next: async (savedAnimal) => {
        console.log('✅ Animal salvo com sucesso!');
        
        // UPLOAD DE FOTO DESABILITADO TEMPORARIAMENTE
        // Descomente quando o backend estiver pronto
        /*
        if (this.selectedFile && savedAnimal.id) {
          try {
            await this.animalService.uploadPhoto(savedAnimal.id, this.selectedFile).toPromise();
            console.log('✅ Foto enviada com sucesso');
          } catch (error) {
            console.error('❌ Erro no upload da foto:', error);
            // Não bloqueia o fluxo
          }
        }
        */
        
        this.router.navigate(['/my-animals']);
      },
      error: (error) => {
        console.error('❌ Erro ao salvar animal:', error);
        
        if (error.error && error.error.errors) {
          const validationErrors = error.error.errors;
          const errorMessages = Object.keys(validationErrors).map(field => {
            return `${field}: ${validationErrors[field]}`;
          }).join('\n');
          
          this.error = `Erros de validação:\n${errorMessages}`;
        } else if (error.status === 403) {
          this.error = 'Você não tem permissão para realizar esta ação.';
        } else if (error.status === 401) {
          this.error = 'Sessão expirada. Faça login novamente.';
          setTimeout(() => this.router.navigate(['/login']), 2000);
        } else if (error.status === 400) {
          this.error = error.error?.message || 'Dados inválidos. Verifique os campos.';
        } else {
          this.error = 'Erro ao salvar animal. Tente novamente.';
        }
        
        this.loading = false;
      }
    });
  }

  cancel(): void {
    this.router.navigate(['/my-animals']);
  }

  get name() { return this.animalForm.get('name'); }
  get breed() { return this.animalForm.get('breed'); }
  get age() { return this.animalForm.get('age'); }
  get weight() { return this.animalForm.get('weight'); }
  get color() { return this.animalForm.get('color'); }
  get description() { return this.animalForm.get('description'); }
  get location() { return this.animalForm.get('location'); }
}