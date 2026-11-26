import { LayoutDashboard } from 'lucide-react';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { useAuth } from '@/contexts/AuthContext';
import { ROLE_LABELS } from '@/lib/constants';

export default function GenericDashboard() {
  const { user } = useAuth();

  return (
    <div className="p-4 md:p-6 space-y-6">
      <div>
        <h2 className="text-2xl font-semibold">
          Welcome, {user?.firstName ?? 'User'}
        </h2>
        <p className="text-sm text-muted-foreground">
          {user ? ROLE_LABELS[user.role] : 'Dashboard'} — PolicyKart Portal
        </p>
      </div>

      <Card>
        <CardContent className="flex flex-col items-center justify-center p-12">
          <div className="flex h-16 w-16 items-center justify-center rounded-full bg-primary/10 text-primary">
            <LayoutDashboard className="h-8 w-8" />
          </div>
          <h3 className="mt-4 text-lg font-semibold">Dashboard</h3>
          <p className="mt-2 text-center text-sm text-muted-foreground">
            Use the sidebar navigation to access your assigned modules.
          </p>
        </CardContent>
      </Card>

      <Card>
        <CardHeader>
          <CardTitle>Quick Actions</CardTitle>
        </CardHeader>
        <CardContent className="text-sm text-muted-foreground">
          Navigate using the sidebar to access your work areas.
        </CardContent>
      </Card>
    </div>
  );
}
