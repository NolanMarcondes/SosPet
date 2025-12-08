import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { HttpClientModule, HTTP_INTERCEPTORS } from '@angular/common/http';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';

import { AppRoutingModule } from './app-routing.module';
import { AppComponent } from './app.component';

// Interceptors
import { AuthInterceptor } from './interceptors/auth.interceptor';

// Auth Components
import { LoginComponent } from './components/auth/login/login.component';
import { RegisterComponent } from './components/auth/register/register.component';

// Layout Components
import { NavbarComponent } from './components/layout/navbar/navbar.component';
import { FooterComponent } from './components/layout/footer/footer.component';

// Animal Components
import { AnimalListComponent } from './components/animals/animal-list/animal-list.component';
import { AnimalDetailsComponent } from './components/animals/animal-details/animal-details.component';
import { AnimalFormComponent } from './components/animals/animal-form/animal-form.component';
import { MyAnimalsComponent } from './components/animals/my-animals/my-animals.component';

// Adoption Components
import { AdoptionFormComponent } from './components/adoptions/adoption-form/adoption-form.component';
import { MyApplicationsComponent } from './components/adoptions/my-applications/my-applications.component';
import { ApplicationsManagementComponent } from './components/adoptions/applications-management/applications-management.component';
import { ApplicationCardComponent } from './components/adoptions/application-card/application-card.component';

// Report Components
import { ReportFormComponent } from './components/reports/report-form/report-form.component';
import { ReportListComponent } from './components/reports/report-list/report-list.component';

// Dashboard
import { DashboardComponent } from './components/dashboard/dashboard.component';

// Shared Components
import { UnauthorizedComponent } from './components/shared/unauthorized/unauthorized.component';
import { LoadingSpinnerComponent } from './components/shared/loading-spinner/loading-spinner.component';

@NgModule({
  declarations: [
    AppComponent,
    
    // Auth
    LoginComponent,
    RegisterComponent,
    
    // Layout
    NavbarComponent,
    FooterComponent,
    
    // Animals
    AnimalListComponent,
    AnimalDetailsComponent,
    AnimalFormComponent,
    MyAnimalsComponent,
    
    // Adoptions
    AdoptionFormComponent,
    MyApplicationsComponent,
    ApplicationsManagementComponent,
    ApplicationCardComponent,
    
    // Reports
    ReportFormComponent,
    ReportListComponent,
    
    // Dashboard
    DashboardComponent,
    
    // Shared
    UnauthorizedComponent,
    LoadingSpinnerComponent,
  ],
  imports: [
    BrowserModule,
    AppRoutingModule,
    HttpClientModule,
    FormsModule,
    ReactiveFormsModule
  ],
  providers: [
    {
      provide: HTTP_INTERCEPTORS,
      useClass: AuthInterceptor,
      multi: true
    }
  ],
  bootstrap: [AppComponent]
})
export class AppModule { }