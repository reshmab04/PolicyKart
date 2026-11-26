import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import {
  Bell, CheckCheck, Mail, MailOpen, ChevronLeft, ChevronRight,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardHeader } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { toast } from 'sonner';
import { useAuth } from '@/contexts/AuthContext';
import { notificationService } from '@/services/notificationService';

const typeColors: Record<string, string> = {
  REGISTRATION: 'bg-blue-500/10 text-blue-700 dark:text-blue-400',
  POLICY_ISSUED: 'bg-emerald-500/10 text-emerald-700 dark:text-emerald-400',
  PAYMENT_SUCCESS: 'bg-emerald-500/10 text-emerald-700 dark:text-emerald-400',
  PAYMENT_FAILED: 'bg-red-500/10 text-red-700 dark:text-red-400',
  CLAIM_SUBMITTED: 'bg-amber-500/10 text-amber-700 dark:text-amber-400',
  CLAIM_APPROVED: 'bg-emerald-500/10 text-emerald-700 dark:text-emerald-400',
  CLAIM_REJECTED: 'bg-red-500/10 text-red-700 dark:text-red-400',
  APPLICATION_APPROVED: 'bg-emerald-500/10 text-emerald-700 dark:text-emerald-400',
  APPLICATION_REJECTED: 'bg-red-500/10 text-red-700 dark:text-red-400',
  RENEWAL_REMINDER: 'bg-orange-500/10 text-orange-700 dark:text-orange-400',
  MANUAL_REVIEW: 'bg-purple-500/10 text-purple-700 dark:text-purple-400',
};

function timeAgo(dateStr: string) {
  const diff = Date.now() - new Date(dateStr).getTime();
  const mins = Math.floor(diff / 60000);
  if (mins < 1) return 'Just now';
  if (mins < 60) return `${mins}m ago`;
  const hours = Math.floor(mins / 60);
  if (hours < 24) return `${hours}h ago`;
  const days = Math.floor(hours / 24);
  return `${days}d ago`;
}

export default function NotificationPage() {
  const { user } = useAuth();
  const queryClient = useQueryClient();
  const [page, setPage] = useState(0);
  const [tab, setTab] = useState('all');

  const userId = user?.id ?? 1;

  const { data, isLoading } = useQuery({
    queryKey: ['notifications', userId, page, tab],
    queryFn: async () => {
      const params = { page, size: 15 };
      if (tab === 'unread') {
        const res = await notificationService.getUnread(userId, params);
        return res.data.data;
      }
      const res = await notificationService.getAll(userId, params);
      return res.data.data;
    },
  });

  const markReadMutation = useMutation({
    mutationFn: (id: number) => notificationService.markAsRead(id),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['notifications'] }),
  });

  const markAllMutation = useMutation({
    mutationFn: () => notificationService.markAllAsRead(userId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['notifications'] });
      toast.success('All notifications marked as read');
    },
  });

  return (
    <div className="p-4 md:p-6 space-y-6">
      <div className="flex flex-col gap-2 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h2 className="text-2xl font-semibold">Notifications</h2>
          <p className="text-sm text-muted-foreground">
            Stay updated with your insurance activity
          </p>
        </div>
        <Button variant="outline" size="sm" onClick={() => markAllMutation.mutate()}>
          <CheckCheck className="mr-2 h-4 w-4" /> Mark All Read
        </Button>
      </div>

      <Tabs value={tab} onValueChange={(v) => { setTab(v); setPage(0); }}>
        <TabsList>
          <TabsTrigger value="all">All</TabsTrigger>
          <TabsTrigger value="unread">Unread</TabsTrigger>
        </TabsList>

        <TabsContent value={tab} className="mt-4">
          <Card>
            <CardContent className="p-0">
              {isLoading ? (
                <div className="p-6 space-y-3">
                  {Array.from({ length: 5 }).map((_, i) => (
                    <Skeleton key={i} className="h-16 w-full" />
                  ))}
                </div>
              ) : !data || data.content.length === 0 ? (
                <div className="flex flex-col items-center justify-center p-12 text-center">
                  <Bell className="h-12 w-12 text-muted-foreground/50" />
                  <h3 className="mt-4 text-lg font-semibold">No notifications</h3>
                  <p className="mt-1 text-sm text-muted-foreground">
                    You're all caught up!
                  </p>
                </div>
              ) : (
                <>
                  <div className="divide-y">
                    {data.content.map((n) => (
                      <div
                        key={n.id}
                        className={`flex items-start gap-3 px-4 py-3 hover:bg-accent/50 transition-colors ${
                          !n.read ? 'bg-primary/5' : ''
                        }`}
                      >
                        <div className="mt-1">
                          {n.read ? (
                            <MailOpen className="h-4 w-4 text-muted-foreground" />
                          ) : (
                            <Mail className="h-4 w-4 text-primary" />
                          )}
                        </div>
                        <div className="flex-1 min-w-0">
                          <div className="flex items-center gap-2">
                            <p className={`text-sm font-medium ${!n.read ? 'text-foreground' : 'text-muted-foreground'}`}>
                              {n.title}
                            </p>
                            <Badge variant="secondary" className={`text-[10px] ${typeColors[n.type] || ''}`}>
                              {n.type.replace(/_/g, ' ')}
                            </Badge>
                          </div>
                          {n.message && (
                            <p className="text-xs text-muted-foreground mt-0.5 truncate">
                              {n.message}
                            </p>
                          )}
                          <p className="text-[10px] text-muted-foreground mt-1">
                            {timeAgo(n.createdAt)}
                          </p>
                        </div>
                        {!n.read && (
                          <Button
                            variant="ghost" size="sm"
                            onClick={() => markReadMutation.mutate(n.id)}
                          >
                            <CheckCheck className="h-3 w-3" />
                          </Button>
                        )}
                      </div>
                    ))}
                  </div>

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
        </TabsContent>
      </Tabs>
    </div>
  );
}
