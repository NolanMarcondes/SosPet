// src/app/app-routing.module.ts - ORDEM CRÍTICA DAS ROTAS

import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { AuthGuard } from './guards/auth.guard';
import { UserRole } from './models/user.model';

// Auth Components
import { LoginComponent } from './components/auth/login/login.component';
import { RegisterComponent } from './components/auth/register/register.component';

// Animal Components
import { AnimalListComponent } from './components/animals/animal-list/animal-list.component';
import { AnimalDetailsComponent } from './components/animals/animal-details/animal-details.component';
import { AnimalFormComponent } from './components/animals/animal-form/animal-form.component';
import { MyAnimalsComponent } from './components/animals/my-animals/my-animals.component';

// Adoption Components
import { AdoptionFormComponent } from './components/adoptions/adoption-form/adoption-form.component';
import { MyApplicationsComponent } from './components/adoptions/my-applications/my-applications.component';
import { ApplicationsManagementComponent } from './components/adoptions/applications-management/applications-management.component';

// Report Components
import { ReportFormComponent } from './components/reports/report-form/report-form.component';
import { ReportListComponent } from './components/reports/report-list/report-list.component';

// Other Components
import { DashboardComponent } from './components/dashboard/dashboard.component';
import { UnauthorizedComponent } from './components/shared/unauthorized/unauthorized.component';

const routes: Routes = [
  // Redirect root
  { path: '', redirectTo: '/animals', pathMatch: 'full' },
  
  // Auth routes (public)
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },
  { path: 'unauthorized', component: UnauthorizedComponent },
  
  // Dashboard (protected)
  {
    path: 'dashboard',
    component: DashboardComponent,
    canActivate: [AuthGuard]
  },
  
  // ============================================
  // ANIMAL ROUTES - ORDEM CRÍTICA!
  // Rotas específicas DEVEM vir ANTES das genéricas
  // ============================================
  
  // 1. Public animal list
  { 
    path: 'animals', 
    component: AnimalListComponent 
  },
  
  // 2. NEW animal (MUST come before :id)
  {
    path: 'animals/new',
    component: AnimalFormComponent,
    canActivate: [AuthGuard],
    data: { roles: [UserRole.SHELTER, UserRole.PROTECTOR, UserRole.ADMIN] }
  },
  
  // 3. EDIT animal (MUST come before :id)
  {
    path: 'animals/edit/:id',
    component: AnimalFormComponent,
    canActivate: [AuthGuard],
    data: { roles: [UserRole.SHELTER, UserRole.PROTECTOR, UserRole.ADMIN] }
  },
  
  // 4. My animals list - FORÇAR RELOAD QUANDO NAVEGAR
  {
    path: 'my-animals',
    component: MyAnimalsComponent,
    canActivate: [AuthGuard],
    data: { roles: [UserRole.SHELTER, UserRole.PROTECTOR, UserRole.ADMIN] },
    runGuardsAndResolvers: 'always' // ← ADICIONE ISSO
  },
  
  // 5. Animal details by ID (MUST be LAST for animals)
  { 
    path: 'animals/:id', 
    component: AnimalDetailsComponent 
  },
  
  // ============================================
  // ADOPTION ROUTES
  // ============================================
  
  // Adopter routes
  {
    path: 'adoptions/apply/:animalId',
    component: AdoptionFormComponent,
    canActivate: [AuthGuard],
    data: { roles: [UserRole.ADOPTER] }
  },
  {
    path: 'adoptions/my-applications',
    component: MyApplicationsComponent,
    canActivate: [AuthGuard],
    data: { roles: [UserRole.ADOPTER] }
  },
  
  // Shelter/Protector routes
  {
    path: 'adoptions/manage',
    component: ApplicationsManagementComponent,
    canActivate: [AuthGuard],
    data: { roles: [UserRole.SHELTER, UserRole.PROTECTOR, UserRole.ADMIN] }
  },
  
  // ============================================
  // REPORT ROUTES
  // ============================================
  
  {
    path: 'reports/new',
    component: ReportFormComponent
  },
  {
    path: 'reports',
    component: ReportListComponent,
    canActivate: [AuthGuard],
    data: { roles: [UserRole.SHELTER, UserRole.PROTECTOR, UserRole.ADMIN] }
  },
  
  // Wildcard (MUST be last)
  { path: '**', redirectTo: '/animals' }
];

@NgModule({
  imports: [RouterModule.forRoot(routes, {
    onSameUrlNavigation: 'reload' // ← ADICIONE ISSO TAMBÉM
  })],
  exports: [RouterModule]
})
export class AppRoutingModule { }