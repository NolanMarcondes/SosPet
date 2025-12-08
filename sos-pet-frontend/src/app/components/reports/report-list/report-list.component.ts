import { Component, OnInit } from '@angular/core';
import { ReportService } from '../../../services/report.service';
import { Report, ReportStatus } from '../../../models/report.model';

@Component({
  selector: 'app-report-list',
  templateUrl: './report-list.component.html',
  styleUrls: ['./report-list.component.css']
})
export class ReportListComponent implements OnInit {
  reports: Report[] = [];
  loading = false;
  error = '';
  selectedReport: Report | null = null;

  constructor(public reportService: ReportService) {}

  ngOnInit(): void {
    this.loadReports();
  }

  loadReports(): void {
    this.loading = true;
    this.reportService.getAllReports().subscribe({
      next: (reports: Report[]) => {
        this.reports = reports;
        this.loading = false;
      },
      error: (error: any) => {
        this.error = 'Erro ao carregar denúncias';
        this.loading = false;
        console.error(error);
      }
    });
  }

  viewReport(report: Report): void {
    this.selectedReport = report;
  }

  closeModal(): void {
    this.selectedReport = null;
  }

  updateStatus(reportId: number, status: ReportStatus): void {
    this.reportService.updateStatus(reportId, status).subscribe({
      next: () => {
        this.loadReports();
        this.closeModal();
      },
      error: (error: any) => {
        this.error = 'Erro ao atualizar status';
        console.error(error);
      }
    });
  }
}