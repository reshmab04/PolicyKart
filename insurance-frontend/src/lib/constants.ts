import {
  LayoutDashboard, Users, Package, Calculator, FileText,
  ClipboardCheck, Shield, CreditCard, RefreshCw, AlertTriangle,
  Bell, History, UserCircle, type LucideIcon,
} from 'lucide-react';

export type UserRole =
  | 'SUPER_ADMIN' | 'ADMIN' | 'CUSTOMER' | 'AGENT'
  | 'UNDERWRITER' | 'CLAIMS_OFFICER' | 'FINANCE' | 'QA';

export interface NavItem {
  to: string;
  label: string;
  icon: LucideIcon;
}

export interface NavGroup {
  label: string;
  items: NavItem[];
}

const ADMIN_NAV: NavGroup[] = [
  {
    label: 'Overview',
    items: [
      { to: '/dashboard', label: 'Dashboard', icon: LayoutDashboard },
    ],
  },
  {
    label: 'Management',
    items: [
      { to: '/customers', label: 'Customers', icon: Users },
      { to: '/products', label: 'Products', icon: Package },
      { to: '/quotes', label: 'Quotes', icon: Calculator },
      { to: '/applications', label: 'Applications', icon: FileText },
    ],
  },
  {
    label: 'Operations',
    items: [
      { to: '/underwriting', label: 'Underwriting', icon: ClipboardCheck },
      { to: '/policies', label: 'Policies', icon: Shield },
      { to: '/payments', label: 'Payments', icon: CreditCard },
      { to: '/renewals', label: 'Renewals', icon: RefreshCw },
      { to: '/claims', label: 'Claims', icon: AlertTriangle },
    ],
  },
  {
    label: 'System',
    items: [
      { to: '/notifications', label: 'Notifications', icon: Bell },
      { to: '/audit', label: 'Audit Log', icon: History },
    ],
  },
];

const CUSTOMER_NAV: NavGroup[] = [
  {
    label: 'My Insurance',
    items: [
      { to: '/dashboard', label: 'Dashboard', icon: LayoutDashboard },
      { to: '/products', label: 'Browse Products', icon: Package },
      { to: '/quotes', label: 'My Quotes', icon: Calculator },
      { to: '/applications', label: 'My Applications', icon: FileText },
      { to: '/policies', label: 'My Policies', icon: Shield },
      { to: '/payments', label: 'Payments', icon: CreditCard },
      { to: '/renewals', label: 'Renewals', icon: RefreshCw },
      { to: '/claims', label: 'My Claims', icon: AlertTriangle },
    ],
  },
  {
    label: 'Account',
    items: [
      { to: '/notifications', label: 'Notifications', icon: Bell },
      { to: '/profile', label: 'Profile', icon: UserCircle },
    ],
  },
];

const UNDERWRITER_NAV: NavGroup[] = [
  {
    label: 'Review',
    items: [
      { to: '/dashboard', label: 'Dashboard', icon: LayoutDashboard },
      { to: '/underwriting', label: 'Review Queue', icon: ClipboardCheck },
      { to: '/applications', label: 'Applications', icon: FileText },
      { to: '/policies', label: 'Policies', icon: Shield },
    ],
  },
  { label: 'System', items: [{ to: '/notifications', label: 'Notifications', icon: Bell }] },
];

const CLAIMS_NAV: NavGroup[] = [
  {
    label: 'Claims',
    items: [
      { to: '/dashboard', label: 'Dashboard', icon: LayoutDashboard },
      { to: '/claims', label: 'Claims Queue', icon: AlertTriangle },
      { to: '/policies', label: 'Policies', icon: Shield },
    ],
  },
  { label: 'System', items: [{ to: '/notifications', label: 'Notifications', icon: Bell }] },
];

const FINANCE_NAV: NavGroup[] = [
  {
    label: 'Finance',
    items: [
      { to: '/dashboard', label: 'Dashboard', icon: LayoutDashboard },
      { to: '/payments', label: 'Payments', icon: CreditCard },
      { to: '/renewals', label: 'Renewals', icon: RefreshCw },
      { to: '/policies', label: 'Policies', icon: Shield },
    ],
  },
  { label: 'System', items: [{ to: '/notifications', label: 'Notifications', icon: Bell }] },
];

const AGENT_NAV: NavGroup[] = [
  {
    label: 'Sales',
    items: [
      { to: '/dashboard', label: 'Dashboard', icon: LayoutDashboard },
      { to: '/customers', label: 'Customers', icon: Users },
      { to: '/products', label: 'Products', icon: Package },
      { to: '/quotes', label: 'Quotes', icon: Calculator },
      { to: '/applications', label: 'Applications', icon: FileText },
      { to: '/policies', label: 'Policies', icon: Shield },
    ],
  },
  { label: 'System', items: [{ to: '/notifications', label: 'Notifications', icon: Bell }] },
];

const QA_NAV: NavGroup[] = [
  {
    label: 'Testing',
    items: [
      { to: '/dashboard', label: 'Dashboard', icon: LayoutDashboard },
      { to: '/audit', label: 'Audit Log', icon: History },
      { to: '/customers', label: 'Customers', icon: Users },
      { to: '/products', label: 'Products', icon: Package },
      { to: '/policies', label: 'Policies', icon: Shield },
      { to: '/claims', label: 'Claims', icon: AlertTriangle },
    ],
  },
  { label: 'System', items: [{ to: '/notifications', label: 'Notifications', icon: Bell }] },
];

export function getNavForRole(role: UserRole): NavGroup[] {
  switch (role) {
    case 'SUPER_ADMIN':
    case 'ADMIN':
      return ADMIN_NAV;
    case 'CUSTOMER':
      return CUSTOMER_NAV;
    case 'AGENT':
      return AGENT_NAV;
    case 'UNDERWRITER':
      return UNDERWRITER_NAV;
    case 'CLAIMS_OFFICER':
      return CLAIMS_NAV;
    case 'FINANCE':
      return FINANCE_NAV;
    case 'QA':
      return QA_NAV;
  }
}

export const ROLE_LABELS: Record<UserRole, string> = {
  SUPER_ADMIN: 'Super Admin',
  ADMIN: 'Admin',
  CUSTOMER: 'Customer',
  AGENT: 'Insurance Agent',
  UNDERWRITER: 'Underwriter',
  CLAIMS_OFFICER: 'Claims Officer',
  FINANCE: 'Finance Officer',
  QA: 'QA Tester',
};

export function getDashboardRoute(_role: UserRole): string {
  return '/dashboard';
}
