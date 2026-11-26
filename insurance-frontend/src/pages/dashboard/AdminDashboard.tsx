import { useQuery } from '@tanstack/react-query';
import {
  Users, Shield, FileText, AlertTriangle, CreditCard, RefreshCw,
  TrendingUp, TrendingDown, ScrollText,
} from 'lucide-react';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { dashboardService } from '@/services/dashboardService';
import { auditService, type AuditLogItem } from '@/services/auditService';

interface StatCardProps {
  title: string;
  value: string | number;
  icon: React.ElementType;
  trend?: string;
  trendUp?: boolean;
  iconColor: string;
}

function StatCard({ title, value, icon: Icon, trend, trendUp, iconColor }: StatCardProps) {
  return (
    <Card>
      <CardContent className="p-6">
        <div className="flex items-center justify-between">
          <div className="space-y-1">
            <p className="text-sm font-medium text-muted-foreground">{title}</p>
            <p className="text-2xl font-bold">{value}</p>
            {trend && (
              <div className="flex items-center gap-1 text-xs">
                {trendUp ? (
                  <TrendingUp className="h-3 w-3 text-[oklch(var(--success))]" />
                ) : (
                  <TrendingDown className="h-3 w-3 text-destructive" />
                )}
                <span className={trendUp ? 'text-[oklch(var(--success))]' : 'text-destructive'}>
                  {trend}
                </span>
              </div>
            )}
          </div>
          <div className={`flex h-12 w-12 items-center justify-center rounded-lg ${iconColor}`}>
            <Icon className="h-6 w-6" />
          </div>
        </div>
      </CardContent>
    </Card>
  );
}

const activityActionColors: Record<string, string> = {
  LOGIN: 'bg-blue-500/10 text-blue-700 dark:text-blue-400',
  CREATE_POLICY: 'bg-emerald-500/10 text-emerald-700 dark:text-emerald-400',
  PROCESS_PAYMENT: 'bg-indigo-500/10 text-indigo-700 dark:text-indigo-400',
  SUBMIT_CLAIM: 'bg-amber-500/10 text-amber-700 dark:text-amber-400',
  APPROVE_CLAIM: 'bg-emerald-500/10 text-emerald-700 dark:text-emerald-400',
  REJECT_CLAIM: 'bg-red-500/10 text-red-700 dark:text-red-400',
  GENERATE_RENEWAL: 'bg-orange-500/10 text-orange-700 dark:text-orange-400',
};

function RecentActivity() {
  const { data: logs, isLoading } = useQuery({
    queryKey: ['dashboard-activity'],
    queryFn: async () => {
      const res = await auditService.getAll({ page: 0, size: 8 });
      return res.data.data.content;
    },
  });

  return (
    <Card>
      <CardHeader className="flex flex-row items-center justify-between">
        <CardTitle className="flex items-center gap-2">
          <ScrollText className="h-4 w-4" /> Recent Activity
        </CardTitle>
      </CardHeader>
      <CardContent>
        {isLoading ? (
          <div className="space-y-3">
            {Array.from({ length: 4 }).map((_, i) => (
              <Skeleton key={i} className="h-12 w-full" />
            ))}
          </div>
        ) : !logs || logs.length === 0 ? (
          <p className="text-sm text-muted-foreground text-center py-4">
            No recent activity
          </p>
        ) : (
          <div className="space-y-1">
            {logs.map((log: AuditLogItem) => (
              <div key={log.id} className="flex items-center justify-between py-2 border-b last:border-b-0">
                <div className="flex items-center gap-3">
                  <Badge variant="secondary" className={`text-[10px] ${activityActionColors[log.action] || 'bg-gray-500/10 text-gray-700'}`}>
                    {log.action.replace(/_/g, ' ')}
                  </Badge>
                  <div>
                    <p className="text-sm">{log.comments || log.action}</p>
                    <p className="text-xs text-muted-foreground">{log.userEmail}</p>
                  </div>
                </div>
                <span className="text-xs text-muted-foreground whitespace-nowrap ml-4">
                  {new Date(log.timestamp).toLocaleString('en-IN', {
                    day: '2-digit', month: 'short', hour: '2-digit', minute: '2-digit',
                  })}
                </span>
              </div>
            ))}
          </div>
        )}
      </CardContent>
    </Card>
  );
}

export default function AdminDashboard() {
  const { data, isLoading } = useQuery({
    queryKey: ['dashboard', 'admin'],
    queryFn: async () => {
      const res = await dashboardService.getAdminStats();
      return res.data.data;
    },
  });

  if (isLoading) {
    return (
      <div className="p-4 md:p-6 space-y-6">
        <div>
          <h2 className="text-2xl font-semibold">Admin Dashboard</h2>
          <p className="text-sm text-muted-foreground">Overview of insurance operations</p>
        </div>
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
          {Array.from({ length: 8 }).map((_, i) => (
            <Card key={i}>
              <CardContent className="p-6">
                <Skeleton className="h-20 w-full" />
              </CardContent>
            </Card>
          ))}
        </div>
      </div>
    );
  }

  const stats = data;

  return (
    <div className="p-4 md:p-6 space-y-6">
      <div>
        <h2 className="text-2xl font-semibold">Admin Dashboard</h2>
        <p className="text-sm text-muted-foreground">Overview of insurance operations</p>
      </div>

      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <StatCard
          title="Total Customers" value={stats?.totalCustomers ?? 0}
          icon={Users} iconColor="bg-blue-500/10 text-blue-500"
          trend="+12.5%" trendUp
        />
        <StatCard
          title="Active Policies" value={stats?.activePolicies ?? 0}
          icon={Shield} iconColor="bg-emerald-500/10 text-emerald-500"
          trend="+8.2%" trendUp
        />
        <StatCard
          title="Pending Applications" value={stats?.pendingApplications ?? 0}
          icon={FileText} iconColor="bg-amber-500/10 text-amber-500"
        />
        <StatCard
          title="Pending Claims" value={stats?.pendingClaims ?? 0}
          icon={AlertTriangle} iconColor="bg-red-500/10 text-red-500"
        />
      </div>

      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <StatCard
          title="Total Premium Collected"
          value={`₹${(stats?.totalPremiumCollected ?? 0).toLocaleString('en-IN')}`}
          icon={CreditCard} iconColor="bg-indigo-500/10 text-indigo-500"
        />
        <StatCard
          title="Claims Settled"
          value={`₹${(stats?.totalClaimSettled ?? 0).toLocaleString('en-IN')}`}
          icon={AlertTriangle} iconColor="bg-teal-500/10 text-teal-500"
        />
        <StatCard
          title="Upcoming Renewals" value={stats?.upcomingRenewals ?? 0}
          icon={RefreshCw} iconColor="bg-orange-500/10 text-orange-500"
        />
        <StatCard
          title="Total Quotes" value={stats?.totalQuotes ?? 0}
          icon={FileText} iconColor="bg-purple-500/10 text-purple-500"
        />
      </div>

      <RecentActivity />
    </div>
  );
}
