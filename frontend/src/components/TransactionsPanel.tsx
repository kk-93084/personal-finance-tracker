import { useState, type FormEvent } from 'react';
import { Pencil, Plus, Trash2, X } from 'lucide-react';
import type { Category, Transaction, TransactionPayload, TransactionType } from '../types';
import { defaultDateForMonth, formatCurrency } from '../utils/format';

interface TransactionsPanelProps {
  month: string;
  transactions: Transaction[];
  categories: Category[];
  filterType: TransactionType | '';
  filterCategoryId: number | '';
  onFilterTypeChange: (value: TransactionType | '') => void;
  onFilterCategoryChange: (value: number | '') => void;
  onCreate: (payload: TransactionPayload) => Promise<void>;
  onUpdate: (id: number, payload: TransactionPayload) => Promise<void>;
  onDelete: (id: number) => Promise<void>;
}

export function TransactionsPanel({
  month,
  transactions,
  categories,
  filterType,
  filterCategoryId,
  onFilterTypeChange,
  onFilterCategoryChange,
  onCreate,
  onUpdate,
  onDelete,
}: TransactionsPanelProps) {
  const [formOpen, setFormOpen] = useState(false);
  const [editingTx, setEditingTx] = useState<Transaction | null>(null);

  const [type, setType] = useState<TransactionType>('EXPENSE');
  const [categoryId, setCategoryId] = useState<string>('');
  const [amount, setAmount] = useState('');
  const [description, setDescription] = useState('');
  const [transactionDate, setTransactionDate] = useState(() => defaultDateForMonth(month));
  const [error, setError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);

  const matchingCategories = categories.filter((c) => c.type === type);
  const filterCategories = filterType
    ? categories.filter((c) => c.type === filterType)
    : categories;

  function openNewForm() {
    const defaultType: TransactionType = 'EXPENSE';
    const firstCat = categories.find((c) => c.type === defaultType);
    setEditingTx(null);
    setType(defaultType);
    setCategoryId(firstCat ? String(firstCat.id) : '');
    setAmount('');
    setDescription('');
    setTransactionDate(defaultDateForMonth(month));
    setError(null);
    setFormOpen(true);
  }

  function openEditForm(tx: Transaction) {
    setEditingTx(tx);
    setType(tx.type);
    setCategoryId(String(tx.categoryId));
    setAmount(String(tx.amount));
    setDescription(tx.description || '');
    setTransactionDate(tx.transactionDate);
    setError(null);
    setFormOpen(true);
  }

  function handleTypeSwitch(nextType: TransactionType) {
    setType(nextType);
    const firstCat = categories.find((c) => c.type === nextType);
    setCategoryId(firstCat ? String(firstCat.id) : '');
  }

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    const numericAmount = Number(amount);
    if (!categoryId || Number.isNaN(numericAmount) || numericAmount <= 0) {
      setError('Enter a valid category and positive amount.');
      return;
    }

    setError(null);
    setSubmitting(true);
    try {
      const payload: TransactionPayload = {
        type,
        categoryId: Number(categoryId),
        amount: numericAmount,
        description: description.trim(),
        transactionDate,
      };
      if (editingTx) {
        await onUpdate(editingTx.id, payload);
      } else {
        await onCreate(payload);
      }
      setFormOpen(false);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to save transaction');
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <section className="bg-white border border-slate-200 rounded-xl p-5">
      <div className="flex flex-wrap items-center justify-between gap-3 mb-4">
        <div>
          <h2 className="text-base font-semibold text-slate-900">Transactions</h2>
          <p className="text-xs text-slate-500">Income and expenses for the selected month</p>
        </div>

        <div className="flex flex-wrap items-center gap-2">
          <select
            value={filterType}
            onChange={(e) => {
              onFilterTypeChange(e.target.value as TransactionType | '');
              onFilterCategoryChange('');
            }}
            className="rounded-lg border border-slate-300 px-2.5 py-1.5 text-sm bg-white"
          >
            <option value="">All types</option>
            <option value="EXPENSE">Expenses</option>
            <option value="INCOME">Income</option>
          </select>

          <select
            value={filterCategoryId}
            onChange={(e) =>
              onFilterCategoryChange(e.target.value ? Number(e.target.value) : '')
            }
            className="rounded-lg border border-slate-300 px-2.5 py-1.5 text-sm bg-white"
          >
            <option value="">All categories</option>
            {filterCategories.map((c) => (
              <option key={c.id} value={c.id}>
                {c.name}
              </option>
            ))}
          </select>

          <button
            type="button"
            onClick={openNewForm}
            className="inline-flex items-center gap-1.5 rounded-lg bg-slate-900 text-white px-3.5 py-1.5 text-sm font-medium hover:bg-slate-800 cursor-pointer"
          >
            <Plus className="w-4 h-4" />
            Add Transaction
          </button>
        </div>
      </div>

      {formOpen && (
        <form
          onSubmit={handleSubmit}
          className="mb-5 rounded-xl border border-slate-200 bg-slate-50 p-4 space-y-3"
        >
          <div className="flex items-center justify-between">
            <h3 className="text-sm font-semibold text-slate-800">
              {editingTx ? 'Edit Transaction' : 'New Transaction'}
            </h3>
            <button
              type="button"
              onClick={() => setFormOpen(false)}
              className="text-slate-400 hover:text-slate-700 cursor-pointer"
            >
              <X className="w-4 h-4" />
            </button>
          </div>

          {error && <p className="text-xs text-rose-600">{error}</p>}

          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-5 gap-3">
            <div className="flex rounded-lg border border-slate-300 bg-white p-0.5">
              {(['EXPENSE', 'INCOME'] as const).map((t) => (
                <button
                  key={t}
                  type="button"
                  onClick={() => handleTypeSwitch(t)}
                  className={`flex-1 rounded-md py-1.5 text-xs font-medium transition-colors cursor-pointer ${
                    type === t
                      ? 'bg-slate-900 text-white'
                      : 'text-slate-600 hover:text-slate-900'
                  }`}
                >
                  {t === 'EXPENSE' ? 'Expense' : 'Income'}
                </button>
              ))}
            </div>

            <select
              value={categoryId}
              onChange={(e) => setCategoryId(e.target.value)}
              required
              className="rounded-lg border border-slate-300 bg-white px-3 py-1.5 text-sm"
            >
              {matchingCategories.map((c) => (
                <option key={c.id} value={c.id}>
                  {c.name}
                </option>
              ))}
            </select>

            <input
              type="number"
              step="0.01"
              min="0.01"
              required
              value={amount}
              onChange={(e) => setAmount(e.target.value)}
              placeholder="Amount ($)"
              className="rounded-lg border border-slate-300 bg-white px-3 py-1.5 text-sm"
            />

            <input
              type="date"
              required
              value={transactionDate}
              onChange={(e) => setTransactionDate(e.target.value)}
              className="rounded-lg border border-slate-300 bg-white px-3 py-1.5 text-sm"
            />

            <input
              type="text"
              maxLength={255}
              value={description}
              onChange={(e) => setDescription(e.target.value)}
              placeholder="Description (optional)"
              className="rounded-lg border border-slate-300 bg-white px-3 py-1.5 text-sm"
            />
          </div>

          <div className="flex justify-end gap-2">
            <button
              type="button"
              onClick={() => setFormOpen(false)}
              className="rounded-lg border border-slate-300 bg-white px-3 py-1.5 text-sm text-slate-700 hover:bg-slate-100 cursor-pointer"
            >
              Cancel
            </button>
            <button
              type="submit"
              disabled={submitting}
              className="rounded-lg bg-slate-900 text-white px-4 py-1.5 text-sm font-medium hover:bg-slate-800 disabled:opacity-50 cursor-pointer"
            >
              {submitting ? 'Saving...' : editingTx ? 'Update' : 'Save'}
            </button>
          </div>
        </form>
      )}

      {transactions.length === 0 ? (
        <p className="text-sm text-slate-500 py-8 text-center border border-dashed border-slate-200 rounded-lg">
          No transactions found for this filter.
        </p>
      ) : (
        <div className="overflow-x-auto">
          <table className="w-full text-left text-sm">
            <thead>
              <tr className="border-b border-slate-200 text-xs uppercase text-slate-500">
                <th className="py-2.5 pr-3 font-medium">Date</th>
                <th className="py-2.5 pr-3 font-medium">Category</th>
                <th className="py-2.5 pr-3 font-medium">Description</th>
                <th className="py-2.5 pr-3 font-medium text-right">Amount</th>
                <th className="py-2.5 pl-3 font-medium text-right">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {transactions.map((tx) => (
                <tr key={tx.id} className="hover:bg-slate-50/70">
                  <td className="py-2.5 pr-3 text-slate-600 whitespace-nowrap">
                    {tx.transactionDate}
                  </td>
                  <td className="py-2.5 pr-3 whitespace-nowrap">
                    <span className="inline-flex items-center rounded-md bg-slate-100 px-2 py-0.5 text-xs font-medium text-slate-700">
                      {tx.categoryName}
                    </span>
                  </td>
                  <td className="py-2.5 pr-3 text-slate-700">
                    {tx.description || <span className="text-slate-400">—</span>}
                  </td>
                  <td
                    className={`py-2.5 pr-3 text-right font-medium whitespace-nowrap ${
                      tx.type === 'INCOME' ? 'text-emerald-600' : 'text-slate-900'
                    }`}
                  >
                    {tx.type === 'INCOME' ? '+' : '-'}
                    {formatCurrency(tx.amount)}
                  </td>
                  <td className="py-2.5 pl-3 text-right whitespace-nowrap">
                    <div className="inline-flex items-center gap-2">
                      <button
                        type="button"
                        onClick={() => openEditForm(tx)}
                        title="Edit"
                        className="text-slate-400 hover:text-slate-900 cursor-pointer"
                      >
                        <Pencil className="w-4 h-4" />
                      </button>
                      <button
                        type="button"
                        onClick={() => onDelete(tx.id)}
                        title="Delete"
                        className="text-slate-400 hover:text-rose-600 cursor-pointer"
                      >
                        <Trash2 className="w-4 h-4" />
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  );
}
