import { useState, type FormEvent } from 'react';
import { Trash2 } from 'lucide-react';
import type { Budget, Category } from '../types';
import { formatCurrency } from '../utils/format';

interface BudgetsPanelProps {
  budgets: Budget[];
  expenseCategories: Category[];
  onSaveBudget: (categoryId: number, monthlyLimit: number) => Promise<void>;
  onDeleteBudget: (id: number) => Promise<void>;
}

export function BudgetsPanel({
  budgets,
  expenseCategories,
  onSaveBudget,
  onDeleteBudget,
}: BudgetsPanelProps) {
  const [categoryId, setCategoryId] = useState<string>(
    expenseCategories[0] ? String(expenseCategories[0].id) : ''
  );
  const [monthlyLimit, setMonthlyLimit] = useState('');
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const selectedCategoryId = categoryId || (expenseCategories[0] ? String(expenseCategories[0].id) : '');

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    const limit = Number(monthlyLimit);
    if (!selectedCategoryId || Number.isNaN(limit) || limit <= 0) {
      setError('Enter a valid positive budget limit.');
      return;
    }

    setError(null);
    setSaving(true);
    try {
      await onSaveBudget(Number(selectedCategoryId), limit);
      setMonthlyLimit('');
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to save budget');
    } finally {
      setSaving(false);
    }
  }

  return (
    <section className="bg-white border border-slate-200 rounded-xl p-5">
      <div className="flex items-center justify-between mb-4">
        <div>
          <h2 className="text-base font-semibold text-slate-900">Category Budgets</h2>
          <p className="text-xs text-slate-500">Monthly spending limits and remaining amounts</p>
        </div>
      </div>

      <form onSubmit={handleSubmit} className="flex flex-wrap gap-2 mb-5">
        <select
          value={selectedCategoryId}
          onChange={(e) => setCategoryId(e.target.value)}
          className="rounded-lg border border-slate-300 px-3 py-1.5 text-sm bg-white focus:outline-none focus:ring-2 focus:ring-slate-900"
        >
          {expenseCategories.map((cat) => (
            <option key={cat.id} value={cat.id}>
              {cat.name}
            </option>
          ))}
        </select>

        <input
          type="number"
          step="0.01"
          min="0.01"
          required
          value={monthlyLimit}
          onChange={(e) => setMonthlyLimit(e.target.value)}
          placeholder="Monthly limit ($)"
          className="w-40 rounded-lg border border-slate-300 px-3 py-1.5 text-sm focus:outline-none focus:ring-2 focus:ring-slate-900"
        />

        <button
          type="submit"
          disabled={saving || expenseCategories.length === 0}
          className="rounded-lg bg-slate-900 text-white px-4 py-1.5 text-sm font-medium hover:bg-slate-800 disabled:opacity-50 cursor-pointer"
        >
          {saving ? 'Saving...' : 'Set Budget'}
        </button>
      </form>

      {error && (
        <p className="mb-3 text-xs text-rose-600">{error}</p>
      )}

      {budgets.length === 0 ? (
        <p className="text-sm text-slate-500 py-4 text-center border border-dashed border-slate-200 rounded-lg">
          No budgets set yet. Choose a category above to set a monthly limit.
        </p>
      ) : (
        <div className="space-y-4">
          {budgets.map((budget) => {
            const clampedPercent = Math.min(100, Math.max(0, budget.percentUsed));
            const barColor = budget.overBudget
              ? 'bg-rose-500'
              : budget.percentUsed >= 80
                ? 'bg-amber-500'
                : 'bg-slate-900';

            return (
              <div key={budget.id} className="space-y-1.5">
                <div className="flex items-center justify-between text-sm">
                  <div className="font-medium text-slate-800">{budget.categoryName}</div>
                  <div className="flex items-center gap-3">
                    <span className="text-slate-600">
                      {formatCurrency(budget.spent)} / {formatCurrency(budget.monthlyLimit)}
                    </span>
                    <span
                      className={`text-xs font-medium ${
                        budget.overBudget ? 'text-rose-600' : 'text-emerald-600'
                      }`}
                    >
                      {budget.overBudget
                        ? `Over by ${formatCurrency(Math.abs(budget.remaining))}`
                        : `${formatCurrency(budget.remaining)} left`}
                    </span>
                    <button
                      type="button"
                      onClick={() => onDeleteBudget(budget.id)}
                      title="Remove budget"
                      className="text-slate-400 hover:text-rose-600 cursor-pointer"
                    >
                      <Trash2 className="w-4 h-4" />
                    </button>
                  </div>
                </div>
                <div className="h-2 w-full rounded-full bg-slate-100 overflow-hidden">
                  <div
                    className={`h-full rounded-full transition-all ${barColor}`}
                    style={{ width: `${clampedPercent}%` }}
                  />
                </div>
              </div>
            );
          })}
        </div>
      )}
    </section>
  );
}
