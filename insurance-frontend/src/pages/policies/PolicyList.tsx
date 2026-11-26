import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { useNavigate } from 'react-router-dom';
import {
  Shield, Eye, ChevronLeft, ChevronRight,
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
import { policyService } from '@/services/policyService';

const statusColors: Record<string, string> = {
  PENDING_ISSUANCE: 'bg-gray-500/10 text-gray-700 dark:text-gray-400',
  ACTIVE: 'bg-emerald-500/10 text-emerald-700 dark:text-emerald-400',
  PENDING_PAYMENT: 'bg-amber-500/10 text-amber-700 dark:text-amber-400',
  SUSPENDED: 'bg-orange-500/10 text-orange-700 dark:text-orange-400',
  CANCELLED: 'bg-red-500/10 text-red-700 dark:text-red-400',
  EXPIRED: 'bg-gray-500/10 text-gray-700 dark:text-gray-400',
  RENEWED: 'bg-teal-500/10 text-teal-700 dark:text-teal-400',
};

const paymentColors: Record<string, string> = {
  PENDING: 'bg-amber-500/10 text-amber-700 dark:text-amber-400',
  PAID: 'bg-emerald-500/10 text-emerald-700 dark:text-emerald-400',
  OVERDUE: 'bg-red-500/10 text-red-700 dark:text-red-400',
  PARTIAL: 'bg-orange-500/10 text-orange-700 dark:text-orange-400',
};

export default function PolicyList() {
  const navigate = useNavigate();
  const [page, setPage] = useState(0);
  const [statusFilter, setStatusFilter] = useState('ALL');

  const { data, isLoading } = useQuery({
    queryKey: ['policies', page, statusFilter],
    queryFn: async () => {
      const params: Record<string, any> = { page, size: 10 };
      if (statusFilter !== 'ALL') params.status = statusFilter;
      const res = await policyService.getAll(params);
      return res.data.data;
    },
  });

  return (
    <div className="p-4 md:p-6 space-y-6">
      <div>
        <h2 className="text-2xl font-semibold">Policies</h2>
        <p className="text-sm text-muted-foreground">
          Manage issued insurance policies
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
                <SelectItem value="ACTIVE">Active</SelectItem>
                <SelectItem value="PENDING_PAYMENT">Pending Payment</SelectItem>
                <SelectItem value="SUSPENDED">Suspended</SelectItem>
                <SelectItem value="CANCELLED">Cancelled</SelectItem>
                <SelectItem value="EXPIRED">Expired</SelectItem>
                <SelectItem value="RENEWED">Renewed</SelectItem>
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
              <Shield className="h-12 w-12 text-muted-foreground/50" />
              <h3 className="mt-4 text-lg font-semibold">No policies found</h3>
              <p className="mt-1 text-sm text-muted-foreground">
                Policies will appear here after approved applications are issued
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
                    <TableHead className="hidden sm:table-cell">Premium</TableHead>
                    <TableHead>Payment</TableHead>
                    <TableHead>Status</TableHead>
                    <TableHead className="hidden lg:table-cell">Valid Until</TableHead>
                    <TableHead className="w-10"></TableHead>
                  </TableRow>
                </TableHeader>
                <TableBody>
                  {data.content.map((policy) => (
                    <TableRow
                      key={policy.id}
                      className="cursor-pointer hover:bg-accent/50"
                      onClick={() => navigate(`/policies/${policy.id}`)}
                    >
                      <TableCell className="font-mono text-xs">
                        {policy.policyNumber}
                      </TableCell>
                      <TableCell className="font-medium">
                        {policy.customerName}
                      </TableCell>
                      <TableCell className="hidden md:table-cell text-muted-foreground">
                        {policy.productName}
                      </TableCell>
                      <TableCell className="hidden sm:table-cell font-medium">
                        ₹{Number(policy.premiumAmount).toLocaleString('en-IN')}
                      </TableCell>
                      <TableCell>
                        <Badge variant="secondary" className={paymentColors[policy.paymentStatus] || ''}>
                          {policy.paymentStatus}
                        </Badge>
                      </TableCell>
                      <TableCell>
                        <Badge variant="secondary" className={statusColors[policy.status] || ''}>
                          {policy.status.replace(/_/g, ' ')}
                        </Badge>
                      </TableCell>
                      <TableCell className="hidden lg:table-cell text-muted-foreground text-xs">
                        {policy.endDate
                          ? new Date(policy.endDate).toLocaleDateString('en-IN')
                          : '—'}
                      </TableCell>
                      <TableCell>
                        <Button variant="ghost" size="sm">
                          <Eye className="h-4 w-4" />
                        </Button>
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
