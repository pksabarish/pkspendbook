import { Component, OnInit, inject, signal } from '@angular/core';
import { BaseChartDirective } from 'ng2-charts';
import { ChartConfiguration } from 'chart.js';
import { PkspendbookApiService } from '../../core/pkspendbook-api.service';
import { PkspendbookHeaderComponent } from '../../layout/pkspendbook-header/pkspendbook-header';
import { Report, Transaction } from '../../core/models';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'pkspendbook-dashboard',
  standalone: true,
  imports: [PkspendbookHeaderComponent, BaseChartDirective, FormsModule],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.scss',
})
export class DashboardPageComponent implements OnInit {
  private readonly api = inject(PkspendbookApiService);

  report = signal<Report | null>(null);
  transactions = signal<Transaction[]>([]);
  loading = signal(true);
  loadError = signal('');

  newCategory = 'Food';
  newAmount = 0;
  newType: 'EXPENSE' | 'INVESTMENT' = 'EXPENSE';

  dailyChart: ChartConfiguration<'line'>['data'] = { labels: [], datasets: [] };
  categoryChart: ChartConfiguration<'doughnut'>['data'] = { labels: [], datasets: [] };
  investmentChart: ChartConfiguration<'bar'>['data'] = { labels: [], datasets: [] };

  lineOptions: ChartConfiguration<'line'>['options'] = {
    responsive: true,
    plugins: { legend: { display: false } },
  };
  doughnutOptions: ChartConfiguration<'doughnut'>['options'] = { responsive: true };
  barOptions: ChartConfiguration<'bar'>['options'] = {
    responsive: true,
    plugins: { legend: { display: false } },
  };

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.loadError.set('');
    const now = new Date();
    const year = now.getFullYear();
    const month = now.getMonth() + 1;
    this.api.getMonthlyReport(year, month).subscribe({
      next: (report) => {
        this.report.set(report);
        this.buildCharts(report);
        this.loading.set(false);
      },
      error: (err) => {
        this.loadError.set(
          err?.error?.error || 'Could not load reports. Check backend is running on port 8080.',
        );
        const empty = this.emptyReport();
        this.report.set(empty);
        this.buildCharts(empty);
        this.loading.set(false);
      },
    });
    this.api.getTransactions().subscribe({
      next: (tx) => this.transactions.set(tx.slice(0, 10)),
      error: () => this.transactions.set([]),
    });
  }

  private emptyReport(): Report {
    const zero = {
      todayExpense: 0,
      monthExpense: 0,
      monthInvestment: 0,
      monthTotalExpense: 0,
      transactionCountThisMonth: 0,
    };
    return {
      dailySpending: [],
      monthlyByCategory: [],
      investments: [],
      summary: zero,
    };
  }

  addExpense(): void {
    if (!this.newAmount || this.newAmount <= 0) {
      return;
    }
    this.api
      .addTransaction({
        categoryName: this.newCategory,
        amount: this.newAmount,
        type: this.newType,
      })
      .subscribe({
        next: () => {
          this.newAmount = 0;
          this.load();
        },
      });
  }

  private buildCharts(report: Report): void {
    this.dailyChart = {
      labels: report.dailySpending.map((p) => p.label),
      datasets: [
        {
          data: report.dailySpending.map((p) => p.value),
          label: 'Daily expense',
          borderColor: '#38bdf8',
          backgroundColor: 'rgba(56, 189, 248, 0.2)',
          fill: true,
          tension: 0.3,
        },
      ],
    };
    this.categoryChart = {
      labels: report.monthlyByCategory.map((p) => p.label),
      datasets: [
        {
          data: report.monthlyByCategory.map((p) => p.value),
          backgroundColor: ['#f97316', '#0ea5e9', '#a855f7', '#22c55e', '#64748b', '#6366f1'],
        },
      ],
    };
    this.investmentChart = {
      labels: report.investments.map((p) => p.label),
      datasets: [
        {
          data: report.investments.map((p) => p.value),
          label: 'Investment',
          backgroundColor: '#6366f1',
        },
      ],
    };
  }
}
