import { useState } from 'react';
import { NavLink, Outlet, useLocation, Link } from 'react-router-dom';
import {
  Moon, Sun, PanelLeftClose, PanelLeft, Shield, Menu, LogOut, ChevronRight, Bell,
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

function UserAvatar({ name, collapsed }: { name: string; collapsed: boolean }) {
  const initials = name.split(' ').map((n) => n[0]).join('').slice(0, 2).toUpperCase();
  return (
    <div className={cn(
      'flex h-8 w-8 shrink-0 items-center justify-center rounded-full bg-primary/10 text-xs font-semibold text-primary',
      collapsed && 'h-7 w-7 text-[10px]'
    )}>
      {initials}
    </div>
  );
}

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
        <div className="flex h-9 w-9 shrink-0 items-center justify-center rounded-xl bg-primary text-primary-foreground shadow-sm">
          <Shield className="h-5 w-5" />
        </div>
        {!collapsed && (
          <div className="flex flex-col">
            <span className="text-base font-bold tracking-tight">PolicyKart</span>
            <span className="text-[10px] leading-tight text-muted-foreground">
              Life Insurance Platform
            </span>
          </div>
        )}
      </div>
      <Separator />

      <ScrollArea className="flex-1 px-3 py-4">
        {navGroups.map((group) => (
          <div key={group.label} className="mb-5">
            {!collapsed && (
              <p className="mb-2 px-2 text-[10px] font-semibold uppercase tracking-widest text-muted-foreground/70">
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
                      'flex items-center gap-3 rounded-lg px-3 py-2 text-sm font-medium transition-all duration-150',
                      collapsed && 'justify-center px-2',
                      isActive
                        ? 'bg-primary text-primary-foreground shadow-sm'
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

      {/* User section */}
      <div className="px-3 pb-4">
        <Separator className="mb-3" />
        {user && !collapsed && (
          <div className="mb-3 flex items-center gap-3 rounded-lg bg-muted/50 px-3 py-2.5">
            <UserAvatar name={`${user.firstName} ${user.lastName}`} collapsed={false} />
            <div className="min-w-0 flex-1">
              <p className="truncate text-sm font-medium">{user.firstName} {user.lastName}</p>
              <p className="truncate text-[10px] text-muted-foreground">{ROLE_LABELS[user.role]}</p>
            </div>
          </div>
        )}
        {user && collapsed && (
          <div className="mb-3 flex justify-center">
            <UserAvatar name={`${user.firstName} ${user.lastName}`} collapsed />
          </div>
        )}
        <div className="flex flex-col gap-0.5">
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
    ? pathSegments[pathSegments.length - 1].charAt(0).toUpperCase() + pathSegments[pathSegments.length - 1].slice(1).replace(/-/g, ' ')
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
        <header className="flex h-14 shrink-0 items-center gap-4 border-b bg-card/80 px-4 backdrop-blur md:px-6">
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

          <div className="flex items-center gap-1.5 text-sm">
            <span className="text-muted-foreground">PolicyKart</span>
            {pathSegments.map((seg, i) => (
              <span key={seg} className="flex items-center gap-1.5">
                <ChevronRight className="h-3 w-3 text-muted-foreground/50" />
                <span className={i === pathSegments.length - 1 ? 'font-medium text-foreground' : 'text-muted-foreground'}>
                  {seg.charAt(0).toUpperCase() + seg.slice(1).replace(/-/g, ' ')}
                </span>
              </span>
            ))}
          </div>

          <div className="ml-auto flex items-center gap-2">
            <Button variant="ghost" size="icon" className="h-9 w-9 text-muted-foreground" asChild>
              <Link to="/notifications">
                <Bell className="h-4 w-4" />
              </Link>
            </Button>
            {user && (
              <div className="hidden items-center gap-2 sm:flex">
                <Separator orientation="vertical" className="h-6" />
                <Badge variant="secondary" className="text-[10px] font-medium">
                  {ROLE_LABELS[user.role]}
                </Badge>
                <span className="text-xs font-medium">
                  {user.firstName} {user.lastName}
                </span>
              </div>
            )}
          </div>
        </header>

        <main className="flex-1 overflow-y-auto bg-muted/20">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
