import { useState } from 'react';
import { useSearchParams, useNavigate } from 'react-router-dom';
import { useMutation, useQuery } from '@tanstack/react-query';
import {
  CreditCard, Banknote, Smartphone, ArrowLeft, Shield,
  CheckCircle, AlertCircle, Loader2,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardHeader, CardTitle, CardDescription } from '@/components/ui/card';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { RadioGroup, RadioGroupItem } from '@/components/ui/radio-group';
import { Separator } from '@/components/ui/separator';
import { Badge } from '@/components/ui/badge';
import { paymentService } from '@/services/paymentService';
import { policyService } from '@/services/policyService';
import { toast } from 'sonner';

type PaymentMethod = 'CREDIT_CARD' | 'DEBIT_CARD' | 'NET_BANKING' | 'UPI';

const methods: { value: PaymentMethod; label: string; icon: typeof CreditCard }[] = [
  { value: 'CREDIT_CARD', label: 'Credit Card', icon: CreditCard },
  { value: 'DEBIT_CARD', label: 'Debit Card', icon: CreditCard },
  { value: 'NET_BANKING', label: 'Net Banking', icon: Banknote },
  { value: 'UPI', label: 'UPI', icon: Smartphone },
];

type Step = 'select' | 'details' | 'processing' | 'success' | 'failed';

export default function MockPaymentGateway() {
  const [params] = useSearchParams();
  const navigate = useNavigate();
  const policyId = Number(params.get('policyId'));

  const [step, setStep] = useState<Step>('select');
  const [method, setMethod] = useState<PaymentMethod>('CREDIT_CARD');
  const [paymentId, setPaymentId] = useState<number | null>(null);

  const { data: policy } = useQuery({
    queryKey: ['policy', policyId],
    queryFn: async () => {
      const res = await policyService.getById(policyId);
      return res.data.data;
    },
    enabled: !!policyId,
  });

  const initiateMutation = useMutation({
    mutationFn: () => paymentService.initiate({ policyId, paymentMethod: method }),
    onSuccess: (res) => {
      setPaymentId(res.data.data.id);
      setStep('details');
    },
    onError: (err: any) => {
      toast.error(err.response?.data?.message || 'Failed to initiate payment');
    },
  });

  const processMutation = useMutation({
    mutationFn: () => paymentService.process(paymentId!),
    onSuccess: () => {
      setStep('success');
    },
    onError: () => {
      setStep('failed');
    },
  });

  const handleProceed = () => {
    initiateMutation.mutate();
  };

  const handlePay = () => {
    setStep('processing');
    setTimeout(() => {
      processMutation.mutate();
    }, 2000);
  };

  if (!policyId) {
    return (
      <div className="p-4 md:p-6">
        <p className="text-muted-foreground">No policy selected for payment.</p>
        <Button variant="ghost" className="mt-4" onClick={() => navigate('/policies')}>
          Go to Policies
        </Button>
      </div>
    );
  }

  return (
    <div className="p-4 md:p-6 max-w-2xl mx-auto space-y-6">
      <div className="flex items-center gap-4">
        <Button variant="ghost" size="icon" onClick={() => navigate(-1)}>
          <ArrowLeft className="h-4 w-4" />
        </Button>
        <div>
          <h2 className="text-2xl font-semibold">Payment Gateway</h2>
          <div className="flex items-center gap-2 mt-0.5">
            <Badge variant="outline" className="text-xs">SANDBOX</Badge>
            <span className="text-xs text-muted-foreground">
              Mock payment — no real charges
            </span>
          </div>
        </div>
      </div>

      {policy && (
        <Card>
          <CardContent className="flex items-center justify-between py-4">
            <div>
              <p className="text-sm text-muted-foreground">Policy</p>
              <p className="font-semibold">{policy.policyNumber}</p>
              <p className="text-xs text-muted-foreground">{policy.productName}</p>
            </div>
            <div className="text-right">
              <p className="text-sm text-muted-foreground">Amount Due</p>
              <p className="text-xl font-bold">
                ₹{Number(policy.premiumAmount).toLocaleString('en-IN')}
              </p>
            </div>
          </CardContent>
        </Card>
      )}

      {step === 'select' && (
        <Card>
          <CardHeader>
            <CardTitle>Select Payment Method</CardTitle>
            <CardDescription>Choose how you would like to pay</CardDescription>
          </CardHeader>
          <CardContent className="space-y-4">
            <RadioGroup value={method} onValueChange={(v) => setMethod(v as PaymentMethod)}>
              {methods.map((m) => (
                <label
                  key={m.value}
                  className="flex items-center gap-3 rounded-lg border p-4 cursor-pointer hover:bg-accent/50 transition-colors has-[data-state=checked]:border-primary has-[data-state=checked]:bg-primary/5"
                >
                  <RadioGroupItem value={m.value} />
                  <m.icon className="h-5 w-5 text-muted-foreground" />
                  <span className="font-medium text-sm">{m.label}</span>
                </label>
              ))}
            </RadioGroup>
            <Separator />
            <div className="flex justify-end">
              <Button onClick={handleProceed} disabled={initiateMutation.isPending}>
                {initiateMutation.isPending ? 'Initiating...' : 'Proceed'}
              </Button>
            </div>
          </CardContent>
        </Card>
      )}

      {step === 'details' && (
        <Card>
          <CardHeader>
            <CardTitle>
              {method === 'UPI' ? 'Enter UPI ID' : method === 'NET_BANKING' ? 'Select Bank' : 'Card Details'}
            </CardTitle>
            <CardDescription>This is a mock gateway — enter any test values</CardDescription>
          </CardHeader>
          <CardContent className="space-y-4">
            {(method === 'CREDIT_CARD' || method === 'DEBIT_CARD') && (
              <>
                <div className="space-y-2">
                  <Label>Card Number</Label>
                  <Input placeholder="4111 1111 1111 1111" defaultValue="4111 1111 1111 1111" />
                </div>
                <div className="grid grid-cols-2 gap-4">
                  <div className="space-y-2">
                    <Label>Expiry</Label>
                    <Input placeholder="MM/YY" defaultValue="12/28" />
                  </div>
                  <div className="space-y-2">
                    <Label>CVV</Label>
                    <Input placeholder="123" defaultValue="123" type="password" />
                  </div>
                </div>
                <div className="space-y-2">
                  <Label>Cardholder Name</Label>
                  <Input placeholder="Name on card" defaultValue="Test User" />
                </div>
              </>
            )}
            {method === 'UPI' && (
              <div className="space-y-2">
                <Label>UPI ID</Label>
                <Input placeholder="user@upi" defaultValue="testuser@ybl" />
              </div>
            )}
            {method === 'NET_BANKING' && (
              <div className="space-y-2">
                <Label>Bank</Label>
                <Input placeholder="Bank name" defaultValue="Test Bank" disabled />
                <p className="text-xs text-muted-foreground">
                  You would be redirected to your bank's portal in a real payment
                </p>
              </div>
            )}

            <div className="flex items-center gap-2 rounded-lg bg-muted/50 px-3 py-2 text-xs text-muted-foreground">
              <Shield className="h-3.5 w-3.5" />
              <span>Your payment is secure — 256-bit SSL encryption (simulated)</span>
            </div>

            <Separator />
            <div className="flex justify-between items-center">
              <Button variant="ghost" onClick={() => setStep('select')}>Back</Button>
              <Button onClick={handlePay}>
                Pay ₹{policy ? Number(policy.finalPremium).toLocaleString('en-IN') : '—'}
              </Button>
            </div>
          </CardContent>
        </Card>
      )}

      {step === 'processing' && (
        <Card>
          <CardContent className="flex flex-col items-center justify-center py-16">
            <Loader2 className="h-12 w-12 animate-spin text-primary" />
            <h3 className="mt-4 text-lg font-semibold">Processing Payment...</h3>
            <p className="mt-1 text-sm text-muted-foreground">
              Please wait while we process your payment
            </p>
          </CardContent>
        </Card>
      )}

      {step === 'success' && (
        <Card>
          <CardContent className="flex flex-col items-center justify-center py-16">
            <div className="rounded-full bg-emerald-500/10 p-4">
              <CheckCircle className="h-12 w-12 text-emerald-600" />
            </div>
            <h3 className="mt-4 text-lg font-semibold">Payment Successful!</h3>
            <p className="mt-1 text-sm text-muted-foreground">
              Your payment has been processed successfully
            </p>
            <div className="mt-6 flex gap-3">
              <Button variant="outline" onClick={() => navigate('/payments')}>
                View Payments
              </Button>
              <Button onClick={() => navigate(`/policies/${policyId}`)}>
                View Policy
              </Button>
            </div>
          </CardContent>
        </Card>
      )}

      {step === 'failed' && (
        <Card>
          <CardContent className="flex flex-col items-center justify-center py-16">
            <div className="rounded-full bg-red-500/10 p-4">
              <AlertCircle className="h-12 w-12 text-red-600" />
            </div>
            <h3 className="mt-4 text-lg font-semibold">Payment Failed</h3>
            <p className="mt-1 text-sm text-muted-foreground">
              Something went wrong. Please try again.
            </p>
            <div className="mt-6 flex gap-3">
              <Button variant="outline" onClick={() => navigate('/policies')}>
                Back to Policies
              </Button>
              <Button onClick={() => setStep('select')}>
                Retry Payment
              </Button>
            </div>
          </CardContent>
        </Card>
      )}
    </div>
  );
}
