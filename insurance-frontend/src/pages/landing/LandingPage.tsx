import { Link } from 'react-router-dom';
import {
  Shield, Users, FileText, CreditCard, AlertTriangle, ClipboardCheck,
  RefreshCw, BarChart3, Lock, ArrowRight, Moon, Sun, Package, Calculator,
  Bell, History, ChevronRight,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card, CardContent } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { useTheme } from '@/hooks/useTheme';

const MODULES = [
  { icon: Users, title: 'Customer Management', desc: 'Full lifecycle customer registration, KYC verification, and profile management with document uploads.' },
  { icon: Package, title: 'Product Catalog', desc: '5 insurance product types with configurable coverage, comparison tools, and detailed product pages.' },
  { icon: Calculator, title: 'Quote Engine', desc: 'Multi-step quote wizard with real-time premium calculation based on risk factors and coverage.' },
  { icon: FileText, title: 'Application Processing', desc: 'Application submission, document collection, and status tracking through the approval pipeline.' },
  { icon: ClipboardCheck, title: 'Underwriting', desc: 'Automated risk scoring, underwriter review queue, and manual decision workflows.' },
  { icon: Shield, title: 'Policy Administration', desc: 'Policy issuance, endorsements, cancellation, and full policy lifecycle tracking.' },
  { icon: CreditCard, title: 'Payment Processing', desc: 'Mock payment gateway, invoice generation, receipt tracking, and payment history.' },
  { icon: RefreshCw, title: 'Renewals', desc: 'Automated renewal detection, offer generation, and renewal management dashboard.' },
  { icon: AlertTriangle, title: 'Claims Management', desc: 'Claim submission wizard, investigation workflow, approval/rejection, and settlement tracking.' },
  { icon: BarChart3, title: 'Dashboards & Analytics', desc: 'Role-specific dashboards with KPI cards, trend charts, and real-time business metrics.' },
  { icon: Bell, title: 'Notifications', desc: 'In-app notification system with categorized alerts for policy events, payments, and claims.' },
  { icon: History, title: 'Audit Trail', desc: 'Comprehensive audit logging with user tracking, action filtering, and compliance reporting.' },
];

const ROLES = [
  { label: 'Admin', desc: 'Full system access with analytics dashboard', color: 'bg-primary' },
  { label: 'Customer', desc: 'Self-service portal for policies and claims', color: 'bg-blue-500' },
  { label: 'Agent', desc: 'Sales-focused view with customer management', color: 'bg-emerald-500' },
  { label: 'Underwriter', desc: 'Risk assessment queue and review tools', color: 'bg-amber-500' },
  { label: 'Claims Officer', desc: 'Claims investigation and settlement', color: 'bg-orange-500' },
  { label: 'Finance', desc: 'Payment oversight and financial reports', color: 'bg-violet-500' },
  { label: 'QA Tester', desc: 'Read-only access with audit log review', color: 'bg-rose-500' },
];

const TECH_STACK = [
  { category: 'Frontend', items: 'React 19, TypeScript, Vite 8, Tailwind CSS v4, shadcn/ui' },
  { category: 'Backend', items: 'Java 21, Spring Boot 3.2, Spring Security, JWT Auth' },
  { category: 'Database', items: 'H2 Embedded (JPA/Hibernate), DataSeeder for demo data' },
  { category: 'Testing', items: 'JUnit 5, Mockito, REST Assured, Selenium, 63+ unit tests' },
  { category: 'CI/CD', items: 'GitHub Actions, Docker, Render (backend), Vercel (frontend)' },
  { category: 'Security', items: 'BCrypt passwords, JWT tokens, RBAC, CORS, rate limiting' },
];

export default function LandingPage() {
  const { theme, toggleTheme } = useTheme();

  return (
    <div className="min-h-screen bg-background">
      <header className="sticky top-0 z-50 border-b bg-background/95 backdrop-blur supports-[backdrop-filter]:bg-background/60">
        <div className="mx-auto flex h-14 max-w-6xl items-center justify-between px-4">
          <div className="flex items-center gap-3">
            <div className="flex h-9 w-9 items-center justify-center rounded-lg bg-primary text-primary-foreground">
              <Shield className="h-5 w-5" />
            </div>
            <span className="text-lg font-semibold tracking-tight">PolicyKart</span>
          </div>
          <div className="flex items-center gap-2">
            <Button variant="ghost" size="icon" onClick={toggleTheme}>
              {theme === 'dark' ? <Sun className="h-4 w-4" /> : <Moon className="h-4 w-4" />}
            </Button>
            <Button variant="outline" size="sm" asChild>
              <Link to="/features">Features</Link>
            </Button>
            <Button size="sm" asChild>
              <Link to="/login">Sign In</Link>
            </Button>
            <Button size="sm" variant="default" asChild className="bg-emerald-600 hover:bg-emerald-700">
              <Link to="/register">Sign Up</Link>
            </Button>
          </div>
        </div>
      </header>

      <section className="mx-auto max-w-6xl px-4 py-16 md:py-24">
        <div className="flex flex-col items-center text-center">
          <Badge variant="secondary" className="mb-4 text-xs">
            Enterprise Insurance Platform
          </Badge>
          <h1 className="text-4xl font-bold tracking-tight md:text-5xl lg:text-6xl">
            Core Insurance
            <span className="block text-primary">Management System</span>
          </h1>
          <p className="mt-4 max-w-2xl text-lg text-muted-foreground">
            A full-stack insurance management platform with 12 modules, 8 user roles,
            and end-to-end policy lifecycle — from quote to claim settlement.
          </p>
          <div className="mt-8 flex flex-wrap items-center justify-center gap-3">
            <Button size="lg" asChild>
              <Link to="/login">
                Explore the Platform <ArrowRight className="ml-2 h-4 w-4" />
              </Link>
            </Button>
            <Button size="lg" variant="outline" asChild>
              <Link to="/features">View All Features</Link>
            </Button>
          </div>
          <div className="mt-6 flex flex-wrap items-center justify-center gap-x-6 gap-y-2 text-sm text-muted-foreground">
            <span className="flex items-center gap-1.5"><Lock className="h-3.5 w-3.5" /> JWT Authentication</span>
            <span className="flex items-center gap-1.5"><Shield className="h-3.5 w-3.5" /> Role-Based Access</span>
            <span className="flex items-center gap-1.5"><BarChart3 className="h-3.5 w-3.5" /> Real-Time Analytics</span>
          </div>
        </div>
      </section>

      <section className="border-t bg-muted/30 py-16">
        <div className="mx-auto max-w-6xl px-4">
          <div className="mb-10 text-center">
            <h2 className="text-2xl font-bold tracking-tight md:text-3xl">12 Integrated Modules</h2>
            <p className="mt-2 text-muted-foreground">Complete insurance lifecycle coverage, from customer onboarding to claim settlement</p>
          </div>
          <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
            {MODULES.map(({ icon: Icon, title, desc }) => (
              <Card key={title} className="transition-shadow hover:shadow-md">
                <CardContent className="flex gap-4 p-5">
                  <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-lg bg-primary/10 text-primary">
                    <Icon className="h-5 w-5" />
                  </div>
                  <div>
                    <h3 className="font-semibold">{title}</h3>
                    <p className="mt-1 text-sm text-muted-foreground">{desc}</p>
                  </div>
                </CardContent>
              </Card>
            ))}
          </div>
        </div>
      </section>

      <section className="py-16">
        <div className="mx-auto max-w-6xl px-4">
          <div className="mb-10 text-center">
            <h2 className="text-2xl font-bold tracking-tight md:text-3xl">8 User Roles</h2>
            <p className="mt-2 text-muted-foreground">Each role has a tailored dashboard, navigation, and access level</p>
          </div>
          <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-4">
            {ROLES.map(({ label, desc, color }) => (
              <Card key={label} className="overflow-hidden">
                <CardContent className="p-4">
                  <div className="flex items-center gap-3">
                    <div className={`h-3 w-3 rounded-full ${color}`} />
                    <span className="font-semibold">{label}</span>
                  </div>
                  <p className="mt-2 text-sm text-muted-foreground">{desc}</p>
                </CardContent>
              </Card>
            ))}
          </div>
          <div className="mt-8 text-center">
            <Button variant="outline" asChild>
              <Link to="/login">
                Try Demo Credentials <ChevronRight className="ml-1 h-4 w-4" />
              </Link>
            </Button>
          </div>
        </div>
      </section>

      <section className="border-t bg-muted/30 py-16">
        <div className="mx-auto max-w-6xl px-4">
          <div className="mb-10 text-center">
            <h2 className="text-2xl font-bold tracking-tight md:text-3xl">Technology Stack</h2>
            <p className="mt-2 text-muted-foreground">Modern, enterprise-grade architecture with zero-cost deployment</p>
          </div>
          <div className="mx-auto grid max-w-3xl gap-3 sm:grid-cols-2">
            {TECH_STACK.map(({ category, items }) => (
              <Card key={category}>
                <CardContent className="p-4">
                  <span className="text-xs font-medium uppercase tracking-wider text-muted-foreground">{category}</span>
                  <p className="mt-1 text-sm font-medium">{items}</p>
                </CardContent>
              </Card>
            ))}
          </div>
        </div>
      </section>

      <section className="py-16">
        <div className="mx-auto max-w-2xl px-4 text-center">
          <h2 className="text-2xl font-bold tracking-tight md:text-3xl">Ready to Explore?</h2>
          <p className="mt-2 text-muted-foreground">
            Sign in with demo credentials to experience the full platform. Use the quick-fill buttons on the login page to try different roles.
          </p>
          <div className="mt-6 flex flex-col items-center gap-3 sm:flex-row sm:justify-center">
            <Button size="lg" asChild>
              <Link to="/login">
                Sign In <ArrowRight className="ml-2 h-4 w-4" />
              </Link>
            </Button>
          </div>
          <p className="mt-4 text-xs text-muted-foreground">
            Default admin: admin@cis.com / Admin@123
          </p>
        </div>
      </section>

      <footer className="border-t py-8">
        <div className="mx-auto max-w-6xl px-4 text-center text-sm text-muted-foreground">
          <p>PolicyKart — Core Insurance Management System</p>
          <p className="mt-1">Built with React, Spring Boot, and shadcn/ui</p>
        </div>
      </footer>
    </div>
  );
}
