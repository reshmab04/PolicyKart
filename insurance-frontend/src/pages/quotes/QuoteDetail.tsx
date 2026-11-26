import { useParams, useNavigate } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import {
  ArrowLeft, FileText, User, Package, Calendar, Shield,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Separator } from '@/components/ui/separator';
import { Skeleton } from '@/components/ui/skeleton';
import { quoteService } from '@/services/quoteService';

const statusColors: Record<string, string> = {
  DRAFT: 'bg-gray-500/10 text-gray-700 dark:text-gray-400',
  GENERATED: 'bg-blue-500/10 text-blue-700 dark:text-blue-400',
  SUBMITTED: 'bg-violet-500/10 text-violet-700 dark:text-violet-400',
  PENDING_REVIEW: 'bg-amber-500/10 text-amber-700 dark:text-amber-400',
  APPROVED: 'bg-emerald-500/10 text-emerald-700 dark:text-emerald-400',
  REJECTED: 'bg-red-500/10 text-red-700 dark:text-red-400',
  EXPIRED: 'bg-gray-500/10 text-gray-700 dark:text-gray-400',
  CONVERTED: 'bg-teal-500/10 text-teal-700 dark:text-teal-400',
};

export default function QuoteDetail() {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();

  const { data: quote, isLoading } = useQuery({
    queryKey: ['quote', id],
    queryFn: async () => {
      const res = await quoteService.getById(Number(id));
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

  if (!quote) {
    return (
      <div className="p-4 md:p-6">
        <p className="text-muted-foreground">Quote not found.</p>
      </div>
    );
  }

  return (
    <div className="p-4 md:p-6 space-y-6">
      <div className="flex items-center gap-4">
        <Button variant="ghost" size="sm" onClick={() => navigate('/quotes')}>
          <ArrowLeft className="mr-1 h-4 w-4" /> Back
        </Button>
        <div className="flex-1">
          <div className="flex items-center gap-3">
            <h2 className="text-2xl font-semibold font-mono">{quote.quoteNumber}</h2>
            <Badge variant="secondary" className={statusColors[quote.status] || ''}>
              {quote.status.replace('_', ' ')}
            </Badge>
          </div>
          <p className="text-sm text-muted-foreground">
            Generated on {quote.createdDate ? new Date(quote.createdDate).toLocaleDateString('en-IN', {
              year: 'numeric', month: 'long', day: 'numeric',
            }) : '—'}
          </p>
        </div>
        <div className="text-right">
          <p className="text-xs text-muted-foreground">Total Premium</p>
          <p className="text-2xl font-bold">₹{Number(quote.finalPremium).toLocaleString('en-IN')}</p>
        </div>
      </div>

      <div className="grid gap-4 lg:grid-cols-2">
        {/* Customer Info */}
        <Card>
          <CardHeader className="pb-3">
            <CardTitle className="text-sm font-semibold flex items-center gap-2">
              <User className="h-4 w-4" /> Customer Details
            </CardTitle>
          </CardHeader>
          <CardContent>
            <div className="grid gap-3 sm:grid-cols-2">
              <div>
                <p className="text-xs text-muted-foreground">Name</p>
                <p className="text-sm font-medium">{quote.customerName}</p>
              </div>
              <div>
                <p className="text-xs text-muted-foreground">Email</p>
                <p className="text-sm">{quote.customerEmail}</p>
              </div>
              <div>
                <p className="text-xs text-muted-foreground">Age</p>
                <p className="text-sm">{quote.customerAge} years</p>
              </div>
            </div>
          </CardContent>
        </Card>

        {/* Product Info */}
        <Card>
          <CardHeader className="pb-3">
            <CardTitle className="text-sm font-semibold flex items-center gap-2">
              <Package className="h-4 w-4" /> Product Details
            </CardTitle>
          </CardHeader>
          <CardContent>
            <div className="grid gap-3 sm:grid-cols-2">
              <div>
                <p className="text-xs text-muted-foreground">Product</p>
                <p className="text-sm font-medium">{quote.productName}</p>
              </div>
              <div>
                <p className="text-xs text-muted-foreground">Category</p>
                <Badge variant="secondary">{quote.productCategory}</Badge>
              </div>
              <div>
                <p className="text-xs text-muted-foreground">Coverage Amount</p>
                <p className="text-sm font-medium">₹{Number(quote.coverageAmount).toLocaleString('en-IN')}</p>
              </div>
              <div>
                <p className="text-xs text-muted-foreground">Duration</p>
                <p className="text-sm">{quote.policyDuration} year(s)</p>
              </div>
            </div>
          </CardContent>
        </Card>
      </div>

      {/* Policy Period */}
      <Card>
        <CardHeader className="pb-3">
          <CardTitle className="text-sm font-semibold flex items-center gap-2">
            <Calendar className="h-4 w-4" /> Policy Period
          </CardTitle>
        </CardHeader>
        <CardContent>
          <div className="grid gap-3 sm:grid-cols-3">
            <div>
              <p className="text-xs text-muted-foreground">Start Date</p>
              <p className="text-sm">{quote.startDate ? new Date(quote.startDate).toLocaleDateString('en-IN') : '—'}</p>
            </div>
            <div>
              <p className="text-xs text-muted-foreground">End Date</p>
              <p className="text-sm">{quote.endDate ? new Date(quote.endDate).toLocaleDateString('en-IN') : '—'}</p>
            </div>
            <div>
              <p className="text-xs text-muted-foreground">Quote Expiry</p>
              <p className="text-sm">{quote.expiryDate ? new Date(quote.expiryDate).toLocaleDateString('en-IN') : '—'}</p>
            </div>
          </div>
        </CardContent>
      </Card>

      {/* Premium Breakdown */}
      <Card>
        <CardHeader className="pb-3">
          <CardTitle className="text-sm font-semibold flex items-center gap-2">
            <Shield className="h-4 w-4" /> Premium Breakdown
          </CardTitle>
        </CardHeader>
        <CardContent>
          <div className="max-w-md space-y-2">
            {[
              ['Base Premium', quote.basePremium],
              ['Age Loading', quote.ageLoading],
              ['Risk Loading', quote.riskLoading],
              ['Rider Premium', quote.riderPremium],
              ['Add-on Charges', quote.addOnCharges],
            ]
              .filter(([, v]) => Number(v) > 0)
              .map(([label, value]) => (
                <div key={label as string} className="flex justify-between text-sm">
                  <span className="text-muted-foreground">{label}</span>
                  <span>₹{Number(value).toLocaleString('en-IN')}</span>
                </div>
              ))}

            {Number(quote.discount) > 0 && (
              <div className="flex justify-between text-sm text-emerald-600">
                <span>Discount</span>
                <span>-₹{Number(quote.discount).toLocaleString('en-IN')}</span>
              </div>
            )}

            <Separator />
            <div className="flex justify-between text-sm">
              <span className="text-muted-foreground">Tax</span>
              <span>₹{Number(quote.taxAmount).toLocaleString('en-IN')}</span>
            </div>
            <Separator />
            <div className="flex justify-between font-semibold text-lg">
              <span>Total Premium</span>
              <span>₹{Number(quote.finalPremium).toLocaleString('en-IN')}</span>
            </div>
          </div>
        </CardContent>
      </Card>

      {/* Actions */}
      {quote.status === 'GENERATED' && (
        <div className="flex gap-3 justify-end">
          <Button variant="outline" onClick={() => navigate('/quotes')}>
            Back to Quotes
          </Button>
          <Button onClick={() => navigate(`/applications/submit?quoteId=${quote.id}`)}>
            Proceed to Application
          </Button>
        </div>
      )}
    </div>
  );
}
