import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { AdoptionService } from '../../../services/adoption.service';
import { AnimalService } from '../../../services/animal.service';
import { Animal } from '../../../models/animal.model';

@Component({
  selector: 'app-adoption-form',
  templateUrl: './adoption-form.component.html',
  styleUrls: ['./adoption-form.component.css']
})
export class AdoptionFormComponent implements OnInit {
  adoptionForm: FormGroup;
  animal: Animal | null = null;
  loading = false;
  error = '';

  constructor(
    private fb: FormBuilder,
    private adoptionService: AdoptionService,
    private animalService: AnimalService,
    private route: ActivatedRoute,
    private router: Router
  ) {
    this.adoptionForm = this.fb.group({
      // Informações básicas
      occupation: ['', [Validators.required, Validators.minLength(3), Validators.maxLength(100)]],
      age: ['', [Validators.required, Validators.min(18), Validators.max(120)]],
      
      // Moradia
      residenceType: ['APARTAMENTO', [Validators.required]],
      ownsResidence: [false, [Validators.required]],
      hasYard: [false, [Validators.required]],
      hasFence: [false, [Validators.required]],
      
      // Experiência com pets
      hasPetExperience: [false, [Validators.required]],
      petExperienceDetails: [''],
      hasOtherPets: [false, [Validators.required]],
      otherPetsDetails: [''],
      
      // Família
      householdSize: [1, [Validators.required, Validators.min(1), Validators.max(50)]],
      hasChildren: [false, [Validators.required]],
      childrenAges: [''],
      
      // Financeiro
      hasFinancialConditions: [false, [Validators.required]],
      
      // Adoção
      adoptionReason: ['', [Validators.required, Validators.minLength(50), Validators.maxLength(1000)]],
      carePlan: ['', [Validators.required, Validators.minLength(50), Validators.maxLength(1000)]],
      availableTimePerDay: [1, [Validators.required, Validators.min(1), Validators.max(24)]],
      
      // Viagens
      travelFrequently: [false, [Validators.required]],
      travelPlan: [''],
      
      // Concordâncias
      agreesWithHomeVisit: [false, [Validators.required]],
      agreesWithFollowUp: [false, [Validators.required]],
      agreesWithTerms: [false, [Validators.requiredTrue]],
      
      // Observações adicionais
      additionalNotes: ['']
    });

    // Validação condicional: se tem experiência, o campo de detalhes é obrigatório
    this.adoptionForm.get('hasPetExperience')?.valueChanges.subscribe(value => {
      const detailsControl = this.adoptionForm.get('petExperienceDetails');
      if (value) {
        detailsControl?.setValidators([Validators.required, Validators.minLength(20)]);
      } else {
        detailsControl?.clearValidators();
      }
      detailsControl?.updateValueAndValidity();
    });

    // Validação condicional: se tem outros pets, o campo de detalhes é obrigatório
    this.adoptionForm.get('hasOtherPets')?.valueChanges.subscribe(value => {
      const detailsControl = this.adoptionForm.get('otherPetsDetails');
      if (value) {
        detailsControl?.setValidators([Validators.required, Validators.minLength(20)]);
      } else {
        detailsControl?.clearValidators();
      }
      detailsControl?.updateValueAndValidity();
    });

    // Validação condicional: se tem filhos, o campo de idades é obrigatório
    this.adoptionForm.get('hasChildren')?.valueChanges.subscribe(value => {
      const agesControl = this.adoptionForm.get('childrenAges');
      if (value) {
        agesControl?.setValidators([Validators.required]);
      } else {
        agesControl?.clearValidators();
      }
      agesControl?.updateValueAndValidity();
    });

    // Validação condicional: se viaja frequentemente, o plano é obrigatório
    this.adoptionForm.get('travelFrequently')?.valueChanges.subscribe(value => {
      const planControl = this.adoptionForm.get('travelPlan');
      if (value) {
        planControl?.setValidators([Validators.required, Validators.minLength(20)]);
      } else {
        planControl?.clearValidators();
      }
      planControl?.updateValueAndValidity();
    });
  }

  ngOnInit(): void {
    const animalId = this.route.snapshot.paramMap.get('animalId');
    if (animalId) {
      this.loadAnimal(+animalId);
    }
  }

  loadAnimal(id: number): void {
    this.loading = true;
    this.animalService.getAnimalById(id).subscribe({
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

  onSubmit(): void {
    if (this.adoptionForm.invalid) {
      console.error('❌ Formulário inválido!');
      Object.keys(this.adoptionForm.controls).forEach(key => {
        const control = this.adoptionForm.get(key);
        if (control?.invalid) {
          console.error(`Campo ${key} inválido:`, control.errors);
        }
      });
      this.adoptionForm.markAllAsTouched();
      this.error = 'Por favor, preencha todos os campos obrigatórios';
      return;
    }

    if (!this.animal?.id) {
      this.error = 'Animal não encontrado';
      return;
    }

    this.loading = true;
    this.error = '';

    const applicationData = {
      animalId: this.animal.id,
      ...this.adoptionForm.value
    };

    console.log('📤 Enviando candidatura:', applicationData);

    this.adoptionService.createApplication(applicationData).subscribe({
      next: (response) => {
        console.log('✅ Candidatura criada com sucesso!', response);
        this.router.navigate(['/adoptions/my-applications']);
      },
      error: (error) => {
        console.error('❌ Erro ao enviar candidatura:', error);
        console.error('Detalhes:', error.error);
        
        this.loading = false;
        
        if (error.error?.errors) {
          const errorMessages = Object.entries(error.error.errors)
            .map(([field, msg]) => `• ${field}: ${msg}`)
            .join('\n');
          this.error = 'Erros de validação:\n' + errorMessages;
        } else {
          this.error = error.error?.message || 'Erro ao enviar candidatura. Tente novamente.';
        }
      }
    });
  }

  cancel(): void {
    this.router.navigate(['/animals', this.animal?.id]);
  }

  // Getters para facilitar acesso no template
  get f() {
    return this.adoptionForm.controls;
  }
}