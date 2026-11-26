import { useParams, useNavigate } from 'react-router-dom';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import {
  ArrowLeft, Shield, User, Package, FileText, Calendar,
  CreditCard, Loader2, Download,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { toast } from 'sonner';
import { policyService } from '@/services/policyService';
import { paymentService } from '@/services/paymentService';

const statusColors: Record<string, string> = {
  PENDING_ISSUANCE: 'bg-gray-500/10 text-gray-700 dark:text-gray-400',
  ACTIVE: 'bg-emerald-500/10 text-emerald-700 dark:text-emerald-400',
  PENDING_PAYMENT: 'bg-amber-500/10 text-amber-700 dark:text-amber-400',
  SUSPENDED: 'bg-orange-500/10 text-orange-700 dark:text-orange-400',
  CANCELLED: 'bg-red-500/10 text-red-700 dark:text-red-400',
  EXPIRED: 'bg-gray-500/10 text-gray-700 dark:text-gray-400',
  RENEWED: 'bg-teal-500/10 text-teal-700 dark:text-teal-400',
};

function InfoRow({ label, value }: { label: string; value: string | null | undefined }) {
  return (
    <div className="flex justify-between py-2 border-b last:border-b-0">
      <span className="text-sm text-muted-foreground">{label}</span>
      <span className="text-sm font-medium text-right">{value || '—'}</span>
    </div>
  );
}

export default function PolicyDetail() {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const queryClient = useQueryClient();

  const { data: policy, isLoading } = useQuery({
    queryKey: ['policy', id],
    queryFn: async () => {
      const res = await policyService.getById(Number(id));
      return res.data.data;
    },
    enabled: !!id,
  });

  const { data: payments } = useQuery({
    queryKey: ['policy-payments', id],
    queryFn: async () => {
      const res = await paymentService.getByPolicy(Number(id));
      return res.data.data;
    },
    enabled: !!id,
  });

  const payMutation = useMutation({
    mutationFn: async () => {
      const initRes = await paymentService.initiate({
        policyId: Number(id),
        paymentMethod: 'UPI',
      });
      const paymentId = initRes.data.data.id;
      return paymentService.process(paymentId);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['policy', id] });
      queryClient.invalidateQueries({ queryKey: ['policy-payments', id] });
      queryClient.invalidateQueries({ queryKey: ['policies'] });
      toast.success('Payment processed! Policy is now active.');
    },
    onError: () => {
      toast.error('Payment failed');
    },
  });

  if (isLoading) {
    return (
      <div className="p-4 md:p-6 space-y-6">
        <Skeleton className="h-8 w-48" />
        <Skeleton className="h-64 w-full" />
      </div>
    );
  }

  if (!policy) {
    return (
      <div className="p-4 md:p-6">
        <p className="text-muted-foreground">Policy not found.</p>
      </div>
    );
  }

  return (
    <div className="p-4 md:p-6 space-y-6">
      <div className="flex items-center gap-4">
        <Button variant="ghost" size="sm" onClick={() => navigate('/policies')}>
          <ArrowLeft className="mr-1 h-4 w-4" /> Back
        </Button>
      </div>

      {/* Header */}
      <div className="flex flex-col gap-2 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <div className="flex items-center gap-3">
            <h2 className="text-2xl font-semibold font-mono">{policy.policyNumber}</h2>
            <Button
              variant="outline"
              size="sm"
              onClick={async () => {
                try {
                  const res = await policyService.downloadDocument(Number(id));
                  const url = window.URL.createObjectURL(new Blob([res.data]));
                  const a = document.createElement('a');
                  a.href = url;
                  a.download = `Policy_${policy.policyNumber}.txt`;
                  a.click();
                  window.URL.revokeObjectURL(url);
                } catch {
                  toast.error('Failed to download document');
                }
              }}
            >
              <Download className="mr-1 h-3.5 w-3.5" /> Download
            </Button>
            <Badge variant="secondary" className={`text-sm ${statusColors[policy.status] || ''}`}>
              {policy.status.replace(/_/g, ' ')}
            </Badge>
          </div>
          <p className="text-sm text-muted-foreground mt-1">
            Issued {policy.issueDate ? new Date(policy.issueDate).toLocaleDateString('en-IN', {
              year: 'numeric', month: 'long', day: 'numeric',
            }) : '—'}
          </p>
        </div>
        <div className="text-right">
          <p className="text-sm text-muted-foreground">Annual Premium</p>
          <p className="text-2xl font-bold">
            ₹{Number(policy.premiumAmount).toLocaleString('en-IN')}
          </p>
        </div>
      </div>

      {/* Pay Now Banner */}
      {policy.status === 'PENDING_PAYMENT' && (
        <Card className="border-amber-500/30 bg-amber-500/5">
          <CardContent className="pt-4 flex flex-col sm:flex-row items-center justify-between gap-4">
            <div className="flex items-center gap-3">
              <CreditCard className="h-5 w-5 text-amber-600" />
              <div>
                <p className="font-semibold">Payment Required</p>
                <p className="text-sm text-muted-foreground">
                  Complete payment to activate your policy
                </p>
              </div>
            </div>
            <Button onClick={() => navigate(`/payments/gateway?policyId=${id}`)}>
              <CreditCard className="mr-2 h-4 w-4" />
              Pay Now
            </Button>
          </CardContent>
        </Card>
      )}

      {/* Summary Cards */}
      <div className="grid gap-4 sm:grid-cols-3">
        <Card>
          <CardContent className="pt-4">
            <div className="flex items-center gap-2 mb-2">
              <User className="h-4 w-4 text-muted-foreground" />
              <span className="text-sm font-medium">Customer</span>
            </div>
            <p className="font-semibold">{policy.customerName}</p>
            <p className="text-xs text-muted-foreground">{policy.customerEmail}</p>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="pt-4">
            <div className="flex items-center gap-2 mb-2">
              <Package className="h-4 w-4 text-muted-foreground" />
              <span className="text-sm font-medium">Product</span>
            </div>
            <p className="font-semibold">{policy.planName}</p>
            <p className="text-xs text-muted-foreground">{policy.productCategory}</p>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="pt-4">
            <div className="flex items-center gap-2 mb-2">
              <Shield className="h-4 w-4 text-muted-foreground" />
              <span className="text-sm font-medium">Coverage</span>
            </div>
            <p className="font-semibold">₹{Number(policy.coverageAmount).toLocaleString('en-IN')}</p>
            <p className="text-xs text-muted-foreground">{policy.policyDuration} year(s)</p>
          </CardContent>
        </Card>
      </div>

      {/* Policy Details */}
      <Card>
        <CardHeader>
          <CardTitle className="text-base flex items-center gap-2">
            <Calendar className="h-4 w-4" /> Policy Details
          </CardTitle>
        </CardHeader>
        <CardContent className="space-y-0">
          <InfoRow label="Policy Type" value={policy.policyType} />
          <InfoRow label="Start Date" value={policy.startDate ? new Date(policy.startDate).toLocaleDateString('en-IN') : null} />
          <InfoRow label="End Date" value={policy.endDate ? new Date(policy.endDate).toLocaleDateString('en-IN') : null} />
          <InfoRow label="Application #" value={policy.applicationNumber} />
          <InfoRow label="Quote #" value={policy.quoteNumber} />
          <InfoRow label="Version" value={String(policy.policyVersion)} />
        </CardContent>
      </Card>

      {/* Payment History */}
      <Card>
        <CardHeader>
          <CardTitle className="text-base flex items-center gap-2">
            <CreditCard className="h-4 w-4" /> Payment History
          </CardTitle>
        </CardHeader>
        <CardContent>
          {!payments || payments.content.length === 0 ? (
            <p className="text-sm text-muted-foreground text-center py-4">No payments yet</p>
          ) : (
            <div className="space-y-3">
              {payments.content.map((payment) => (
                <div key={payment.id} className="flex items-center justify-between py-2 border-b last:border-b-0">
                  <div>
                    <p className="text-sm font-mono">{payment.paymentReference}</p>
                    <p className="text-xs text-muted-foreground">
                      {payment.paymentMethod} — {payment.invoiceNumber}
                    </p>
                  </div>
                  <div className="text-right">
                    <p className="text-sm font-semibold">₹{Number(payment.paymentAmount).toLocaleString('en-IN')}</p>
                    <Badge variant="secondary" className={
                      payment.status === 'SUCCESSFUL' ? 'bg-emerald-500/10 text-emerald-700 dark:text-emerald-400' :
                      payment.status === 'FAILED' ? 'bg-red-500/10 text-red-700 dark:text-red-400' :
                      'bg-amber-500/10 text-amber-700 dark:text-amber-400'
                    }>
                      {payment.status}
                    </Badge>
                  </div>
                </div>
              ))}
            </div>
          )}
        </CardContent>
      </Card>
    </div>
  );
}
