import { useCallback, useEffect, useState } from 'react';
import { ChevronLeft, ChevronRight, LogOut } from 'lucide-react';
import { api, ApiClientError, getStoredToken, setStoredToken } from './api/client';
import { AuthForm } from './components/AuthForm';
import { BudgetsPanel } from './components/BudgetsPanel';
import { SummaryCards } from './components/SummaryCards';
import { TransactionsPanel } from './components/TransactionsPanel';
import type {
  Category,
  MonthlySummary,
  Transaction,
  TransactionPayload,
  TransactionType,
  User,
} from './types';
import { currentYearMonth, formatMonthLabel, shiftYearMonth } from './utils/format';

export function App() {
  const [user, setUser] = useState<User | null>(null);
  const [authChecking, setAuthChecking] = useState(true);

  const [month, setMonth] = useState<string>(() => currentYearMonth());
  const [categories, setCategories] = useState<Category[]>([]);
  const [summary, setSummary] = useState<MonthlySummary | null>(null);
  const [transactions, setTransactions] = useState<Transaction[]>([]);
  const [filterType, setFilterType] = useState<TransactionType | ''>('');
  const [filterCategoryId, setFilterCategoryId] = useState<number | ''>('');
  const [loadingData, setLoadingData] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const token = getStoredToken();
    if (!token) {
      setAuthChecking(false);
      return;
    }

    api
      .me()
      .then((me) => setUser(me))
      .catch(() => {
        setStoredToken(null);
        setUser(null);
      })
      .finally(() => setAuthChecking(false));
  }, []);

  const loadDashboard = useCallback(async () => {
    if (!user) return;
    setLoadingData(true);
    setError(null);
    try {
      const [cats, sum, txs] = await Promise.all([
        categories.length > 0 ? Promise.resolve(categories) : api.listCategories(),
        api.getSummary(month),
        api.listTransactions({ month, type: filterType, categoryId: filterCategoryId }),
      ]);
      if (categories.length === 0) {
        setCategories(cats);
      }
      setSummary(sum);
      setTransactions(txs);
    } catch (err) {
      if (err instanceof ApiClientError && err.status === 401) {
        setStoredToken(null);
        setUser(null);
        return;
      }
      setError(err instanceof Error ? err.message : 'Failed to load financial data');
    } finally {
      setLoadingData(false);
    }
  }, [user, month, filterType, filterCategoryId, categories]);

  useEffect(() => {
    loadDashboard();
  }, [loadDashboard]);

  function handleAuthSuccess(token: string, loggedInUser: User) {
    setStoredToken(token);
    setUser(loggedInUser);
  }

  function handleLogout() {
    setStoredToken(null);
    setUser(null);
    setSummary(null);
    setTransactions([]);
  }

  async function handleCreateTransaction(payload: TransactionPayload) {
    await api.createTransaction(payload);
    await loadDashboard();
  }

  async function handleUpdateTransaction(id: number, payload: TransactionPayload) {
    await api.updateTransaction(id, payload);
    await loadDashboard();
  }

  async function handleDeleteTransaction(id: number) {
    await api.deleteTransaction(id);
    await loadDashboard();
  }

  async function handleSaveBudget(categoryId: number, monthlyLimit: number) {
    await api.upsertBudget({ categoryId, monthlyLimit }, month);
    await loadDashboard();
  }

  async function handleDeleteBudget(id: number) {
    await api.deleteBudget(id);
    await loadDashboard();
  }

  if (authChecking) {
    return (
      <div className="min-h-screen flex items-center justify-center text-sm text-slate-500">
        Loading...
      </div>
    );
  }

  if (!user) {
    return <AuthForm onSuccess={handleAuthSuccess} />;
  }

  const expenseCategories = categories.filter((c) => c.type === 'EXPENSE');

  return (
    <div className="min-h-screen bg-slate-50">
      <header className="bg-white border-b border-slate-200">
        <div className="max-w-5xl mx-auto px-4 py-3.5 flex flex-wrap items-center justify-between gap-3">
          <div className="flex items-center gap-4">
            <h1 className="text-lg font-semibold text-slate-900">Personal Finance Tracker</h1>
            <div className="inline-flex items-center rounded-lg border border-slate-200 bg-slate-50 px-1 py-0.5">
              <button
                type="button"
                onClick={() => setMonth((m) => shiftYearMonth(m, -1))}
                className="p-1 text-slate-600 hover:text-slate-900 cursor-pointer"
                title="Previous month"
              >
                <ChevronLeft className="w-4 h-4" />
              </button>
              <span className="px-2.5 text-sm font-medium text-slate-800 min-w-32 text-center">
                {formatMonthLabel(month)}
              </span>
              <button
                type="button"
                onClick={() => setMonth((m) => shiftYearMonth(m, 1))}
                className="p-1 text-slate-600 hover:text-slate-900 cursor-pointer"
                title="Next month"
              >
                <ChevronRight className="w-4 h-4" />
              </button>
            </div>
          </div>

          <div className="flex items-center gap-3 text-sm">
            <span className="text-slate-600">{user.name}</span>
            <button
              type="button"
              onClick={handleLogout}
              className="inline-flex items-center gap-1.5 rounded-lg border border-slate-300 px-3 py-1.5 text-slate-700 hover:bg-slate-100 cursor-pointer"
            >
              <LogOut className="w-4 h-4" />
              Sign out
            </button>
          </div>
        </div>
      </header>

      <main className="max-w-5xl mx-auto px-4 py-6 space-y-6">
        {error && (
          <div className="rounded-lg bg-rose-50 border border-rose-200 px-4 py-2.5 text-sm text-rose-700">
            {error}
          </div>
        )}

        <SummaryCards
          totalIncome={summary?.totalIncome ?? 0}
          totalExpense={summary?.totalExpense ?? 0}
          netBalance={summary?.netBalance ?? 0}
        />

        <BudgetsPanel
          budgets={summary?.budgets ?? []}
          expenseCategories={expenseCategories}
          onSaveBudget={handleSaveBudget}
          onDeleteBudget={handleDeleteBudget}
        />

        <TransactionsPanel
          month={month}
          transactions={transactions}
          categories={categories}
          filterType={filterType}
          filterCategoryId={filterCategoryId}
          onFilterTypeChange={setFilterType}
          onFilterCategoryChange={setFilterCategoryId}
          onCreate={handleCreateTransaction}
          onUpdate={handleUpdateTransaction}
          onDelete={handleDeleteTransaction}
        />

        {loadingData && (
          <p className="text-xs text-slate-400 text-center">Refreshing...</p>
        )}
      </main>
    </div>
  );
}

export default App;
