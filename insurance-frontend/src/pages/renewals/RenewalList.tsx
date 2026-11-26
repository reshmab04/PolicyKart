import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import {
  RefreshCw, ChevronLeft, ChevronRight, Check, X, Loader2,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardHeader } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import {
  Table, TableBody, TableCell, TableHead, TableHeader, TableRow,
} from '@/components/ui/table';
import {
  Select, SelectContent, SelectItem, SelectTrigger, SelectValue,
} from '@/components/ui/select';
import { Skeleton } from '@/components/ui/skeleton';
import { toast } from 'sonner';
import { renewalService } from '@/services/renewalService';

const statusColors: Record<string, string> = {
  UPCOMING: 'bg-blue-500/10 text-blue-700 dark:text-blue-400',
  INITIATED: 'bg-gray-500/10 text-gray-700 dark:text-gray-400',
  OFFER_GENERATED: 'bg-amber-500/10 text-amber-700 dark:text-amber-400',
  PENDING_CONFIRMATION: 'bg-amber-500/10 text-amber-700 dark:text-amber-400',
  PENDING_PAYMENT: 'bg-orange-500/10 text-orange-700 dark:text-orange-400',
  RENEWED: 'bg-emerald-500/10 text-emerald-700 dark:text-emerald-400',
  NOT_RENEWED: 'bg-red-500/10 text-red-700 dark:text-red-400',
  EXPIRED: 'bg-gray-500/10 text-gray-700 dark:text-gray-400',
};

export default function RenewalList() {
  const queryClient = useQueryClient();
  const [page, setPage] = useState(0);
  const [statusFilter, setStatusFilter] = useState('ALL');

  const { data, isLoading } = useQuery({
    queryKey: ['renewals', page, statusFilter],
    queryFn: async () => {
      const params: Record<string, any> = { page, size: 10 };
      if (statusFilter !== 'ALL') params.status = statusFilter;
      const res = await renewalService.getAll(params);
      return res.data.data;
    },
  });

  const confirmMutation = useMutation({
    mutationFn: (id: number) => renewalService.confirm(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['renewals'] });
      toast.success('Renewal confirmed! Policy has been renewed.');
    },
    onError: () => toast.error('Failed to confirm renewal'),
  });

  const declineMutation = useMutation({
    mutationFn: (id: number) => renewalService.decline(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['renewals'] });
      toast.success('Renewal declined.');
    },
    onError: () => toast.error('Failed to decline renewal'),
  });

  return (
    <div className="p-4 md:p-6 space-y-6">
      <div>
        <h2 className="text-2xl font-semibold">Renewals</h2>
        <p className="text-sm text-muted-foreground">
          Manage policy renewals and offers
        </p>
      </div>

      <Card>
        <CardHeader className="pb-4">
          <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-end">
            <Select value={statusFilter} onValueChange={(v) => { setStatusFilter(v); setPage(0); }}>
              <SelectTrigger className="w-52">
                <SelectValue placeholder="Status" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="ALL">All Status</SelectItem>
                <SelectItem value="OFFER_GENERATED">Offer Generated</SelectItem>
                <SelectItem value="RENEWED">Renewed</SelectItem>
                <SelectItem value="NOT_RENEWED">Not Renewed</SelectItem>
                <SelectItem value="EXPIRED">Expired</SelectItem>
              </SelectContent>
            </Select>
          </div>
        </CardHeader>
        <CardContent className="p-0">
          {isLoading ? (
            <div className="p-6 space-y-3">
              {Array.from({ length: 5 }).map((_, i) => (
                <Skeleton key={i} className="h-12 w-full" />
              ))}
            </div>
          ) : !data || data.content.length === 0 ? (
            <div className="flex flex-col items-center justify-center p-12 text-center">
              <RefreshCw className="h-12 w-12 text-muted-foreground/50" />
              <h3 className="mt-4 text-lg font-semibold">No renewals found</h3>
              <p className="mt-1 text-sm text-muted-foreground">
                Renewal offers will appear here when generated for active policies
              </p>
            </div>
          ) : (
            <>
              <Table>
                <TableHeader>
                  <TableRow>
                    <TableHead>Policy #</TableHead>
                    <TableHead>Customer</TableHead>
                    <TableHead className="hidden md:table-cell">Product</TableHead>
                    <TableHead className="hidden sm:table-cell">Previous</TableHead>
                    <TableHead className="hidden sm:table-cell">New Premium</TableHead>
                    <TableHead>Status</TableHead>
                    <TableHead className="hidden lg:table-cell">Expiry</TableHead>
                    <TableHead>Actions</TableHead>
                  </TableRow>
                </TableHeader>
                <TableBody>
                  {data.content.map((renewal) => (
                    <TableRow key={renewal.id}>
                      <TableCell className="font-mono text-xs">
                        {renewal.policyNumber}
                      </TableCell>
                      <TableCell className="font-medium">
                        {renewal.customerName}
                      </TableCell>
                      <TableCell className="hidden md:table-cell text-muted-foreground">
                        {renewal.productName}
                      </TableCell>
                      <TableCell className="hidden sm:table-cell text-muted-foreground">
                        ₹{Number(renewal.previousPremium).toLocaleString('en-IN')}
                      </TableCell>
                      <TableCell className="hidden sm:table-cell font-medium">
                        ₹{Number(renewal.renewalPremium).toLocaleString('en-IN')}
                        {renewal.discount > 0 && (
                          <span className="ml-1 text-xs text-emerald-600">
                            (-₹{Number(renewal.discount).toLocaleString('en-IN')})
                          </span>
                        )}
                      </TableCell>
                      <TableCell>
                        <Badge variant="secondary" className={statusColors[renewal.status] || ''}>
                          {renewal.status.replace(/_/g, ' ')}
                        </Badge>
                      </TableCell>
                      <TableCell className="hidden lg:table-cell text-muted-foreground text-xs">
                        {renewal.expiryDate
                          ? new Date(renewal.expiryDate).toLocaleDateString('en-IN')
                          : '—'}
                      </TableCell>
                      <TableCell>
                        {renewal.status === 'OFFER_GENERATED' && (
                          <div className="flex gap-1">
                            <Button
                              variant="ghost" size="sm"
                              className="text-emerald-600 hover:text-emerald-700"
                              disabled={confirmMutation.isPending}
                              onClick={(e) => { e.stopPropagation(); confirmMutation.mutate(renewal.id); }}
                            >
                              {confirmMutation.isPending ? (
                                <Loader2 className="h-4 w-4 animate-spin" />
                              ) : (
                                <Check className="h-4 w-4" />
                              )}
                            </Button>
                            <Button
                              variant="ghost" size="sm"
                              className="text-red-600 hover:text-red-700"
                              disabled={declineMutation.isPending}
                              onClick={(e) => { e.stopPropagation(); declineMutation.mutate(renewal.id); }}
                            >
                              <X className="h-4 w-4" />
                            </Button>
                          </div>
                        )}
                      </TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              </Table>

              <div className="flex items-center justify-between border-t px-4 py-3">
                <p className="text-xs text-muted-foreground">
                  Showing {data.number * data.size + 1}–
                  {Math.min((data.number + 1) * data.size, data.totalElements)} of{' '}
                  {data.totalElements}
                </p>
                <div className="flex gap-1">
                  <Button variant="outline" size="sm" disabled={page === 0} onClick={() => setPage(page - 1)}>
                    <ChevronLeft className="h-4 w-4" />
                  </Button>
                  <Button variant="outline" size="sm" disabled={page >= data.totalPages - 1} onClick={() => setPage(page + 1)}>
                    <ChevronRight className="h-4 w-4" />
                  </Button>
                </div>
              </div>
            </>
          )}
        </CardContent>
      </Card>
    </div>
  );
}
