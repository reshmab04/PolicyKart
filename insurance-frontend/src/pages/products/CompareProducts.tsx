import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { useNavigate } from 'react-router-dom';
import { ArrowLeft, Check, X, Plus, Trash2 } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Separator } from '@/components/ui/separator';
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select';
import { Skeleton } from '@/components/ui/skeleton';
import { productService, type Product } from '@/services/productService';

export default function CompareProducts() {
  const navigate = useNavigate();
  const [selectedIds, setSelectedIds] = useState<number[]>([]);

  const { data: allProducts, isLoading: loadingAll } = useQuery({
    queryKey: ['products'],
    queryFn: async () => {
      const res = await productService.getAll();
      return res.data.data;
    },
  });

  const selectedProducts = allProducts?.filter((p) => selectedIds.includes(p.id)) ?? [];

  const addProduct = (idStr: string) => {
    const id = Number(idStr);
    if (!selectedIds.includes(id) && selectedIds.length < 3) {
      setSelectedIds([...selectedIds, id]);
    }
  };

  const removeProduct = (id: number) => {
    setSelectedIds(selectedIds.filter((sid) => sid !== id));
  };

  const availableToAdd = allProducts?.filter((p) => !selectedIds.includes(p.id)) ?? [];

  const fmt = (val: number | null | undefined) =>
    val != null ? `₹${Number(val).toLocaleString('en-IN')}` : '—';

  return (
    <div className="p-4 md:p-6 space-y-6">
      <div className="flex items-center gap-4">
        <Button variant="ghost" size="icon" onClick={() => navigate('/products')}>
          <ArrowLeft className="h-4 w-4" />
        </Button>
        <div>
          <h2 className="text-2xl font-semibold">Compare Plans</h2>
          <p className="text-sm text-muted-foreground">
            Compare up to 3 insurance plans side by side
          </p>
        </div>
      </div>

      {selectedIds.length < 3 && (
        <Card>
          <CardContent className="flex items-center gap-4 py-4">
            <Plus className="h-5 w-5 text-muted-foreground" />
            <Select onValueChange={addProduct}>
              <SelectTrigger className="w-72">
                <SelectValue placeholder="Add a product to compare..." />
              </SelectTrigger>
              <SelectContent>
                {loadingAll ? (
                  <SelectItem value="loading" disabled>Loading products...</SelectItem>
                ) : availableToAdd.length === 0 ? (
                  <SelectItem value="none" disabled>No more products to add</SelectItem>
                ) : (
                  availableToAdd.map((p) => (
                    <SelectItem key={p.id} value={String(p.id)}>
                      {p.productName} ({p.category})
                    </SelectItem>
                  ))
                )}
              </SelectContent>
            </Select>
          </CardContent>
        </Card>
      )}

      {selectedProducts.length === 0 ? (
        <Card>
          <CardContent className="flex flex-col items-center justify-center p-12">
            <Plus className="h-12 w-12 text-muted-foreground/40" />
            <h3 className="mt-4 text-lg font-semibold">No plans selected</h3>
            <p className="mt-1 text-sm text-muted-foreground">
              Select 2 or 3 plans above to compare their features
            </p>
          </CardContent>
        </Card>
      ) : (
        <div className="overflow-x-auto">
          <table className="w-full border-collapse text-sm">
            <thead>
              <tr>
                <th className="sticky left-0 bg-background p-3 text-left font-medium text-muted-foreground w-44">
                  Feature
                </th>
                {selectedProducts.map((p) => (
                  <th key={p.id} className="p-3 text-center min-w-56">
                    <div className="flex items-center justify-between mb-2">
                      <Badge variant="secondary">{p.category}</Badge>
                      <Button
                        variant="ghost"
                        size="icon"
                        className="h-6 w-6"
                        onClick={() => removeProduct(p.id)}
                      >
                        <Trash2 className="h-3.5 w-3.5" />
                      </Button>
                    </div>
                    <p className="font-semibold text-base">{p.productName}</p>
                    {p.insuranceProvider && (
                      <p className="text-xs text-muted-foreground mt-0.5">
                        by {p.insuranceProvider}
                      </p>
                    )}
                  </th>
                ))}
              </tr>
            </thead>
            <tbody>
              <CompareRow label="Base Premium" products={selectedProducts}
                render={(p) => fmt(p.basePremium)} />
              <CompareRow label="Coverage Range" products={selectedProducts}
                render={(p) => `${fmt(p.minCoverageAmount)} – ${fmt(p.maxCoverageAmount)}`} />
              <CompareRow label="Age Range" products={selectedProducts}
                render={(p) => `${p.minAge ?? '—'} – ${p.maxAge ?? '—'} years`} />
              <CompareRow label="Policy Duration" products={selectedProducts}
                render={(p) => p.policyDuration ? `${p.policyDuration} year(s)` : '—'} />
              <CompareRow label="Waiting Period" products={selectedProducts}
                render={(p) => p.waitingPeriod ? `${p.waitingPeriod} day(s)` : 'None'} />
              <CompareRow label="Deductible" products={selectedProducts}
                render={(p) => fmt(p.deductible)} />
              <CompareRow label="Co-Payment" products={selectedProducts}
                render={(p) => p.coPayment ? `${p.coPayment}%` : 'None'} />
              <CompareRow label="Tax" products={selectedProducts}
                render={(p) => p.taxPercentage ? `${p.taxPercentage}% GST` : '—'} />
              <CompareRow label="Status" products={selectedProducts}
                render={(p) => <Badge variant={p.status === 'ACTIVE' ? 'default' : 'secondary'}>{p.status}</Badge>} />

              <tr>
                <td colSpan={selectedProducts.length + 1} className="pt-4 pb-1">
                  <Separator />
                  <p className="text-xs font-medium uppercase tracking-wider text-muted-foreground mt-3">
                    Coverages
                  </p>
                </td>
              </tr>

              {getAllCoverageNames(selectedProducts).map((name) => (
                <CompareRow key={name} label={name} products={selectedProducts}
                  render={(p) => {
                    const cov = p.coverages?.find((c) => c.coverageName === name);
                    if (!cov) return <X className="h-4 w-4 text-muted-foreground/40 mx-auto" />;
                    return (
                      <div className="flex flex-col items-center gap-0.5">
                        <Check className="h-4 w-4 text-green-600" />
                        {cov.coverageAmount != null && (
                          <span className="text-xs text-muted-foreground">
                            {fmt(cov.coverageAmount)}
                          </span>
                        )}
                      </div>
                    );
                  }}
                />
              ))}

              {hasRiders(selectedProducts) && (
                <>
                  <tr>
                    <td colSpan={selectedProducts.length + 1} className="pt-4 pb-1">
                      <Separator />
                      <p className="text-xs font-medium uppercase tracking-wider text-muted-foreground mt-3">
                        Optional Riders
                      </p>
                    </td>
                  </tr>
                  {getAllRiderNames(selectedProducts).map((name) => (
                    <CompareRow key={name} label={name} products={selectedProducts}
                      render={(p) => {
                        const rider = p.riders?.find((r) => r.riderName === name);
                        if (!rider) return <X className="h-4 w-4 text-muted-foreground/40 mx-auto" />;
                        return (
                          <div className="flex flex-col items-center gap-0.5">
                            <Check className="h-4 w-4 text-green-600" />
                            {rider.riderPremium != null && (
                              <span className="text-xs text-muted-foreground">
                                +{fmt(rider.riderPremium)}
                              </span>
                            )}
                          </div>
                        );
                      }}
                    />
                  ))}
                </>
              )}

              <tr>
                <td className="sticky left-0 bg-background p-3" />
                {selectedProducts.map((p) => (
                  <td key={p.id} className="p-3 text-center">
                    <Button
                      className="w-full"
                      onClick={() => navigate(`/quotes/generate?productId=${p.id}`)}
                    >
                      Get Quote
                    </Button>
                  </td>
                ))}
              </tr>
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}

function CompareRow({
  label,
  products,
  render,
}: {
  label: string;
  products: Product[];
  render: (p: Product) => React.ReactNode;
}) {
  return (
    <tr className="border-b border-border/50">
      <td className="sticky left-0 bg-background p-3 font-medium text-muted-foreground text-xs">
        {label}
      </td>
      {products.map((p) => (
        <td key={p.id} className="p-3 text-center">
          {render(p)}
        </td>
      ))}
    </tr>
  );
}

function getAllCoverageNames(products: Product[]): string[] {
  const names = new Set<string>();
  products.forEach((p) => p.coverages?.forEach((c) => names.add(c.coverageName)));
  return Array.from(names);
}

function getAllRiderNames(products: Product[]): string[] {
  const names = new Set<string>();
  products.forEach((p) => p.riders?.forEach((r) => names.add(r.riderName)));
  return Array.from(names);
}

function hasRiders(products: Product[]): boolean {
  return products.some((p) => p.riders && p.riders.length > 0);
}
