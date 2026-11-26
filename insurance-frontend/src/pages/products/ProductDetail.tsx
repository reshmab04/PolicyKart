import { useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import {
  ArrowLeft, Heart, Car, Plane, Shield, Activity,
  CheckCircle, Info, Calculator,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Separator } from '@/components/ui/separator';
import { Skeleton } from '@/components/ui/skeleton';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { productService, type PremiumBreakdown } from '@/services/productService';

const categoryIcons: Record<string, typeof Heart> = {
  HEALTH: Heart, LIFE: Shield, TERM: Activity, MOTOR: Car, TRAVEL: Plane,
};

const categoryColors: Record<string, string> = {
  HEALTH: 'bg-rose-500/10 text-rose-700 dark:text-rose-400',
  LIFE: 'bg-blue-500/10 text-blue-700 dark:text-blue-400',
  TERM: 'bg-violet-500/10 text-violet-700 dark:text-violet-400',
  MOTOR: 'bg-amber-500/10 text-amber-700 dark:text-amber-400',
  TRAVEL: 'bg-teal-500/10 text-teal-700 dark:text-teal-400',
};

export default function ProductDetail() {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const [calcAge, setCalcAge] = useState('30');
  const [calcCoverage, setCalcCoverage] = useState('500000');
  const [premium, setPremium] = useState<PremiumBreakdown | null>(null);
  const [calcLoading, setCalcLoading] = useState(false);

  const { data: product, isLoading } = useQuery({
    queryKey: ['product', id],
    queryFn: async () => {
      const res = await productService.getById(Number(id));
      return res.data.data;
    },
    enabled: !!id,
  });

  const calculatePremium = async () => {
    if (!id) return;
    setCalcLoading(true);
    try {
      const res = await productService.calculatePremium(Number(id), {
        customerAge: Number(calcAge),
        coverageAmount: Number(calcCoverage),
      });
      setPremium(res.data.data);
    } catch {
      setPremium(null);
    } finally {
      setCalcLoading(false);
    }
  };

  if (isLoading) {
    return (
      <div className="p-4 md:p-6 space-y-6">
        <Skeleton className="h-8 w-48" />
        <Skeleton className="h-64 w-full" />
      </div>
    );
  }

  if (!product) {
    return (
      <div className="p-4 md:p-6">
        <p className="text-muted-foreground">Product not found.</p>
      </div>
    );
  }

  const Icon = categoryIcons[product.category] || Shield;
  const colorClass = categoryColors[product.category] || '';

  return (
    <div className="p-4 md:p-6 space-y-6">
      <div className="flex items-center gap-4">
        <Button variant="ghost" size="sm" onClick={() => navigate('/products')}>
          <ArrowLeft className="mr-1 h-4 w-4" /> Back
        </Button>
      </div>

      {/* Product Header */}
      <div className="flex items-start gap-4">
        <div className={`rounded-xl p-3 ${colorClass}`}>
          <Icon className="h-6 w-6" />
        </div>
        <div className="flex-1">
          <div className="flex items-center gap-2 mb-1">
            <h2 className="text-2xl font-semibold">{product.productName}</h2>
            <Badge variant="secondary" className={colorClass}>{product.category}</Badge>
          </div>
          <p className="text-sm text-muted-foreground">{product.description}</p>
          {product.insuranceProvider && (
            <p className="text-xs text-muted-foreground mt-1">Provider: {product.insuranceProvider}</p>
          )}
        </div>
        {product.basePremium && (
          <div className="text-right">
            <p className="text-xs text-muted-foreground">Starting from</p>
            <p className="text-xl font-bold">₹{Number(product.basePremium).toLocaleString('en-IN')}</p>
            <p className="text-xs text-muted-foreground">/ year</p>
          </div>
        )}
      </div>

      <Tabs defaultValue="overview">
        <TabsList>
          <TabsTrigger value="overview">Overview</TabsTrigger>
          <TabsTrigger value="coverage">Coverage & Riders</TabsTrigger>
          <TabsTrigger value="pricing">Premium Calculator</TabsTrigger>
        </TabsList>

        <TabsContent value="overview">
          <Card>
            <CardContent className="p-6">
              <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
                {[
                  ['Product Code', product.productCode],
                  ['Coverage Type', product.coverageType || '—'],
                  ['Age Range', product.minAge && product.maxAge ? `${product.minAge} - ${product.maxAge} years` : '—'],
                  ['Coverage Range', product.minCoverageAmount && product.maxCoverageAmount
                    ? `₹${Number(product.minCoverageAmount).toLocaleString('en-IN')} - ₹${Number(product.maxCoverageAmount).toLocaleString('en-IN')}`
                    : '—'],
                  ['Policy Duration', product.policyDuration ? `${product.policyDuration} months` : '—'],
                  ['Waiting Period', product.waitingPeriod ? `${product.waitingPeriod} days` : 'None'],
                  ['Deductible', product.deductible ? `₹${Number(product.deductible).toLocaleString('en-IN')}` : 'None'],
                  ['Co-Payment', product.coPayment ? `${product.coPayment}%` : 'None'],
                  ['Tax', product.taxPercentage ? `${product.taxPercentage}% GST` : '—'],
                ].map(([label, value]) => (
                  <div key={label as string}>
                    <p className="text-xs text-muted-foreground">{label}</p>
                    <p className="text-sm font-medium">{value}</p>
                  </div>
                ))}
              </div>
              {product.termsAndConditions && (
                <>
                  <Separator className="my-4" />
                  <div>
                    <p className="text-xs text-muted-foreground mb-1">Terms & Conditions</p>
                    <p className="text-sm">{product.termsAndConditions}</p>
                  </div>
                </>
              )}
            </CardContent>
          </Card>
        </TabsContent>

        <TabsContent value="coverage">
          <div className="space-y-4">
            <Card>
              <CardHeader>
                <CardTitle className="text-base flex items-center gap-2">
                  <CheckCircle className="h-4 w-4 text-emerald-600" /> Coverage Benefits
                </CardTitle>
              </CardHeader>
              <CardContent>
                {product.coverages && product.coverages.length > 0 ? (
                  <div className="space-y-3">
                    {product.coverages.map((cov) => (
                      <div key={cov.id} className="flex items-start justify-between rounded-lg border p-3">
                        <div className="flex items-start gap-2">
                          <CheckCircle className="h-4 w-4 text-emerald-600 mt-0.5 shrink-0" />
                          <div>
                            <p className="text-sm font-medium">{cov.coverageName}</p>
                            {cov.coverageDescription && (
                              <p className="text-xs text-muted-foreground">{cov.coverageDescription}</p>
                            )}
                          </div>
                        </div>
                        {cov.coverageAmount && (
                          <p className="text-sm font-medium shrink-0 ml-4">
                            ₹{Number(cov.coverageAmount).toLocaleString('en-IN')}
                          </p>
                        )}
                      </div>
                    ))}
                  </div>
                ) : (
                  <p className="text-sm text-muted-foreground">No coverage details available.</p>
                )}
              </CardContent>
            </Card>

            <Card>
              <CardHeader>
                <CardTitle className="text-base flex items-center gap-2">
                  <Info className="h-4 w-4 text-blue-600" /> Optional Riders
                </CardTitle>
              </CardHeader>
              <CardContent>
                {product.riders && product.riders.length > 0 ? (
                  <div className="space-y-3">
                    {product.riders.map((rider) => (
                      <div key={rider.id} className="flex items-start justify-between rounded-lg border p-3">
                        <div>
                          <p className="text-sm font-medium">{rider.riderName}</p>
                          {rider.riderDescription && (
                            <p className="text-xs text-muted-foreground">{rider.riderDescription}</p>
                          )}
                        </div>
                        {rider.riderPremium && (
                          <Badge variant="outline" className="shrink-0 ml-4">
                            +₹{Number(rider.riderPremium).toLocaleString('en-IN')}/yr
                          </Badge>
                        )}
                      </div>
                    ))}
                  </div>
                ) : (
                  <p className="text-sm text-muted-foreground">No riders available for this product.</p>
                )}
              </CardContent>
            </Card>
          </div>
        </TabsContent>

        <TabsContent value="pricing">
          <Card>
            <CardHeader>
              <CardTitle className="text-base flex items-center gap-2">
                <Calculator className="h-4 w-4" /> Calculate Your Premium
              </CardTitle>
            </CardHeader>
            <CardContent className="space-y-4">
              <div className="grid gap-4 sm:grid-cols-3">
                <div>
                  <Label>Your Age</Label>
                  <Input
                    type="number"
                    value={calcAge}
                    onChange={(e) => setCalcAge(e.target.value)}
                    min={product.minAge || 18}
                    max={product.maxAge || 65}
                  />
                </div>
                <div>
                  <Label>Coverage Amount (₹)</Label>
                  <Input
                    type="number"
                    value={calcCoverage}
                    onChange={(e) => setCalcCoverage(e.target.value)}
                  />
                </div>
                <div className="flex items-end">
                  <Button onClick={calculatePremium} disabled={calcLoading} className="w-full">
                    {calcLoading ? 'Calculating...' : 'Calculate'}
                  </Button>
                </div>
              </div>

              {premium && (
                <>
                  <Separator />
                  <div className="rounded-lg border p-4 space-y-2">
                    <h4 className="font-semibold mb-3">Premium Breakdown</h4>
                    {[
                      ['Base Premium', premium.basePremium],
                      ['Age Loading', premium.ageLoading],
                      ['Risk Loading', premium.riskLoading],
                      ['Rider Premium', premium.riderPremium],
                      ['Add-on Charges', premium.addOnCharges],
                    ]
                      .filter(([, v]) => (v as number) > 0)
                      .map(([label, value]) => (
                        <div key={label as string} className="flex justify-between text-sm">
                          <span className="text-muted-foreground">{label}</span>
                          <span>₹{Number(value).toLocaleString('en-IN')}</span>
                        </div>
                      ))}

                    {premium.discount > 0 && (
                      <div className="flex justify-between text-sm text-emerald-600">
                        <span>Discount</span>
                        <span>-₹{Number(premium.discount).toLocaleString('en-IN')}</span>
                      </div>
                    )}

                    <Separator />
                    <div className="flex justify-between text-sm">
                      <span className="text-muted-foreground">Subtotal</span>
                      <span>₹{Number(premium.subtotal).toLocaleString('en-IN')}</span>
                    </div>
                    <div className="flex justify-between text-sm">
                      <span className="text-muted-foreground">GST ({premium.taxPercentage}%)</span>
                      <span>₹{Number(premium.taxAmount).toLocaleString('en-IN')}</span>
                    </div>
                    <Separator />
                    <div className="flex justify-between font-semibold text-lg">
                      <span>Total Premium</span>
                      <span>₹{Number(premium.finalPremium).toLocaleString('en-IN')}</span>
                    </div>
                    <p className="text-xs text-muted-foreground text-right">
                      Per {premium.policyDuration} year(s)
                    </p>
                  </div>
                </>
              )}
            </CardContent>
          </Card>
        </TabsContent>
      </Tabs>
    </div>
  );
}
