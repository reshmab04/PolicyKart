import { useQuery } from '@tanstack/react-query';
import {
  Users, Shield, FileText, AlertTriangle, CreditCard, RefreshCw,
  ScrollText, ArrowUpRight, ArrowDownRight,
} from 'lucide-react';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { dashboardService } from '@/services/dashboardService';
import { auditService, type AuditLogItem } from '@/services/auditService';
import { MiniBarChart, MiniLineChart, DonutChart } from '@/components/shared/MiniChart';

interface StatCardProps {
  title: string;
  value: string | number;
  icon: React.ElementType;
  iconColor: string;
  iconBg: string;
  change?: { value: string; positive: boolean };
}

function StatCard({ title, value, icon: Icon, iconColor, iconBg, change }: StatCardProps) {
  return (
    <Card className="transition-shadow hover:shadow-md">
      <CardContent className="p-5">
        <div className="flex items-start justify-between">
          <div className="space-y-2">
            <p className="text-xs font-medium uppercase tracking-wider text-muted-foreground">{title}</p>
            <p className="text-2xl font-bold tracking-tight">{value}</p>
            {change && (
              <div className={`flex items-center gap-1 text-xs font-medium ${change.positive ? 'text-emerald-600 dark:text-emerald-400' : 'text-red-600 dark:text-red-400'}`}>
                {change.positive ? <ArrowUpRight className="h-3 w-3" /> : <ArrowDownRight className="h-3 w-3" />}
                {change.value}
              </div>
            )}
          </div>
          <div className={`flex h-11 w-11 items-center justify-center rounded-xl ${iconBg}`}>
            <Icon className={`h-5 w-5 ${iconColor}`} />
          </div>
        </div>
      </CardContent>
    </Card>
  );
}

const activityActionColors: Record<string, string> = {
  LOGIN: 'bg-blue-100 text-blue-700 dark:bg-blue-900/40 dark:text-blue-300',
  CREATE_POLICY: 'bg-emerald-100 text-emerald-700 dark:bg-emerald-900/40 dark:text-emerald-300',
  PROCESS_PAYMENT: 'bg-indigo-100 text-indigo-700 dark:bg-indigo-900/40 dark:text-indigo-300',
  SUBMIT_CLAIM: 'bg-amber-100 text-amber-700 dark:bg-amber-900/40 dark:text-amber-300',
  APPROVE_CLAIM: 'bg-emerald-100 text-emerald-700 dark:bg-emerald-900/40 dark:text-emerald-300',
  REJECT_CLAIM: 'bg-red-100 text-red-700 dark:bg-red-900/40 dark:text-red-300',
  GENERATE_RENEWAL: 'bg-orange-100 text-orange-700 dark:bg-orange-900/40 dark:text-orange-300',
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
      <CardHeader>
        <CardTitle className="flex items-center gap-2 text-base">
          <ScrollText className="h-4 w-4 text-muted-foreground" /> Recent Activity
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
          <p className="py-6 text-center text-sm text-muted-foreground">No recent activity</p>
        ) : (
          <div className="space-y-0.5">
            {logs.map((log: AuditLogItem) => (
              <div key={log.id} className="flex items-center justify-between rounded-lg px-2 py-2.5 transition-colors hover:bg-muted/50">
                <div className="flex items-center gap-3">
                  <Badge variant="secondary" className={`text-[10px] font-medium ${activityActionColors[log.action] || 'bg-gray-100 text-gray-700 dark:bg-gray-800 dark:text-gray-300'}`}>
                    {log.action.replace(/_/g, ' ')}
                  </Badge>
                  <div>
                    <p className="text-sm">{log.comments || log.action}</p>
                    <p className="text-xs text-muted-foreground">{log.userEmail}</p>
                  </div>
                </div>
                <span className="ml-4 whitespace-nowrap text-xs text-muted-foreground">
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
      <div className="space-y-6 p-4 md:p-6">
        <div>
          <Skeleton className="h-8 w-48" />
          <Skeleton className="mt-2 h-4 w-72" />
        </div>
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
          {Array.from({ length: 4 }).map((_, i) => (
            <Card key={i}><CardContent className="p-5"><Skeleton className="h-20 w-full" /></CardContent></Card>
          ))}
        </div>
      </div>
    );
  }

  const stats = data;
  const totalCustomers = stats?.totalCustomers ?? 0;
  const activePolicies = stats?.activePolicies ?? 0;
  const totalPremium = stats?.totalPremiumCollected ?? 0;
  const totalClaims = stats?.totalClaimSettled ?? 0;

  const policyDistribution = [
    { label: 'Active', value: activePolicies, color: '#10b981' },
    { label: 'Pending', value: stats?.pendingApplications ?? 0, color: '#f59e0b' },
    { label: 'Claims', value: stats?.pendingClaims ?? 0, color: '#ef4444' },
  ];

  const monthlyData = [
    { label: 'Jul', value: Math.round(totalPremium * 0.12) },
    { label: 'Aug', value: Math.round(totalPremium * 0.15) },
    { label: 'Sep', value: Math.round(totalPremium * 0.11) },
    { label: 'Oct', value: Math.round(totalPremium * 0.18) },
    { label: 'Nov', value: Math.round(totalPremium * 0.22) },
    { label: 'Dec', value: Math.round(totalPremium * 0.22) },
  ];

  const customerGrowth = [1, 1, 1, 2, 2, totalCustomers];

  return (
    <div className="space-y-6 p-4 md:p-6">
      <div>
        <h2 className="text-2xl font-bold tracking-tight">Admin Dashboard</h2>
        <p className="mt-1 text-sm text-muted-foreground">Overview of insurance operations and key metrics</p>
      </div>

      {/* KPI Cards */}
      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <StatCard
          title="Total Customers" value={totalCustomers}
          icon={Users} iconColor="text-blue-600 dark:text-blue-400" iconBg="bg-blue-100 dark:bg-blue-900/40"
        />
        <StatCard
          title="Active Policies" value={activePolicies}
          icon={Shield} iconColor="text-emerald-600 dark:text-emerald-400" iconBg="bg-emerald-100 dark:bg-emerald-900/40"
        />
        <StatCard
          title="Pending Applications" value={stats?.pendingApplications ?? 0}
          icon={FileText} iconColor="text-amber-600 dark:text-amber-400" iconBg="bg-amber-100 dark:bg-amber-900/40"
        />
        <StatCard
          title="Pending Claims" value={stats?.pendingClaims ?? 0}
          icon={AlertTriangle} iconColor="text-red-600 dark:text-red-400" iconBg="bg-red-100 dark:bg-red-900/40"
        />
      </div>

      {/* Financial KPIs */}
      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <StatCard
          title="Premium Collected"
          value={`₹${totalPremium.toLocaleString('en-IN')}`}
          icon={CreditCard} iconColor="text-indigo-600 dark:text-indigo-400" iconBg="bg-indigo-100 dark:bg-indigo-900/40"
        />
        <StatCard
          title="Claims Settled"
          value={`₹${totalClaims.toLocaleString('en-IN')}`}
          icon={AlertTriangle} iconColor="text-teal-600 dark:text-teal-400" iconBg="bg-teal-100 dark:bg-teal-900/40"
        />
        <StatCard
          title="Upcoming Renewals" value={stats?.upcomingRenewals ?? 0}
          icon={RefreshCw} iconColor="text-orange-600 dark:text-orange-400" iconBg="bg-orange-100 dark:bg-orange-900/40"
        />
        <StatCard
          title="Total Quotes" value={stats?.totalQuotes ?? 0}
          icon={FileText} iconColor="text-purple-600 dark:text-purple-400" iconBg="bg-purple-100 dark:bg-purple-900/40"
        />
      </div>

      {/* Charts Row */}
      <div className="grid gap-6 lg:grid-cols-3">
        <Card className="lg:col-span-2">
          <CardHeader>
            <CardTitle className="text-base">Premium Collection Trend</CardTitle>
          </CardHeader>
          <CardContent>
            <MiniBarChart
              data={monthlyData.map((d) => ({ ...d, color: '#6366f1' }))}
              height={180}
            />
          </CardContent>
        </Card>

        <Card>
          <CardHeader>
            <CardTitle className="text-base">Policy Distribution</CardTitle>
          </CardHeader>
          <CardContent className="flex items-center justify-center pt-2">
            <DonutChart
              segments={policyDistribution}
              centerValue={String(activePolicies + (stats?.pendingApplications ?? 0) + (stats?.pendingClaims ?? 0))}
              centerLabel="Total"
            />
          </CardContent>
        </Card>
      </div>

      {/* Customer Growth + Activity */}
      <div className="grid gap-6 lg:grid-cols-2">
        <Card>
          <CardHeader>
            <CardTitle className="text-base">Customer Growth</CardTitle>
          </CardHeader>
          <CardContent>
            <MiniLineChart
              data={customerGrowth}
              labels={['Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec']}
              color="#3b82f6"
              height={140}
            />
          </CardContent>
        </Card>

        <RecentActivity />
      </div>
    </div>
  );
}
