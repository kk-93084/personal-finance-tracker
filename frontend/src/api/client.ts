import type {
  AuthResponse,
  Budget,
  Category,
  MonthlySummary,
  Transaction,
  TransactionPayload,
  TransactionType,
  User,
} from '../types';

const API_BASE = import.meta.env.VITE_API_BASE_URL ?? '';
const TOKEN_KEY = 'pft_token';

export function getStoredToken(): string | null {
  return localStorage.getItem(TOKEN_KEY);
}

export function setStoredToken(token: string | null): void {
  if (token) {
    localStorage.setItem(TOKEN_KEY, token);
  } else {
    localStorage.removeItem(TOKEN_KEY);
  }
}

export class ApiClientError extends Error {
  status: number;
  fieldErrors?: Record<string, string>;

  constructor(message: string, status: number, fieldErrors?: Record<string, string>) {
    super(message);
    this.status = status;
    this.fieldErrors = fieldErrors;
  }
}

async function request<T>(path: string, options: RequestInit = {}): Promise<T> {
  const token = getStoredToken();
  const headers = new Headers(options.headers);
  if (options.body && !headers.has('Content-Type')) {
    headers.set('Content-Type', 'application/json');
  }
  if (token) {
    headers.set('Authorization', `Bearer ${token}`);
  }

  const response = await fetch(`${API_BASE}${path}`, {
    ...options,
    headers,
  });

  if (response.status === 204) {
    return undefined as T;
  }

  const data = await response.json().catch(() => ({}));
  if (!response.ok) {
    throw new ApiClientError(
      data.message || `Request failed (${response.status})`,
      response.status,
      data.fieldErrors
    );
  }

  return data as T;
}

export const api = {
  register(payload: { name: string; email: string; password: string }): Promise<AuthResponse> {
    return request('/api/auth/register', {
      method: 'POST',
      body: JSON.stringify(payload),
    });
  },

  login(payload: { email: string; password: string }): Promise<AuthResponse> {
    return request('/api/auth/login', {
      method: 'POST',
      body: JSON.stringify(payload),
    });
  },

  me(): Promise<User> {
    return request('/api/auth/me');
  },

  listCategories(type?: TransactionType): Promise<Category[]> {
    const query = type ? `?type=${type}` : '';
    return request(`/api/categories${query}`);
  },

  getSummary(month: string): Promise<MonthlySummary> {
    return request(`/api/summary?month=${encodeURIComponent(month)}`);
  },

  listTransactions(params: {
    month: string;
    type?: TransactionType | '';
    categoryId?: number | '';
  }): Promise<Transaction[]> {
    const qs = new URLSearchParams({ month: params.month });
    if (params.type) qs.set('type', params.type);
    if (params.categoryId) qs.set('categoryId', String(params.categoryId));
    return request(`/api/transactions?${qs.toString()}`);
  },

  createTransaction(payload: TransactionPayload): Promise<Transaction> {
    return request('/api/transactions', {
      method: 'POST',
      body: JSON.stringify(payload),
    });
  },

  updateTransaction(id: number, payload: TransactionPayload): Promise<Transaction> {
    return request(`/api/transactions/${id}`, {
      method: 'PUT',
      body: JSON.stringify(payload),
    });
  },

  deleteTransaction(id: number): Promise<void> {
    return request(`/api/transactions/${id}`, { method: 'DELETE' });
  },

  upsertBudget(payload: { categoryId: number; monthlyLimit: number }, month: string): Promise<Budget> {
    return request(`/api/budgets?month=${encodeURIComponent(month)}`, {
      method: 'PUT',
      body: JSON.stringify(payload),
    });
  },

  deleteBudget(id: number): Promise<void> {
    return request(`/api/budgets/${id}`, { method: 'DELETE' });
  },
};
