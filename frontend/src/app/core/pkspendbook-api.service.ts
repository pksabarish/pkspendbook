import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../environments/environment';
import { AuthService } from './auth.service';
import { Report, Transaction, UserProfile } from './models';

@Injectable({ providedIn: 'root' })
export class PkspendbookApiService {
  private readonly base = environment.apiBaseUrl;

  constructor(
    private readonly http: HttpClient,
    private readonly auth: AuthService,
  ) {}

  getTransactions() {
    return this.http.get<Transaction[]>(`${this.base}/api/pkspendbook/transactions`, {
      headers: this.auth.getAuthHeader(),
    });
  }

  addTransaction(body: {
    categoryName: string;
    amount: number;
    type?: 'EXPENSE' | 'INVESTMENT';
    transactionDate?: string;
    note?: string;
  }) {
    return this.http.post<Transaction>(`${this.base}/api/pkspendbook/transactions`, body, {
      headers: this.auth.getAuthHeader(),
    });
  }

  getMonthlyReport(year: number, month: number) {
    return this.http.get<Report>(
      `${this.base}/api/pkspendbook/reports/monthly?year=${year}&month=${month}`,
      { headers: this.auth.getAuthHeader() },
    );
  }

  linkWhatsapp(whatsappNumber: string) {
    return this.http.post<UserProfile>(
      `${this.base}/api/pkspendbook/users/me/link-whatsapp`,
      { whatsappNumber },
      { headers: this.auth.getAuthHeader() },
    );
  }
}
