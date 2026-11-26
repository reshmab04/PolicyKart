import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { useNavigate } from 'react-router-dom';
import {
  Shield, Eye, ChevronLeft, ChevronRight, AlertTriangle,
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
import { underwritingService } from '@/services/applicationService';

const priorityColors: Record<string, string> = {
  LOW: 'bg-blue-500/10 text-blue-700 dark:text-blue-400',
  MEDIUM: 'bg-amber-500/10 text-amber-700 dark:text-amber-400',
  HIGH: 'bg-orange-500/10 text-orange-700 dark:text-orange-400',
  CRITICAL: 'bg-red-500/10 text-red-700 dark:text-red-400',
};

const statusColors: Record<string, string> = {
  PENDING: 'bg-amber-500/10 text-amber-700 dark:text-amber-400',
  IN_PROGRESS: 'bg-blue-500/10 text-blue-700 dark:text-blue-400',
  DOCUMENTS_REQUESTED: 'bg-orange-500/10 text-orange-700 dark:text-orange-400',
  APPROVED: 'bg-emerald-500/10 text-emerald-700 dark:text-emerald-400',
  REJECTED: 'bg-red-500/10 text-red-700 dark:text-red-400',
  ESCALATED: 'bg-violet-500/10 text-violet-700 dark:text-violet-400',
};

export default function UnderwriterQueue() {
  const navigate = useNavigate();
  const [page, setPage] = useState(0);
  const [statusFilter, setStatusFilter] = useState('ALL');

  const { data, isLoading } = useQuery({
    queryKey: ['reviews', page, statusFilter],
    queryFn: async () => {
      const params: Record<string, any> = { page, size: 10 };
      if (statusFilter !== 'ALL') params.status = statusFilter;
      const res = await underwritingService.getReviews(params);
      return res.data.data;
    },
  });

  return (
    <div className="p-4 md:p-6 space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-2xl font-semibold">Underwriting Queue</h2>
          <p className="text-sm text-muted-foreground">
            Review and assess insurance applications
          </p>
        </div>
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
                <SelectItem value="PENDING">Pending</SelectItem>
                <SelectItem value="IN_PROGRESS">In Progress</SelectItem>
                <SelectItem value="DOCUMENTS_REQUESTED">Documents Requested</SelectItem>
                <SelectItem value="APPROVED">Approved</SelectItem>
                <SelectItem value="REJECTED">Rejected</SelectItem>
                <SelectItem value="ESCALATED">Escalated</SelectItem>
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
              <h3 className="mt-4 text-lg font-semibold">No reviews in queue</h3>
              <p className="mt-1 text-sm text-muted-foreground">
                All caught up! New reviews will appear here when applications require manual assessment.
              </p>
            </div>
          ) : (
            <>
              <Table>
                <TableHeader>
                  <TableRow>
                    <TableHead>Application #</TableHead>
                    <TableHead>Trigger Reason</TableHead>
                    <TableHead>Risk Score</TableHead>
                    <TableHead>Priority</TableHead>
                    <TableHead className="hidden md:table-cell">Assigned To</TableHead>
                    <TableHead>Status</TableHead>
                    <TableHead className="hidden lg:table-cell">Created</TableHead>
                    <TableHead className="w-10"></TableHead>
                  </TableRow>
                </TableHeader>
                <TableBody>
                  {data.content.map((review) => (
                    <TableRow
                      key={review.id}
                      className="cursor-pointer hover:bg-accent/50"
                      onClick={() => navigate(`/underwriting/review/${review.id}`)}
                    >
                      <TableCell className="font-mono text-xs">
                        {review.applicationNumber}
                      </TableCell>
                      <TableCell className="max-w-[200px] truncate text-sm">
                        {review.triggerReason}
                      </TableCell>
                      <TableCell>
                        <div className="flex items-center gap-2">
                          <div className="h-2 w-16 rounded-full bg-muted overflow-hidden">
                            <div
                              className={`h-full rounded-full ${
                                review.riskScore <= 30 ? 'bg-emerald-500' :
                                review.riskScore <= 60 ? 'bg-amber-500' :
                                review.riskScore <= 80 ? 'bg-orange-500' : 'bg-red-500'
                              }`}
                              style={{ width: `${review.riskScore}%` }}
                            />
                          </div>
                          <span className="text-xs font-medium">{review.riskScore}</span>
                        </div>
                      </TableCell>
                      <TableCell>
                        <Badge variant="secondary" className={priorityColors[review.priority] || ''}>
                          {review.priority}
                        </Badge>
                      </TableCell>
                      <TableCell className="hidden md:table-cell text-muted-foreground">
                        {review.assignedReviewerName || '—'}
                      </TableCell>
                      <TableCell>
                        <Badge variant="secondary" className={statusColors[review.status] || ''}>
                          {review.status.replace(/_/g, ' ')}
                        </Badge>
                      </TableCell>
                      <TableCell className="hidden lg:table-cell text-muted-foreground text-xs">
                        {new Date(review.createdAt).toLocaleDateString('en-IN')}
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
