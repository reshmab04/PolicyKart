import { Fragment, useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import {
  ScrollText, ChevronLeft, ChevronRight, ChevronDown, ChevronUp,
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
import { auditService } from '@/services/auditService';

const actionColors: Record<string, string> = {
  LOGIN: 'bg-blue-500/10 text-blue-700 dark:text-blue-400',
  CREATE_POLICY: 'bg-emerald-500/10 text-emerald-700 dark:text-emerald-400',
  PROCESS_PAYMENT: 'bg-indigo-500/10 text-indigo-700 dark:text-indigo-400',
  SUBMIT_CLAIM: 'bg-amber-500/10 text-amber-700 dark:text-amber-400',
  APPROVE_CLAIM: 'bg-emerald-500/10 text-emerald-700 dark:text-emerald-400',
  REJECT_CLAIM: 'bg-red-500/10 text-red-700 dark:text-red-400',
  GENERATE_RENEWAL: 'bg-orange-500/10 text-orange-700 dark:text-orange-400',
  CREATE_CUSTOMER: 'bg-blue-500/10 text-blue-700 dark:text-blue-400',
  UPDATE_STATUS: 'bg-purple-500/10 text-purple-700 dark:text-purple-400',
};

export default function AuditLogPage() {
  const [page, setPage] = useState(0);
  const [entityFilter, setEntityFilter] = useState('ALL');
  const [expandedId, setExpandedId] = useState<number | null>(null);

  const { data, isLoading } = useQuery({
    queryKey: ['audit-logs', page, entityFilter],
    queryFn: async () => {
      const params = { page, size: 15 };
      if (entityFilter !== 'ALL') {
        const res = await auditService.getByEntity(entityFilter, params);
        return res.data.data;
      }
      const res = await auditService.getAll(params);
      return res.data.data;
    },
  });

  return (
    <div className="p-4 md:p-6 space-y-6">
      <div>
        <h2 className="text-2xl font-semibold">Audit Log</h2>
        <p className="text-sm text-muted-foreground">
          Complete audit trail of system activities
        </p>
      </div>

      <Card>
        <CardHeader className="pb-4">
          <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-end">
            <Select value={entityFilter} onValueChange={(v) => { setEntityFilter(v); setPage(0); }}>
              <SelectTrigger className="w-52">
                <SelectValue placeholder="Entity Type" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="ALL">All Entities</SelectItem>
                <SelectItem value="USER">User</SelectItem>
                <SelectItem value="POLICY">Policy</SelectItem>
                <SelectItem value="PAYMENT">Payment</SelectItem>
                <SelectItem value="CLAIM">Claim</SelectItem>
                <SelectItem value="RENEWAL">Renewal</SelectItem>
                <SelectItem value="APPLICATION">Application</SelectItem>
                <SelectItem value="QUOTE">Quote</SelectItem>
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
              <ScrollText className="h-12 w-12 text-muted-foreground/50" />
              <h3 className="mt-4 text-lg font-semibold">No audit logs</h3>
              <p className="mt-1 text-sm text-muted-foreground">
                System activity will be logged here
              </p>
            </div>
          ) : (
            <>
              <Table>
                <TableHeader>
                  <TableRow>
                    <TableHead className="w-10"></TableHead>
                    <TableHead>Action</TableHead>
                    <TableHead>User</TableHead>
                    <TableHead className="hidden md:table-cell">Entity</TableHead>
                    <TableHead className="hidden sm:table-cell">Result</TableHead>
                    <TableHead>Timestamp</TableHead>
                  </TableRow>
                </TableHeader>
                <TableBody>
                  {data.content.map((log) => (
                    <Fragment key={log.id}>
                      <TableRow
                        className="cursor-pointer hover:bg-accent/50"
                        onClick={() => setExpandedId(expandedId === log.id ? null : log.id)}
                      >
                        <TableCell>
                          {expandedId === log.id ? (
                            <ChevronUp className="h-4 w-4 text-muted-foreground" />
                          ) : (
                            <ChevronDown className="h-4 w-4 text-muted-foreground" />
                          )}
                        </TableCell>
                        <TableCell>
                          <Badge variant="secondary" className={actionColors[log.action] || 'bg-gray-500/10 text-gray-700 dark:text-gray-400'}>
                            {log.action.replace(/_/g, ' ')}
                          </Badge>
                        </TableCell>
                        <TableCell>
                          <div>
                            <p className="text-sm font-medium">{log.userEmail}</p>
                            <p className="text-xs text-muted-foreground">{log.userRole}</p>
                          </div>
                        </TableCell>
                        <TableCell className="hidden md:table-cell">
                          <span className="text-sm">{log.entityType}</span>
                          {log.entityId && (
                            <span className="ml-1 text-xs text-muted-foreground">#{log.entityId}</span>
                          )}
                        </TableCell>
                        <TableCell className="hidden sm:table-cell">
                          <Badge variant="secondary" className={
                            log.actionResult === 'SUCCESS'
                              ? 'bg-emerald-500/10 text-emerald-700 dark:text-emerald-400'
                              : 'bg-red-500/10 text-red-700 dark:text-red-400'
                          }>
                            {log.actionResult}
                          </Badge>
                        </TableCell>
                        <TableCell className="text-xs text-muted-foreground">
                          {new Date(log.timestamp).toLocaleString('en-IN', {
                            day: '2-digit', month: 'short', hour: '2-digit', minute: '2-digit',
                          })}
                        </TableCell>
                      </TableRow>
                      {expandedId === log.id && (
                        <TableRow>
                          <TableCell colSpan={6} className="bg-accent/30 p-4">
                            <div className="grid gap-2 sm:grid-cols-2 text-sm">
                              <div>
                                <span className="text-muted-foreground">Comments: </span>
                                <span>{log.comments || '—'}</span>
                              </div>
                              <div>
                                <span className="text-muted-foreground">IP Address: </span>
                                <span>{log.ipAddress || '—'}</span>
                              </div>
                              {log.oldValue && (
                                <div className="sm:col-span-2">
                                  <span className="text-muted-foreground">Old Value: </span>
                                  <code className="text-xs bg-accent px-1 py-0.5 rounded">{log.oldValue}</code>
                                </div>
                              )}
                              {log.newValue && (
                                <div className="sm:col-span-2">
                                  <span className="text-muted-foreground">New Value: </span>
                                  <code className="text-xs bg-accent px-1 py-0.5 rounded">{log.newValue}</code>
                                </div>
                              )}
                            </div>
                          </TableCell>
                        </TableRow>
                      )}
                    </Fragment>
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
