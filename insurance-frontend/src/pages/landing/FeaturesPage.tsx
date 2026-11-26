import { Link } from 'react-router-dom';
import {
  Shield, Users, Package, Calculator, FileText, ClipboardCheck,
  CreditCard, RefreshCw, AlertTriangle, BarChart3, Bell, History,
  Lock, ArrowLeft, Moon, Sun, CheckCircle2, Layers,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Separator } from '@/components/ui/separator';
import { useTheme } from '@/hooks/useTheme';

const MODULES_DETAIL = [
  {
    icon: Users, title: 'Customer Management', features: [
      'Multi-step registration wizard (Personal → Address → KYC → Nominee)',
      'Document upload with file validation (PDF, images, max 5MB)',
      'Customer search, filtering, and paginated listing',
      'Detailed customer profiles with linked policies and claims',
    ],
  },
  {
    icon: Package, title: 'Product Catalog', features: [
      '5 insurance types: Life, Health, Auto, Home, Travel',
      'Configurable coverage ranges and premium bases',
      'Side-by-side product comparison tool',
      'Product detail pages with coverage and pricing tabs',
    ],
  },
  {
    icon: Calculator, title: 'Quote Engine', features: [
      'Real-time premium calculation with risk factors',
      'Multi-step quote wizard (Product → Details → Premium)',
      'Premium breakdown: base + taxes + discounts + total',
      'Quote listing with status tracking and expiry dates',
    ],
  },
  {
    icon: FileText, title: 'Application Processing', features: [
      'Application submission from approved quotes',
      'Document collection and verification status',
      'Application status pipeline tracking',
      'Integration with underwriting review queue',
    ],
  },
  {
    icon: ClipboardCheck, title: 'Underwriting', features: [
      'Automated risk score calculation engine',
      'Priority-based review queue for underwriters',
      'Manual review with approve/reject/request-docs decisions',
      'Risk assessment history and audit trail',
    ],
  },
  {
    icon: Shield, title: 'Policy Administration', features: [
      'Policy issuance from approved applications',
      'Endorsement and cancellation workflows',
      'Policy timeline showing lifecycle events',
      'Linked documents, payments, and claims per policy',
    ],
  },
  {
    icon: CreditCard, title: 'Payment Processing', features: [
      'Mock payment gateway (clearly labeled)',
      'Invoice generation and receipt tracking',
      'Payment status badges and history',
      'Integration with policy and renewal modules',
    ],
  },
  {
    icon: RefreshCw, title: 'Renewals', features: [
      'Automated renewal detection before policy expiry',
      'Renewal offer generation with current vs. proposed terms',
      'Tabbed views: Upcoming, Offers, Completed',
      'Direct renewal payment processing',
    ],
  },
  {
    icon: AlertTriangle, title: 'Claims Management', features: [
      'Multi-step claim submission wizard',
      'Claims officer investigation workflow',
      'Approval/rejection with settlement tracking',
      'Claim status lifecycle: Filed → Investigation → Settlement → Closed',
    ],
  },
  {
    icon: BarChart3, title: 'Dashboards & Analytics', features: [
      'Role-specific dashboards with tailored KPIs',
      'Interactive charts (area, donut, bar) via ApexCharts',
      'Stat cards with trend arrows and percentage changes',
      'Recent activity tables with quick navigation',
    ],
  },
  {
    icon: Bell, title: 'Notifications', features: [
      'In-app notification bell with unread count',
      'Full notification page with All/Unread tabs',
      'Categorized alerts: policy, payment, claim, system',
      'Mark as read and notification management',
    ],
  },
  {
    icon: History, title: 'Audit Trail', features: [
      'Comprehensive action logging across all modules',
      'Filtering by user, action type, module, and date range',
      'Detailed audit entries with before/after data',
      'Compliance-ready audit reporting',
    ],
  },
];

const SECURITY_FEATURES = [
  'BCrypt password hashing (strength 10)',
  'JWT access + refresh token authentication',
  'Role-based access control (8 distinct roles)',
  'Account lockout after failed login attempts',
  'CORS configuration per environment',
  'XSS protection via security headers',
  'Input validation on all API endpoints',
  'File upload type and size restrictions',
  'SQL injection prevention via JPA parameterized queries',
];

const QA_HIGHLIGHTS = [
  { label: 'Unit Tests', value: '63+', desc: 'JUnit 5 + Mockito' },
  { label: 'Integration Tests', value: '8', desc: 'Spring Boot MockMvc' },
  { label: 'UAT Scenarios', value: '26', desc: 'All passing with evidence' },
  { label: 'Modules Tested', value: '13', desc: 'Browser-verified' },
];

export default function FeaturesPage() {
  const { theme, toggleTheme } = useTheme();

  return (
    <div className="min-h-screen bg-background">
      <header className="sticky top-0 z-50 border-b bg-background/95 backdrop-blur supports-[backdrop-filter]:bg-background/60">
        <div className="mx-auto flex h-14 max-w-6xl items-center justify-between px-4">
          <div className="flex items-center gap-3">
            <Button variant="ghost" size="icon" asChild>
              <Link to="/"><ArrowLeft className="h-4 w-4" /></Link>
            </Button>
            <div className="flex items-center gap-2">
              <div className="flex h-8 w-8 items-center justify-center rounded-lg bg-primary text-primary-foreground">
                <Shield className="h-4 w-4" />
              </div>
              <span className="font-semibold">PolicyKart</span>
            </div>
          </div>
          <div className="flex items-center gap-2">
            <Button variant="ghost" size="icon" onClick={toggleTheme}>
              {theme === 'dark' ? <Sun className="h-4 w-4" /> : <Moon className="h-4 w-4" />}
            </Button>
            <Button size="sm" asChild>
              <Link to="/login">Sign In</Link>
            </Button>
          </div>
        </div>
      </header>

      <div className="mx-auto max-w-6xl px-4 py-12">
        <div className="mb-12 text-center">
          <Badge variant="secondary" className="mb-3 text-xs">Complete Feature Set</Badge>
          <h1 className="text-3xl font-bold tracking-tight md:text-4xl">Platform Features</h1>
          <p className="mt-2 text-muted-foreground">
            12 modules covering the full insurance business lifecycle
          </p>
        </div>

        <div className="space-y-8">
          {MODULES_DETAIL.map(({ icon: Icon, title, features }) => (
            <Card key={title}>
              <CardHeader className="pb-3">
                <CardTitle className="flex items-center gap-3">
                  <div className="flex h-9 w-9 items-center justify-center rounded-lg bg-primary/10 text-primary">
                    <Icon className="h-5 w-5" />
                  </div>
                  {title}
                </CardTitle>
              </CardHeader>
              <CardContent>
                <div className="grid gap-2 sm:grid-cols-2">
                  {features.map((f) => (
                    <div key={f} className="flex items-start gap-2">
                      <CheckCircle2 className="mt-0.5 h-4 w-4 shrink-0 text-emerald-500" />
                      <span className="text-sm text-muted-foreground">{f}</span>
                    </div>
                  ))}
                </div>
              </CardContent>
            </Card>
          ))}
        </div>

        <Separator className="my-12" />

        <div className="mb-8 text-center">
          <div className="mb-3 inline-flex h-10 w-10 items-center justify-center rounded-lg bg-primary/10 text-primary">
            <Lock className="h-5 w-5" />
          </div>
          <h2 className="text-2xl font-bold tracking-tight">Security Features</h2>
        </div>
        <Card>
          <CardContent className="p-6">
            <div className="grid gap-2 sm:grid-cols-2 lg:grid-cols-3">
              {SECURITY_FEATURES.map((f) => (
                <div key={f} className="flex items-start gap-2">
                  <CheckCircle2 className="mt-0.5 h-4 w-4 shrink-0 text-emerald-500" />
                  <span className="text-sm">{f}</span>
                </div>
              ))}
            </div>
          </CardContent>
        </Card>

        <Separator className="my-12" />

        <div className="mb-8 text-center">
          <div className="mb-3 inline-flex h-10 w-10 items-center justify-center rounded-lg bg-primary/10 text-primary">
            <Layers className="h-5 w-5" />
          </div>
          <h2 className="text-2xl font-bold tracking-tight">QA & Testing</h2>
        </div>
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
          {QA_HIGHLIGHTS.map(({ label, value, desc }) => (
            <Card key={label}>
              <CardContent className="p-5 text-center">
                <p className="text-3xl font-bold text-primary">{value}</p>
                <p className="mt-1 font-semibold">{label}</p>
                <p className="text-sm text-muted-foreground">{desc}</p>
              </CardContent>
            </Card>
          ))}
        </div>

        <div className="mt-16 text-center">
          <Button size="lg" asChild>
            <Link to="/login">
              Try the Platform
            </Link>
          </Button>
          <p className="mt-3 text-sm text-muted-foreground">
            Use the demo credential buttons on the login page to explore different roles
          </p>
        </div>
      </div>

      <footer className="border-t py-8">
        <div className="mx-auto max-w-6xl px-4 text-center text-sm text-muted-foreground">
          <p>PolicyKart — Core Insurance Management System</p>
        </div>
      </footer>
    </div>
  );
}
