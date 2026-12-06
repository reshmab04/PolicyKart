import { useState } from 'react';
import { Link } from 'react-router-dom';
import { Shield, ArrowLeft, Calculator, IndianRupee, Info, ChevronDown } from 'lucide-react';
import api from '@/services/api';

const PRODUCT_CATEGORIES = [
  { value: 'TERM', label: 'Term Life Insurance', icon: Shield, description: 'Pure protection at affordable premiums' },
  { value: 'LIFE', label: 'Whole Life Insurance', icon: Shield, description: 'Lifelong coverage with savings component' },
  { value: 'HEALTH', label: 'Health Insurance', icon: Shield, description: 'Medical expense coverage' },
  { value: 'MOTOR', label: 'Motor Insurance', icon: Shield, description: 'Vehicle damage and liability coverage' },
  { value: 'TRAVEL', label: 'Travel Insurance', icon: Shield, description: 'Protection during domestic and international travel' },
];

interface PremiumBreakdown {
  productName: string;
  coverageAmount: number;
  policyDuration: number;
  customerAge: number;
  basePremium: number;
  ageLoading: number;
  riskLoading: number;
  riderPremium: number;
  addOnCharges: number;
  discount: number;
  subtotal: number;
  taxPercentage: number;
  taxAmount: number;
  finalPremium: number;
}

export default function PremiumCalculator() {
  const [age, setAge] = useState(30);
  const [coverage, setCoverage] = useState(1000000);
  const [duration, setDuration] = useState(1);
  const [hasRiders, setHasRiders] = useState(false);
  const [hasAddOns, setHasAddOns] = useState(false);
  const [selectedCategory, setSelectedCategory] = useState('TERM');
  const [breakdown, setBreakdown] = useState<PremiumBreakdown | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const formatCurrency = (amount: number) =>
    new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 0 }).format(amount);

  const handleCalculate = async () => {
    setLoading(true);
    setError('');
    setBreakdown(null);

    try {
      const productsRes = await api.get('/products', { params: { category: selectedCategory } });
      const products = productsRes.data?.data;
      if (!products || products.length === 0) {
        setError('No products available for this category. Please try another.');
        return;
      }
      const productId = products[0].id;

      const res = await api.get(`/products/${productId}/calculate-premium`, {
        params: { customerAge: age, coverageAmount: coverage, policyDuration: duration, hasRiders, hasAddOns },
      });
      setBreakdown(res.data?.data);
    } catch (err: unknown) {
      const msg = err instanceof Error ? err.message : 'Calculation failed';
      setError(msg);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-background">
      <header className="border-b bg-background/95 backdrop-blur sticky top-0 z-50">
        <div className="mx-auto flex h-16 max-w-6xl items-center justify-between px-4">
          <Link to="/" className="flex items-center gap-2 font-bold text-lg">
            <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-primary text-primary-foreground shadow-sm">
              <Shield className="h-5 w-5" />
            </div>
            PolicyKart
          </Link>
          <div className="flex items-center gap-3">
            <Link to="/login" className="text-sm font-medium text-muted-foreground hover:text-foreground">
              Sign In
            </Link>
            <Link
              to="/register"
              className="rounded-lg bg-primary px-4 py-2 text-sm font-medium text-primary-foreground hover:bg-primary/90"
            >
              Get Started
            </Link>
          </div>
        </div>
      </header>

      <main className="mx-auto max-w-6xl px-4 py-10">
        <Link to="/" className="mb-6 inline-flex items-center gap-1.5 text-sm text-muted-foreground hover:text-foreground">
          <ArrowLeft className="h-4 w-4" /> Back to Home
        </Link>

        <div className="mb-8">
          <h1 className="text-3xl font-bold tracking-tight">Premium Calculator</h1>
          <p className="mt-2 text-muted-foreground">
            Get an instant estimate of your insurance premium. This is a demonstration calculator.
          </p>
        </div>

        <div className="grid gap-8 lg:grid-cols-5">
          <div className="lg:col-span-3 space-y-6">
            <div className="rounded-xl border bg-card p-6 shadow-sm">
              <h2 className="mb-4 text-lg font-semibold flex items-center gap-2">
                <Calculator className="h-5 w-5 text-primary" /> Insurance Details
              </h2>

              <div className="space-y-5">
                <div>
                  <label className="mb-2 block text-sm font-medium">Insurance Type</label>
                  <div className="relative">
                    <select
                      value={selectedCategory}
                      onChange={(e) => { setSelectedCategory(e.target.value); setBreakdown(null); }}
                      className="w-full appearance-none rounded-lg border bg-background px-4 py-2.5 pr-10 text-sm focus:outline-none focus:ring-2 focus:ring-primary/20 focus:border-primary"
                    >
                      {PRODUCT_CATEGORIES.map((c) => (
                        <option key={c.value} value={c.value}>{c.label}</option>
                      ))}
                    </select>
                    <ChevronDown className="pointer-events-none absolute right-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
                  </div>
                  <p className="mt-1 text-xs text-muted-foreground">
                    {PRODUCT_CATEGORIES.find((c) => c.value === selectedCategory)?.description}
                  </p>
                </div>

                <div>
                  <label className="mb-2 flex items-center justify-between text-sm font-medium">
                    Your Age <span className="text-primary font-semibold">{age} years</span>
                  </label>
                  <input
                    type="range" min={18} max={65} value={age}
                    onChange={(e) => { setAge(Number(e.target.value)); setBreakdown(null); }}
                    className="w-full accent-primary"
                  />
                  <div className="mt-1 flex justify-between text-xs text-muted-foreground">
                    <span>18</span><span>65</span>
                  </div>
                </div>

                <div>
                  <label className="mb-2 flex items-center justify-between text-sm font-medium">
                    Coverage Amount <span className="text-primary font-semibold">{formatCurrency(coverage)}</span>
                  </label>
                  <input
                    type="range" min={100000} max={10000000} step={100000} value={coverage}
                    onChange={(e) => { setCoverage(Number(e.target.value)); setBreakdown(null); }}
                    className="w-full accent-primary"
                  />
                  <div className="mt-1 flex justify-between text-xs text-muted-foreground">
                    <span>{formatCurrency(100000)}</span><span>{formatCurrency(10000000)}</span>
                  </div>
                </div>

                <div>
                  <label className="mb-2 flex items-center justify-between text-sm font-medium">
                    Policy Duration <span className="text-primary font-semibold">{duration} year{duration > 1 ? 's' : ''}</span>
                  </label>
                  <input
                    type="range" min={1} max={30} value={duration}
                    onChange={(e) => { setDuration(Number(e.target.value)); setBreakdown(null); }}
                    className="w-full accent-primary"
                  />
                  <div className="mt-1 flex justify-between text-xs text-muted-foreground">
                    <span>1 year</span><span>30 years</span>
                  </div>
                </div>

                <div className="flex flex-wrap gap-4">
                  <label className="flex cursor-pointer items-center gap-2 text-sm">
                    <input
                      type="checkbox" checked={hasRiders}
                      onChange={(e) => { setHasRiders(e.target.checked); setBreakdown(null); }}
                      className="h-4 w-4 rounded accent-primary"
                    />
                    Include Riders (+8%)
                  </label>
                  <label className="flex cursor-pointer items-center gap-2 text-sm">
                    <input
                      type="checkbox" checked={hasAddOns}
                      onChange={(e) => { setHasAddOns(e.target.checked); setBreakdown(null); }}
                      className="h-4 w-4 rounded accent-primary"
                    />
                    Include Add-ons (+5%)
                  </label>
                </div>
              </div>

              <button
                onClick={handleCalculate}
                disabled={loading}
                className="mt-6 w-full rounded-lg bg-primary py-3 text-sm font-semibold text-primary-foreground shadow-sm hover:bg-primary/90 disabled:opacity-50 transition-colors"
              >
                {loading ? 'Calculating...' : 'Calculate Premium'}
              </button>

              {error && (
                <div className="mt-4 rounded-lg border border-destructive/20 bg-destructive/5 p-3 text-sm text-destructive">
                  {error}
                </div>
              )}
            </div>
          </div>

          <div className="lg:col-span-2">
            {breakdown ? (
              <div className="sticky top-24 rounded-xl border bg-card p-6 shadow-sm">
                <h3 className="mb-1 text-lg font-semibold">Premium Breakdown</h3>
                <p className="mb-5 text-xs text-muted-foreground">{breakdown.productName}</p>

                <div className="space-y-3">
                  <Row label="Base Premium" value={breakdown.basePremium} />
                  <Row label="Age Loading" value={breakdown.ageLoading} />
                  <Row label="Risk Loading" value={breakdown.riskLoading} />
                  {breakdown.riderPremium > 0 && <Row label="Rider Premium" value={breakdown.riderPremium} />}
                  {breakdown.addOnCharges > 0 && <Row label="Add-on Charges" value={breakdown.addOnCharges} />}
                  {breakdown.discount > 0 && (
                    <Row label="Discount" value={-breakdown.discount} isDiscount />
                  )}
                  <div className="border-t pt-3">
                    <Row label="Subtotal" value={breakdown.subtotal} bold />
                  </div>
                  <Row label={`Tax (${breakdown.taxPercentage}%)`} value={breakdown.taxAmount} />
                  <div className="border-t pt-3">
                    <div className="flex items-center justify-between">
                      <span className="text-base font-bold">Annual Premium</span>
                      <span className="text-xl font-bold text-primary flex items-center">
                        <IndianRupee className="h-4 w-4" />
                        {breakdown.finalPremium.toLocaleString('en-IN')}
                      </span>
                    </div>
                    <p className="mt-1 text-xs text-muted-foreground">
                      ~ {formatCurrency(Math.round(breakdown.finalPremium / 12))}/month
                    </p>
                  </div>
                </div>

                <div className="mt-5 flex gap-2">
                  <Link
                    to="/register"
                    className="flex-1 rounded-lg bg-primary py-2.5 text-center text-sm font-medium text-primary-foreground hover:bg-primary/90"
                  >
                    Get Started
                  </Link>
                  <Link
                    to="/login"
                    className="flex-1 rounded-lg border py-2.5 text-center text-sm font-medium hover:bg-muted/50"
                  >
                    Sign In
                  </Link>
                </div>

                <div className="mt-4 flex items-start gap-2 rounded-lg bg-muted/30 p-3">
                  <Info className="mt-0.5 h-4 w-4 shrink-0 text-muted-foreground" />
                  <p className="text-xs text-muted-foreground leading-relaxed">
                    This is a demonstration estimate. Actual premiums may vary based on medical history,
                    underwriting assessment, and other factors.
                  </p>
                </div>
              </div>
            ) : (
              <div className="sticky top-24 rounded-xl border bg-card p-6 shadow-sm">
                <div className="flex flex-col items-center justify-center py-8 text-center">
                  <div className="mb-4 flex h-16 w-16 items-center justify-center rounded-full bg-primary/10">
                    <IndianRupee className="h-8 w-8 text-primary" />
                  </div>
                  <h3 className="text-lg font-semibold">Your Estimate</h3>
                  <p className="mt-1 text-sm text-muted-foreground">
                    Adjust the parameters and click Calculate to see your premium breakdown.
                  </p>
                </div>
              </div>
            )}
          </div>
        </div>
      </main>
    </div>
  );
}

function Row({ label, value, bold, isDiscount }: { label: string; value: number; bold?: boolean; isDiscount?: boolean }) {
  return (
    <div className="flex items-center justify-between text-sm">
      <span className={bold ? 'font-semibold' : 'text-muted-foreground'}>{label}</span>
      <span className={`${bold ? 'font-semibold' : ''} ${isDiscount ? 'text-green-600' : ''}`}>
        {isDiscount ? '-' : ''}
        {new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 2 }).format(Math.abs(value))}
      </span>
    </div>
  );
}
