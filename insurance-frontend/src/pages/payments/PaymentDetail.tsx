import { useParams, useNavigate } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import {
  ArrowLeft, CreditCard, User, FileText, Receipt,
  CheckCircle, XCircle, Clock,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { paymentService } from '@/services/paymentService';

const statusConfig: Record<string, { color: string; icon: typeof CheckCircle }> = {
  SUCCESSFUL: { color: 'bg-emerald-500/10 text-emerald-700 dark:text-emerald-400', icon: CheckCircle },
  FAILED: { color: 'bg-red-500/10 text-red-700 dark:text-red-400', icon: XCircle },
  INITIATED: { color: 'bg-gray-500/10 text-gray-700 dark:text-gray-400', icon: Clock },
  PENDING: { color: 'bg-amber-500/10 text-amber-700 dark:text-amber-400', icon: Clock },
  CANCELLED: { color: 'bg-gray-500/10 text-gray-700 dark:text-gray-400', icon: XCircle },
  REFUNDED: { color: 'bg-teal-500/10 text-teal-700 dark:text-teal-400', icon: CheckCircle },
};

function InfoRow({ label, value }: { label: string; value: string | null | undefined }) {
  return (
    <div className="flex justify-between py-2 border-b last:border-b-0">
      <span className="text-sm text-muted-foreground">{label}</span>
      <span className="text-sm font-medium text-right">{value || '—'}</span>
    </div>
  );
}

export default function PaymentDetail() {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();

  const { data: payment, isLoading } = useQuery({
    queryKey: ['payment', id],
    queryFn: async () => {
      const res = await paymentService.getById(Number(id));
      return res.data.data;
    },
    enabled: !!id,
  });

  if (isLoading) {
    return (
      <div className="p-4 md:p-6 space-y-6">
        <Skeleton className="h-8 w-48" />
        <Skeleton className="h-64 w-full" />
      </div>
    );
  }

  if (!payment) {
    return (
      <div className="p-4 md:p-6">
        <p className="text-muted-foreground">Payment not found.</p>
      </div>
    );
  }

  const cfg = statusConfig[payment.status] || statusConfig.PENDING;
  const StatusIcon = cfg.icon;

  return (
    <div className="p-4 md:p-6 space-y-6">
      <div className="flex items-center gap-4">
        <Button variant="ghost" size="sm" onClick={() => navigate('/payments')}>
          <ArrowLeft className="mr-1 h-4 w-4" /> Back
        </Button>
      </div>

      {/* Header */}
      <div className="flex flex-col gap-2 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <div className="flex items-center gap-3">
            <h2 className="text-2xl font-semibold font-mono">{payment.paymentReference}</h2>
            <Badge variant="secondary" className={`text-sm ${cfg.color}`}>
              <StatusIcon className="mr-1 h-3 w-3" />
              {payment.status}
            </Badge>
          </div>
          <p className="text-sm text-muted-foreground mt-1">
            Invoice: {payment.invoiceNumber}
          </p>
        </div>
        <div className="text-right">
          <p className="text-sm text-muted-foreground">Total Paid</p>
          <p className="text-2xl font-bold">
            ₹{Number(payment.paymentAmount).toLocaleString('en-IN')}
          </p>
        </div>
      </div>

      {/* Amount Breakdown */}
      <Card>
        <CardHeader>
          <CardTitle className="text-base flex items-center gap-2">
            <Receipt className="h-4 w-4" /> Amount Breakdown
          </CardTitle>
        </CardHeader>
        <CardContent className="space-y-0">
          <InfoRow label="Premium Amount" value={`₹${Number(payment.premiumAmount).toLocaleString('en-IN')}`} />
          <InfoRow label="GST (18%)" value={`₹${Number(payment.taxAmount).toLocaleString('en-IN')}`} />
          <div className="flex justify-between py-2 border-t-2">
            <span className="text-sm font-semibold">Total</span>
            <span className="text-sm font-bold">₹{Number(payment.paymentAmount).toLocaleString('en-IN')}</span>
          </div>
        </CardContent>
      </Card>

      {/* Summary Cards */}
      <div className="grid gap-4 sm:grid-cols-2">
        <Card>
          <CardContent className="pt-4">
            <div className="flex items-center gap-2 mb-2">
              <User className="h-4 w-4 text-muted-foreground" />
              <span className="text-sm font-medium">Customer</span>
            </div>
            <p className="font-semibold">{payment.customerName}</p>
            <p className="text-xs text-muted-foreground">{payment.customerEmail}</p>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="pt-4">
            <div className="flex items-center gap-2 mb-2">
              <CreditCard className="h-4 w-4 text-muted-foreground" />
              <span className="text-sm font-medium">Payment Method</span>
            </div>
            <p className="font-semibold">
              {payment.paymentMethod
                ? payment.paymentMethod.replace(/_/g, ' ')
                : 'Not selected'}
            </p>
            {payment.policyNumber && (
              <p className="text-xs text-muted-foreground">
                Policy: {payment.policyNumber}
              </p>
            )}
          </CardContent>
        </Card>
      </div>

      {/* Transaction Details */}
      <Card>
        <CardHeader>
          <CardTitle className="text-base flex items-center gap-2">
            <FileText className="h-4 w-4" /> Transaction Details
          </CardTitle>
        </CardHeader>
        <CardContent className="space-y-0">
          <InfoRow label="Transaction Response" value={payment.transactionResponse} />
          <InfoRow label="Payment Date" value={payment.paymentDate ? new Date(payment.paymentDate).toLocaleString('en-IN') : null} />
          <InfoRow label="Created" value={new Date(payment.createdAt).toLocaleString('en-IN')} />
          {payment.failureReason && (
            <InfoRow label="Failure Reason" value={payment.failureReason} />
          )}
          {payment.refundAmount && (
            <>
              <InfoRow label="Refund Amount" value={`₹${Number(payment.refundAmount).toLocaleString('en-IN')}`} />
              <InfoRow label="Refund Date" value={payment.refundDate ? new Date(payment.refundDate).toLocaleString('en-IN') : null} />
            </>
          )}
        </CardContent>
      </Card>
    </div>
  );
}
