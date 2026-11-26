import { useState } from 'react';
import { NavLink, Outlet, useLocation } from 'react-router-dom';
import {
  Moon, Sun, PanelLeftClose, PanelLeft, Shield, Menu, LogOut, ChevronRight,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Separator } from '@/components/ui/separator';
import { Sheet, SheetContent, SheetTrigger, SheetTitle } from '@/components/ui/sheet';
import { Badge } from '@/components/ui/badge';
import { ScrollArea } from '@/components/ui/scroll-area';
import { useAuth } from '@/contexts/AuthContext';
import { useTheme } from '@/hooks/useTheme';
import { getNavForRole, ROLE_LABELS } from '@/lib/constants';
import { cn } from '@/lib/utils';

function SidebarContent({
  collapsed,
  onCollapse,
  onNavClick,
}: {
  collapsed: boolean;
  onCollapse?: () => void;
  onNavClick?: () => void;
}) {
  const { user, logout } = useAuth();
  const { theme, toggleTheme } = useTheme();
  const navGroups = user ? getNavForRole(user.role) : [];

  return (
    <div className="flex h-full flex-col">
      <div className={cn('flex items-center gap-3 px-4 py-5', collapsed && 'justify-center px-2')}>
        <div className="flex h-9 w-9 shrink-0 items-center justify-center rounded-lg bg-primary text-primary-foreground">
          <Shield className="h-5 w-5" />
        </div>
        {!collapsed && (
          <div className="flex flex-col">
            <span className="text-base font-semibold tracking-tight">PolicyKart</span>
            <span className="text-[11px] leading-tight text-muted-foreground">
              Insurance Management
            </span>
          </div>
        )}
      </div>
      <Separator />

      <ScrollArea className="flex-1 px-3 py-4">
        {navGroups.map((group) => (
          <div key={group.label} className="mb-4">
            {!collapsed && (
              <p className="mb-2 px-2 text-[11px] font-medium uppercase tracking-wider text-muted-foreground">
                {group.label}
              </p>
            )}
            <nav className="flex flex-col gap-0.5">
              {group.items.map(({ to, label, icon: Icon }) => (
                <NavLink
                  key={to}
                  to={to}
                  onClick={onNavClick}
                  className={({ isActive }) =>
                    cn(
                      'flex items-center gap-3 rounded-lg px-3 py-2 text-sm font-medium transition-colors',
                      collapsed && 'justify-center px-2',
                      isActive
                        ? 'bg-primary/10 text-primary'
                        : 'text-muted-foreground hover:bg-accent hover:text-accent-foreground'
                    )
                  }
                >
                  <Icon className="h-4 w-4 shrink-0" />
                  {!collapsed && <span>{label}</span>}
                </NavLink>
              ))}
            </nav>
          </div>
        ))}
      </ScrollArea>

      <div className="px-3 pb-4">
        <Separator className="mb-3" />
        <div className="flex flex-col gap-1">
          <Button
            variant="ghost" size="sm" onClick={toggleTheme}
            className={cn('w-full gap-3 text-muted-foreground hover:text-foreground',
              collapsed ? 'justify-center px-2' : 'justify-start')}
          >
            {theme === 'dark' ? <Sun className="h-4 w-4" /> : <Moon className="h-4 w-4" />}
            {!collapsed && <span className="text-sm">{theme === 'dark' ? 'Light Mode' : 'Dark Mode'}</span>}
          </Button>
          {onCollapse && (
            <Button
              variant="ghost" size="sm" onClick={onCollapse}
              className={cn('w-full gap-3 text-muted-foreground hover:text-foreground',
                collapsed ? 'justify-center px-2' : 'justify-start')}
            >
              {collapsed ? <PanelLeft className="h-4 w-4" /> : <PanelLeftClose className="h-4 w-4" />}
              {!collapsed && <span className="text-sm">Collapse</span>}
            </Button>
          )}
          <Button
            variant="ghost" size="sm" onClick={logout}
            className={cn('w-full gap-3 text-muted-foreground hover:text-destructive',
              collapsed ? 'justify-center px-2' : 'justify-start')}
          >
            <LogOut className="h-4 w-4" />
            {!collapsed && <span className="text-sm">Sign Out</span>}
          </Button>
        </div>
      </div>
    </div>
  );
}

export default function DashboardLayout() {
  const [collapsed, setCollapsed] = useState(false);
  const [mobileOpen, setMobileOpen] = useState(false);
  const { user } = useAuth();
  const location = useLocation();

  const pathSegments = location.pathname.split('/').filter(Boolean);
  const pageTitle = pathSegments.length > 0
    ? pathSegments[0].charAt(0).toUpperCase() + pathSegments[0].slice(1)
    : 'Dashboard';

  return (
    <div className="flex h-screen overflow-hidden bg-background">
      <aside
        className={cn(
          'hidden flex-col border-r bg-card transition-all duration-200 md:flex',
          collapsed ? 'w-[60px]' : 'w-[260px]'
        )}
      >
        <SidebarContent
          collapsed={collapsed}
          onCollapse={() => setCollapsed(!collapsed)}
        />
      </aside>

      <div className="flex flex-1 flex-col overflow-hidden">
        <header className="flex h-14 shrink-0 items-center gap-4 border-b bg-card px-4 md:px-6">
          <Sheet open={mobileOpen} onOpenChange={setMobileOpen}>
            <SheetTrigger className="inline-flex h-9 w-9 cursor-pointer items-center justify-center rounded-lg border-none bg-transparent text-muted-foreground transition-colors hover:bg-accent md:hidden">
              <Menu className="h-5 w-5" />
            </SheetTrigger>
            <SheetContent side="left" className="w-[260px] p-0">
              <SheetTitle className="sr-only">Navigation</SheetTitle>
              <SidebarContent
                collapsed={false}
                onNavClick={() => setMobileOpen(false)}
              />
            </SheetContent>
          </Sheet>

          <div className="flex items-center gap-2 text-sm text-muted-foreground">
            <span>PolicyKart</span>
            <ChevronRight className="h-3 w-3" />
            <span className="font-medium text-foreground">{pageTitle}</span>
          </div>

          <div className="ml-auto flex items-center gap-3">
            {user && (
              <>
                <Badge variant="secondary" className="text-xs">
                  {ROLE_LABELS[user.role]}
                </Badge>
                <span className="hidden text-xs text-muted-foreground sm:inline">
                  {user.firstName} {user.lastName}
                </span>
              </>
            )}
          </div>
        </header>

        <main className="flex-1 overflow-y-auto">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
