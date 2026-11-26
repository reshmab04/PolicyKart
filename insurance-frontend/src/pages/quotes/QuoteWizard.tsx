import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useQuery, useMutation } from '@tanstack/react-query';
import { toast } from 'sonner';
import {
  ArrowLeft, ArrowRight, Check, Package, User, Calculator,
  Heart, Shield, Activity, Car, Plane,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Badge } from '@/components/ui/badge';
import { Separator } from '@/components/ui/separator';
import { Switch } from '@/components/ui/switch';
import {
  Select, SelectContent, SelectItem, SelectTrigger, SelectValue,
} from '@/components/ui/select';
import { Skeleton } from '@/components/ui/skeleton';
import { productService, type Product } from '@/services/productService';
import { customerService, type CustomerListItem } from '@/services/customerService';
import { quoteService, type QuoteRequest } from '@/services/quoteService';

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

const steps = [
  { id: 'product', label: 'Product & Coverage', icon: Package },
  { id: 'customer', label: 'Customer Details', icon: User },
  { id: 'review', label: 'Review & Generate', icon: Calculator },
] as const;

export default function QuoteWizard() {
  const navigate = useNavigate();
  const [currentStep, setCurrentStep] = useState(0);

  const [selectedProductId, setSelectedProductId] = useState<number | null>(null);
  const [coverageAmount, setCoverageAmount] = useState('500000');
  const [policyDuration, setPolicyDuration] = useState('1');
  const [hasRiders, setHasRiders] = useState(false);
  const [hasAddOns, setHasAddOns] = useState(false);
  const [startDate, setStartDate] = useState('');

  const [selectedCustomerId, setSelectedCustomerId] = useState<number | null>(null);
  const [customerAge, setCustomerAge] = useState('30');
  const [customerSearch, setCustomerSearch] = useState('');

  const { data: products, isLoading: productsLoading } = useQuery({
    queryKey: ['products-all'],
    queryFn: async () => {
      const res = await productService.getAll();
      return res.data.data;
    },
  });

  const { data: customers, isLoading: customersLoading } = useQuery({
    queryKey: ['customers-search', customerSearch],
    queryFn: async () => {
      const res = await customerService.getAll({
        page: 0, size: 20,
        search: customerSearch || undefined,
      });
      return res.data.data;
    },
  });

  const selectedProduct = products?.find((p) => p.id === selectedProductId);
  const selectedCustomer = customers?.content?.find((c: CustomerListItem) => c.id === selectedCustomerId);

  const { data: premiumPreview, isLoading: premiumLoading } = useQuery({
    queryKey: ['premium-preview', selectedProductId, coverageAmount, customerAge, policyDuration, hasRiders, hasAddOns],
    queryFn: async () => {
      if (!selectedProductId) return null;
      const res = await productService.calculatePremium(selectedProductId, {
        customerAge: Number(customerAge),
        coverageAmount: Number(coverageAmount),
        policyDuration: Number(policyDuration),
        hasRiders,
        hasAddOns,
      });
      return res.data.data;
    },
    enabled: !!selectedProductId && !!coverageAmount && !!customerAge && currentStep === 2,
  });

  const generateMutation = useMutation({
    mutationFn: (data: QuoteRequest) => quoteService.generate(data),
    onSuccess: (res) => {
      toast.success('Quote generated successfully!');
      navigate(`/quotes/${res.data.data.id}`);
    },
    onError: () => {
      toast.error('Failed to generate quote');
    },
  });

  const canProceedStep0 = selectedProductId && Number(coverageAmount) > 0;
  const canProceedStep1 = selectedCustomerId && Number(customerAge) > 0;

  const handleNext = () => {
    if (currentStep === 0 && !canProceedStep0) {
      toast.error('Please select a product and enter coverage amount');
      return;
    }
    if (currentStep === 1 && !canProceedStep1) {
      toast.error('Please select a customer');
      return;
    }
    setCurrentStep((s) => Math.min(s + 1, steps.length - 1));
  };

  const handleBack = () => setCurrentStep((s) => Math.max(s - 1, 0));

  const handleGenerate = () => {
    if (!selectedProductId || !selectedCustomerId) return;
    generateMutation.mutate({
      customerId: selectedCustomerId,
      productId: selectedProductId,
      coverageAmount: Number(coverageAmount),
      policyDuration: Number(policyDuration),
      customerAge: Number(customerAge),
      hasRiders,
      hasAddOns,
      startDate: startDate || undefined,
    });
  };

  return (
    <div className="p-4 md:p-6 space-y-6">
      <div className="flex items-center gap-4">
        <Button variant="ghost" size="sm" onClick={() => navigate('/quotes')}>
          <ArrowLeft className="mr-1 h-4 w-4" /> Back
        </Button>
        <div>
          <h2 className="text-2xl font-semibold">Generate Quote</h2>
          <p className="text-sm text-muted-foreground">
            Create a new insurance quote for a customer
          </p>
        </div>
      </div>

      {/* Stepper */}
      <div className="flex items-center justify-center gap-2">
        {steps.map((step, i) => {
          const Icon = step.icon;
          const isActive = i === currentStep;
          const isDone = i < currentStep;
          return (
            <div key={step.id} className="flex items-center gap-2">
              {i > 0 && (
                <div className={`h-px w-8 sm:w-16 ${isDone ? 'bg-primary' : 'bg-border'}`} />
              )}
              <button
                type="button"
                onClick={() => i < currentStep && setCurrentStep(i)}
                className={`flex items-center gap-2 rounded-lg px-3 py-2 text-xs font-medium transition-colors ${
                  isActive
                    ? 'bg-primary text-primary-foreground'
                    : isDone
                    ? 'bg-primary/10 text-primary cursor-pointer'
                    : 'bg-muted text-muted-foreground'
                }`}
              >
                {isDone ? <Check className="h-3.5 w-3.5" /> : <Icon className="h-3.5 w-3.5" />}
                <span className="hidden sm:inline">{step.label}</span>
              </button>
            </div>
          );
        })}
      </div>

      {/* Step 1: Product & Coverage */}
      {currentStep === 0 && (
        <Card>
          <CardHeader>
            <CardTitle className="text-lg">Select Product & Coverage</CardTitle>
          </CardHeader>
          <CardContent className="space-y-6">
            {productsLoading ? (
              <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-3">
                {Array.from({ length: 5 }).map((_, i) => <Skeleton key={i} className="h-24" />)}
              </div>
            ) : (
              <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-3">
                {products?.map((product) => {
                  const Icon = categoryIcons[product.category] || Shield;
                  const colorClass = categoryColors[product.category] || '';
                  const isSelected = selectedProductId === product.id;
                  return (
                    <button
                      key={product.id}
                      type="button"
                      onClick={() => setSelectedProductId(product.id)}
                      className={`flex items-start gap-3 rounded-lg border p-4 text-left transition-colors ${
                        isSelected
                          ? 'border-primary bg-primary/5 ring-1 ring-primary'
                          : 'hover:bg-accent/50'
                      }`}
                    >
                      <div className={`rounded-lg p-2 ${colorClass}`}>
                        <Icon className="h-4 w-4" />
                      </div>
                      <div className="min-w-0 flex-1">
                        <p className="text-sm font-medium truncate">{product.productName}</p>
                        <p className="text-xs text-muted-foreground">{product.category}</p>
                        {product.basePremium && (
                          <p className="text-xs text-muted-foreground mt-1">
                            From ₹{Number(product.basePremium).toLocaleString('en-IN')}/yr
                          </p>
                        )}
                      </div>
                      {isSelected && <Check className="h-4 w-4 text-primary shrink-0" />}
                    </button>
                  );
                })}
              </div>
            )}

            {selectedProduct && (
              <>
                <Separator />
                <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
                  <div>
                    <Label>Coverage Amount (₹) *</Label>
                    <Input
                      type="number"
                      value={coverageAmount}
                      onChange={(e) => setCoverageAmount(e.target.value)}
                      min={selectedProduct.minCoverageAmount || 100000}
                      max={selectedProduct.maxCoverageAmount || 10000000}
                    />
                    {selectedProduct.minCoverageAmount && selectedProduct.maxCoverageAmount && (
                      <p className="text-xs text-muted-foreground mt-1">
                        Range: ₹{Number(selectedProduct.minCoverageAmount).toLocaleString('en-IN')} – ₹{Number(selectedProduct.maxCoverageAmount).toLocaleString('en-IN')}
                      </p>
                    )}
                  </div>
                  <div>
                    <Label>Policy Duration (years)</Label>
                    <Select value={policyDuration} onValueChange={setPolicyDuration}>
                      <SelectTrigger><SelectValue /></SelectTrigger>
                      <SelectContent>
                        <SelectItem value="1">1 Year</SelectItem>
                        <SelectItem value="2">2 Years</SelectItem>
                        <SelectItem value="3">3 Years</SelectItem>
                        <SelectItem value="5">5 Years</SelectItem>
                      </SelectContent>
                    </Select>
                  </div>
                  <div>
                    <Label>Start Date</Label>
                    <Input
                      type="date"
                      value={startDate}
                      onChange={(e) => setStartDate(e.target.value)}
                      min={new Date().toISOString().split('T')[0]}
                    />
                  </div>
                  <div className="flex items-center gap-3">
                    <Switch checked={hasRiders} onCheckedChange={setHasRiders} />
                    <Label className="cursor-pointer">Include Riders</Label>
                  </div>
                  <div className="flex items-center gap-3">
                    <Switch checked={hasAddOns} onCheckedChange={setHasAddOns} />
                    <Label className="cursor-pointer">Include Add-ons</Label>
                  </div>
                </div>
              </>
            )}
          </CardContent>
        </Card>
      )}

      {/* Step 2: Customer Selection */}
      {currentStep === 1 && (
        <Card>
          <CardHeader>
            <CardTitle className="text-lg">Select Customer</CardTitle>
          </CardHeader>
          <CardContent className="space-y-4">
            <div className="flex gap-2">
              <Input
                placeholder="Search customers by name or email..."
                value={customerSearch}
                onChange={(e) => setCustomerSearch(e.target.value)}
              />
            </div>

            {customersLoading ? (
              <div className="space-y-2">
                {Array.from({ length: 3 }).map((_, i) => <Skeleton key={i} className="h-16" />)}
              </div>
            ) : !customers || customers.content.length === 0 ? (
              <div className="text-center p-8">
                <p className="text-sm text-muted-foreground">No customers found. Register a customer first.</p>
                <Button variant="outline" className="mt-3" onClick={() => navigate('/customers/register')}>
                  Register Customer
                </Button>
              </div>
            ) : (
              <div className="space-y-2 max-h-80 overflow-y-auto">
                {customers.content.map((customer: CustomerListItem) => {
                  const isSelected = selectedCustomerId === customer.id;
                  return (
                    <button
                      key={customer.id}
                      type="button"
                      onClick={() => {
                        setSelectedCustomerId(customer.id);
                        if (customer.dateOfBirth) {
                          const age = Math.floor(
                            (Date.now() - new Date(customer.dateOfBirth).getTime()) / 31557600000
                          );
                          setCustomerAge(String(age));
                        }
                      }}
                      className={`flex items-center justify-between w-full rounded-lg border p-4 text-left transition-colors ${
                        isSelected
                          ? 'border-primary bg-primary/5 ring-1 ring-primary'
                          : 'hover:bg-accent/50'
                      }`}
                    >
                      <div>
                        <p className="text-sm font-medium">
                          {customer.firstName} {customer.lastName}
                        </p>
                        <p className="text-xs text-muted-foreground">
                          {customer.email} · {customer.mobileNumber}
                        </p>
                        <p className="text-xs text-muted-foreground font-mono mt-0.5">
                          {customer.customerId}
                        </p>
                      </div>
                      {isSelected && <Check className="h-4 w-4 text-primary" />}
                    </button>
                  );
                })}
              </div>
            )}

            {selectedCustomer && (
              <>
                <Separator />
                <div className="grid gap-4 sm:grid-cols-2">
                  <div>
                    <Label>Customer Age *</Label>
                    <Input
                      type="number"
                      value={customerAge}
                      onChange={(e) => setCustomerAge(e.target.value)}
                      min={18}
                      max={80}
                    />
                  </div>
                </div>
              </>
            )}
          </CardContent>
        </Card>
      )}

      {/* Step 3: Review & Generate */}
      {currentStep === 2 && (
        <div className="space-y-4">
          <Card>
            <CardHeader>
              <CardTitle className="text-lg">Quote Summary</CardTitle>
            </CardHeader>
            <CardContent>
              <div className="grid gap-6 sm:grid-cols-2">
                <div className="space-y-3">
                  <h4 className="text-sm font-semibold text-muted-foreground uppercase tracking-wider">Product</h4>
                  {selectedProduct && (
                    <div className="rounded-lg border p-3">
                      <div className="flex items-center gap-2 mb-1">
                        {(() => {
                          const Icon = categoryIcons[selectedProduct.category] || Shield;
                          return <Icon className="h-4 w-4" />;
                        })()}
                        <span className="font-medium">{selectedProduct.productName}</span>
                        <Badge variant="secondary" className={categoryColors[selectedProduct.category] || ''}>
                          {selectedProduct.category}
                        </Badge>
                      </div>
                      <div className="text-xs text-muted-foreground space-y-0.5 mt-2">
                        <p>Coverage: ₹{Number(coverageAmount).toLocaleString('en-IN')}</p>
                        <p>Duration: {policyDuration} year(s)</p>
                        {hasRiders && <p>Riders: Included</p>}
                        {hasAddOns && <p>Add-ons: Included</p>}
                      </div>
                    </div>
                  )}
                </div>

                <div className="space-y-3">
                  <h4 className="text-sm font-semibold text-muted-foreground uppercase tracking-wider">Customer</h4>
                  {selectedCustomer && (
                    <div className="rounded-lg border p-3">
                      <p className="font-medium">
                        {selectedCustomer.firstName} {selectedCustomer.lastName}
                      </p>
                      <p className="text-xs text-muted-foreground">{selectedCustomer.email}</p>
                      <p className="text-xs text-muted-foreground font-mono mt-1">{selectedCustomer.customerId}</p>
                      <p className="text-xs text-muted-foreground mt-1">Age: {customerAge} years</p>
                    </div>
                  )}
                </div>
              </div>
            </CardContent>
          </Card>

          <Card>
            <CardHeader>
              <CardTitle className="text-lg flex items-center gap-2">
                <Calculator className="h-5 w-5" /> Premium Breakdown
              </CardTitle>
            </CardHeader>
            <CardContent>
              {premiumLoading ? (
                <div className="space-y-2">
                  {Array.from({ length: 5 }).map((_, i) => <Skeleton key={i} className="h-6 w-full" />)}
                </div>
              ) : premiumPreview ? (
                <div className="space-y-2">
                  {[
                    ['Base Premium', premiumPreview.basePremium],
                    ['Age Loading', premiumPreview.ageLoading],
                    ['Risk Loading', premiumPreview.riskLoading],
                    ['Rider Premium', premiumPreview.riderPremium],
                    ['Add-on Charges', premiumPreview.addOnCharges],
                  ]
                    .filter(([, v]) => (v as number) > 0)
                    .map(([label, value]) => (
                      <div key={label as string} className="flex justify-between text-sm">
                        <span className="text-muted-foreground">{label}</span>
                        <span>₹{Number(value).toLocaleString('en-IN')}</span>
                      </div>
                    ))}

                  {premiumPreview.discount > 0 && (
                    <div className="flex justify-between text-sm text-emerald-600">
                      <span>Discount</span>
                      <span>-₹{Number(premiumPreview.discount).toLocaleString('en-IN')}</span>
                    </div>
                  )}

                  <Separator />
                  <div className="flex justify-between text-sm">
                    <span className="text-muted-foreground">Subtotal</span>
                    <span>₹{Number(premiumPreview.subtotal).toLocaleString('en-IN')}</span>
                  </div>
                  <div className="flex justify-between text-sm">
                    <span className="text-muted-foreground">GST ({premiumPreview.taxPercentage}%)</span>
                    <span>₹{Number(premiumPreview.taxAmount).toLocaleString('en-IN')}</span>
                  </div>
                  <Separator />
                  <div className="flex justify-between font-semibold text-lg">
                    <span>Total Premium</span>
                    <span>₹{Number(premiumPreview.finalPremium).toLocaleString('en-IN')}</span>
                  </div>
                </div>
              ) : (
                <p className="text-sm text-muted-foreground">Calculating premium...</p>
              )}
            </CardContent>
          </Card>
        </div>
      )}

      {/* Navigation */}
      <div className="flex justify-between">
        <Button variant="outline" onClick={handleBack} disabled={currentStep === 0}>
          <ArrowLeft className="mr-1 h-4 w-4" /> Previous
        </Button>
        {currentStep < steps.length - 1 ? (
          <Button onClick={handleNext}>
            Next <ArrowRight className="ml-1 h-4 w-4" />
          </Button>
        ) : (
          <Button
            onClick={handleGenerate}
            disabled={generateMutation.isPending || !premiumPreview}
          >
            {generateMutation.isPending ? 'Generating...' : 'Generate Quote'}
          </Button>
        )}
      </div>
    </div>
  );
}
