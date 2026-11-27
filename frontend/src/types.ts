export type TransactionType = 'INCOME' | 'EXPENSE';

export interface User {
  id: number;
  name: string;
  email: string;
}

export interface AuthResponse {
  token: string;
  user: User;
}

export interface Category {
  id: number;
  name: string;
  type: TransactionType;
}

export interface Transaction {
  id: number;
  type: TransactionType;
  categoryId: number;
  categoryName: string;
  amount: number;
  description: string;
  transactionDate: string;
  createdAt: string;
}

export interface TransactionPayload {
  type: TransactionType;
  categoryId: number;
  amount: number;
  description: string;
  transactionDate: string;
}

export interface Budget {
  id: number;
  categoryId: number;
  categoryName: string;
  monthlyLimit: number;
  spent: number;
  remaining: number;
  percentUsed: number;
  overBudget: boolean;
}

export interface CategoryBreakdown {
  categoryId: number;
  categoryName: string;
  type: TransactionType;
  totalAmount: number;
}

export interface MonthlySummary {
  month: string;
  totalIncome: number;
  totalExpense: number;
  netBalance: number;
  categoryBreakdown: CategoryBreakdown[];
  budgets: Budget[];
}
