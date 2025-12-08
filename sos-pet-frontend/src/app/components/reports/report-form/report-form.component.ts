import { Component } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { ReportService } from '../../../services/report.service';
import { AuthService } from '../../../services/auth.service';
import { ReportType, Urgency } from '../../../models/report.model';

@Component({
  selector: 'app-report-form',
  templateUrl: './report-form.component.html',
  styleUrls: ['./report-form.component.css']
})
export class ReportFormComponent {
  reportForm: FormGroup;
  loading = false;
  error = '';
  success = false;

  reportTypes = Object.values(ReportType);
  urgencies = Object.values(Urgency);

  constructor(
    private fb: FormBuilder,
    public reportService: ReportService,
    public authService: AuthService,
    private router: Router
  ) {
    this.reportForm = this.fb.group({
      title: ['', [Validators.required, Validators.minLength(5)]],
      description: ['', [Validators.required, Validators.minLength(20)]],
      reportType: [ReportType.ABUSE, Validators.required],
      incidentDate: ['', Validators.required],
      location: ['', Validators.required],
      urgency: [Urgency.MEDIUM, Validators.required],
      contactName: [''],
      contactPhone: [''],
      contactEmail: ['', Validators.email],
      anonymous: [false]
    });
  }

  onAnonymousChange(value: boolean): void {
    if (value) {
      this.reportForm.patchValue({
        contactName: '',
        contactPhone: '',
        contactEmail: ''
      });
    }
  }

  onSubmit(): void {
    if (this.reportForm.invalid) {
      this.reportForm.markAllAsTouched();
      return;
    }

    this.loading = true;
    this.error = '';

    const report = {
      ...this.reportForm.value,
      incidentDate: new Date(this.reportForm.value.incidentDate)
    };

    this.reportService.createReport(report).subscribe({
      next: () => {
        this.success = true;
        this.reportForm.reset();
        setTimeout(() => {
          this.router.navigate(['/animals']);
        }, 3000);
      },
      error: (error) => {
        this.error = 'Erro ao enviar denúncia';
        this.loading = false;
        console.error(error);
      }
    });
  }

  cancel(): void {
    this.router.navigate(['/animals']);
  }
}