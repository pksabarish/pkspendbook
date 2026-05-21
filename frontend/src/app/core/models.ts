export interface UserProfile {
  id: number;
  email: string;
  name: string;
  pictureUrl: string;
  whatsappNumber: string | null;
}

export interface AuthResponse {
  token: string;
  user: UserProfile;
}

export interface Transaction {
  id: number;
  categoryName: string;
  amount: number;
  type: 'EXPENSE' | 'INVESTMENT';
  source: 'WEB' | 'WHATSAPP';
  transactionDate: string;
  note: string | null;
}

export interface ChartPoint {
  label: string;
  value: number;
}

export interface OverallSummary {
  todayExpense: number;
  monthExpense: number;
  monthInvestment: number;
  monthTotalExpense: number;
  transactionCountThisMonth: number;
}

export interface Report {
  dailySpending: ChartPoint[];
  monthlyByCategory: ChartPoint[];
  investments: ChartPoint[];
  summary: OverallSummary;
}
