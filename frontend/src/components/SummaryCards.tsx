import { formatCurrency } from '../utils/format';

interface SummaryCardsProps {
  totalIncome: number;
  totalExpense: number;
  netBalance: number;
}

export function SummaryCards({ totalIncome, totalExpense, netBalance }: SummaryCardsProps) {
  return (
    <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
      <div className="bg-white border border-slate-200 rounded-xl p-5">
        <p className="text-xs font-medium uppercase tracking-wide text-slate-500">Monthly Income</p>
        <p className="mt-2 text-2xl font-semibold text-emerald-600">{formatCurrency(totalIncome)}</p>
      </div>

      <div className="bg-white border border-slate-200 rounded-xl p-5">
        <p className="text-xs font-medium uppercase tracking-wide text-slate-500">Monthly Expenses</p>
        <p className="mt-2 text-2xl font-semibold text-rose-600">{formatCurrency(totalExpense)}</p>
      </div>

      <div className="bg-white border border-slate-200 rounded-xl p-5">
        <p className="text-xs font-medium uppercase tracking-wide text-slate-500">Net Balance</p>
        <p
          className={`mt-2 text-2xl font-semibold ${
            netBalance >= 0 ? 'text-slate-900' : 'text-rose-600'
          }`}
        >
          {formatCurrency(netBalance)}
        </p>
      </div>
    </div>
  );
}
