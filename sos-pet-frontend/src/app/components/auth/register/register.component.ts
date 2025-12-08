import { Component } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../../services/auth.service';
import { UserRole } from '../../../models/user.model';

@Component({
  selector: 'app-register',
  templateUrl: './register.component.html',
  styleUrls: ['./register.component.css']
})
export class RegisterComponent {
  registerForm: FormGroup;
  loading = false;
  error = '';
  currentStep = 1;
  totalSteps = 3;

  roles = [
    { value: UserRole.ADOPTER, label: 'Adotante', icon: 'person-heart', description: 'Quero adotar um pet' },
    { value: UserRole.SHELTER, label: 'Abrigo/ONG', icon: 'house-heart', description: 'Represento um abrigo ou ONG' },
    { value: UserRole.PROTECTOR, label: 'Protetor', icon: 'shield-heart', description: 'Sou protetor independente' }
  ];

  constructor(
    private fb: FormBuilder,
    private authService: AuthService,
    private router: Router
  ) {
    this.registerForm = this.fb.group({
      // Dados Pessoais
      name: ['', [Validators.required, Validators.minLength(3)]],
      email: ['', [Validators.required, Validators.email]],
      password: ['', [Validators.required, Validators.minLength(6)]],
      confirmPassword: ['', Validators.required],
      phone: ['', Validators.required],
      cpfCnpj: ['', Validators.required],
      role: ['ADOPTER', Validators.required],
      
      // Endereço
      street: ['', Validators.required],
      number: ['', Validators.required],
      complement: [''],
      neighborhood: ['', Validators.required],
      city: ['', Validators.required],
      state: ['', Validators.required],
      zipCode: ['', Validators.required]
    }, { validators: this.passwordMatchValidator });
  }

  passwordMatchValidator(form: FormGroup) {
    const password = form.get('password');
    const confirmPassword = form.get('confirmPassword');
    
    if (password && confirmPassword && password.value !== confirmPassword.value) {
      confirmPassword.setErrors({ mismatch: true });
    }
    return null;
  }

  nextStep(): void {
    if (this.currentStep < this.totalSteps) {
      this.currentStep++;
    }
  }

  previousStep(): void {
    if (this.currentStep > 1) {
      this.currentStep--;
    }
  }

  onSubmit(): void {
    if (this.registerForm.invalid) {
      this.registerForm.markAllAsTouched();
      this.error = 'Por favor, preencha todos os campos obrigatórios corretamente.';
      return;
    }

    this.loading = true;
    this.error = '';

    const formValue = this.registerForm.value;

    // ESTRUTURA CORRETA para o backend Spring Boot
    const registerData = {
      name: formValue.name,
      email: formValue.email,
      password: formValue.password,
      phone: formValue.phone,
      cpfCnpj: formValue.cpfCnpj,
      role: formValue.role,
      address: {
        street: formValue.street,
        number: formValue.number,
        complement: formValue.complement || '',
        neighborhood: formValue.neighborhood,
        city: formValue.city,
        state: formValue.state,
        zipCode: formValue.zipCode
      }
    };

    console.log('Enviando dados de registro:', registerData); // Debug

    this.authService.register(registerData).subscribe({
      next: (response) => {
        console.log('Registro bem-sucedido:', response);
        this.router.navigate(['/animals']);
      },
      error: (error) => {
        console.error('Erro no registro:', error);
        
        // Tratamento de erros mais específico
        if (error.status === 400) {
          this.error = error.error?.message || 'Dados inválidos. Verifique os campos.';
        } else if (error.status === 409) {
          this.error = 'E-mail ou CPF/CNPJ já cadastrado.';
        } else if (error.status === 500) {
          this.error = 'Erro no servidor. Tente novamente mais tarde.';
        } else {
          this.error = 'Erro ao criar conta. Tente novamente.';
        }
        
        this.loading = false;
      }
    });
  }

  // Getters para validação
  get name() { return this.registerForm.get('name'); }
  get email() { return this.registerForm.get('email'); }
  get password() { return this.registerForm.get('password'); }
  get confirmPassword() { return this.registerForm.get('confirmPassword'); }
  get phone() { return this.registerForm.get('phone'); }
  get cpfCnpj() { return this.registerForm.get('cpfCnpj'); }
  get zipCode() { return this.registerForm.get('zipCode'); }
}