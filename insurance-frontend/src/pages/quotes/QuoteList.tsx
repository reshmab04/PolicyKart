import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { useNavigate } from 'react-router-dom';
import {
  Search, Plus, FileText, Eye, ChevronLeft, ChevronRight,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardHeader } from '@/components/ui/card';
import { Input } from '@/components/ui/input';
import { Badge } from '@/components/ui/badge';
import {
  Table, TableBody, TableCell, TableHead, TableHeader, TableRow,
} from '@/components/ui/table';
import {
  Select, SelectContent, SelectItem, SelectTrigger, SelectValue,
} from '@/components/ui/select';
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

export default function QuoteList() {
  const navigate = useNavigate();
  const [page, setPage] = useState(0);
  const [statusFilter, setStatusFilter] = useState('ALL');

  const { data, isLoading } = useQuery({
    queryKey: ['quotes', page, statusFilter],
    queryFn: async () => {
      const params: Record<string, any> = { page, size: 10 };
      if (statusFilter !== 'ALL') params.status = statusFilter;
      const res = await quoteService.getAll(params);
      return res.data.data;
    },
  });

  return (
    <div className="p-4 md:p-6 space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-2xl font-semibold">Quotes</h2>
          <p className="text-sm text-muted-foreground">
            Generate and manage insurance quotes
          </p>
        </div>
        <Button onClick={() => navigate('/quotes/generate')}>
          <Plus className="mr-2 h-4 w-4" /> Generate Quote
        </Button>
      </div>

      <Card>
        <CardHeader className="pb-4">
          <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-end">
            <Select value={statusFilter} onValueChange={(v) => { setStatusFilter(v); setPage(0); }}>
              <SelectTrigger className="w-44">
                <SelectValue placeholder="Status" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="ALL">All Status</SelectItem>
                <SelectItem value="GENERATED">Generated</SelectItem>
                <SelectItem value="SUBMITTED">Submitted</SelectItem>
                <SelectItem value="PENDING_REVIEW">Pending Review</SelectItem>
                <SelectItem value="APPROVED">Approved</SelectItem>
                <SelectItem value="REJECTED">Rejected</SelectItem>
                <SelectItem value="EXPIRED">Expired</SelectItem>
                <SelectItem value="CONVERTED">Converted</SelectItem>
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
              <FileText className="h-12 w-12 text-muted-foreground/50" />
              <h3 className="mt-4 text-lg font-semibold">No quotes found</h3>
              <p className="mt-1 text-sm text-muted-foreground">
                Generate your first quote to get started
              </p>
              <Button className="mt-4" onClick={() => navigate('/quotes/generate')}>
                <Plus className="mr-2 h-4 w-4" /> Generate Quote
              </Button>
            </div>
          ) : (
            <>
              <Table>
                <TableHeader>
                  <TableRow>
                    <TableHead>Quote #</TableHead>
                    <TableHead>Customer</TableHead>
                    <TableHead className="hidden md:table-cell">Product</TableHead>
                    <TableHead className="hidden sm:table-cell">Coverage</TableHead>
                    <TableHead>Premium</TableHead>
                    <TableHead>Status</TableHead>
                    <TableHead className="hidden lg:table-cell">Created</TableHead>
                    <TableHead className="w-10"></TableHead>
                  </TableRow>
                </TableHeader>
                <TableBody>
                  {data.content.map((quote) => (
                    <TableRow
                      key={quote.id}
                      className="cursor-pointer hover:bg-accent/50"
                      onClick={() => navigate(`/quotes/${quote.id}`)}
                    >
                      <TableCell className="font-mono text-xs">
                        {quote.quoteNumber}
                      </TableCell>
                      <TableCell className="font-medium">
                        {quote.customerName}
                      </TableCell>
                      <TableCell className="hidden md:table-cell text-muted-foreground">
                        {quote.productName}
                      </TableCell>
                      <TableCell className="hidden sm:table-cell">
                        ₹{Number(quote.coverageAmount).toLocaleString('en-IN')}
                      </TableCell>
                      <TableCell className="font-medium">
                        ₹{Number(quote.finalPremium).toLocaleString('en-IN')}
                      </TableCell>
                      <TableCell>
                        <Badge variant="secondary" className={statusColors[quote.status] || ''}>
                          {quote.status.replace('_', ' ')}
                        </Badge>
                      </TableCell>
                      <TableCell className="hidden lg:table-cell text-muted-foreground text-xs">
                        {quote.createdDate
                          ? new Date(quote.createdDate).toLocaleDateString('en-IN')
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
