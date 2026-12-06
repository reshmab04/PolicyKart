import { Link } from 'react-router-dom';
import {
  Shield, Users, FileText, Heart, Umbrella, ArrowRight, Moon, Sun,
  CheckCircle2, Phone, Clock, Award, Star, TrendingUp, IndianRupee,
  Zap, HeartHandshake, ShieldCheck, ChevronRight,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card, CardContent } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { useTheme } from '@/hooks/useTheme';

const PLANS = [
  {
    icon: Shield,
    name: 'Term Life Insurance',
    tagline: 'Pure protection at affordable premiums',
    highlight: 'Starting at ₹490/month',
    features: ['Coverage up to ₹2 Cr', 'Tax benefits under 80C', 'Flexible policy term'],
    color: 'text-blue-600 dark:text-blue-400',
    bg: 'bg-blue-50 dark:bg-blue-950/40',
  },
  {
    icon: TrendingUp,
    name: 'Whole Life Insurance',
    tagline: 'Lifetime coverage with wealth building',
    highlight: 'Guaranteed returns',
    features: ['Lifelong protection', 'Cash value accumulation', 'Loan against policy'],
    color: 'text-emerald-600 dark:text-emerald-400',
    bg: 'bg-emerald-50 dark:bg-emerald-950/40',
    popular: true,
  },
  {
    icon: IndianRupee,
    name: 'Endowment Plan',
    tagline: 'Insurance + savings combined',
    highlight: 'Maturity benefits',
    features: ['Guaranteed payouts', 'Bonus accumulation', 'Financial discipline'],
    color: 'text-violet-600 dark:text-violet-400',
    bg: 'bg-violet-50 dark:bg-violet-950/40',
  },
];

const TRUST_STATS = [
  { value: '₹84,500+', label: 'Premiums Managed', icon: IndianRupee },
  { value: '99.2%', label: 'Claim Settlement', icon: CheckCircle2 },
  { value: '24/7', label: 'Customer Support', icon: Phone },
  { value: '15 min', label: 'Quick Issuance', icon: Clock },
];

const STEPS = [
  { step: '01', title: 'Get a Quote', desc: 'Answer a few questions and get instant premium estimates for plans tailored to your needs.', icon: Zap },
  { step: '02', title: 'Choose Your Plan', desc: 'Compare plans side by side, customize coverage amounts, and pick riders that matter to you.', icon: ShieldCheck },
  { step: '03', title: 'Apply Online', desc: 'Complete your application digitally with KYC verification and document upload — no paperwork.', icon: FileText },
  { step: '04', title: 'Get Covered', desc: 'Once approved, your policy is issued instantly. Manage everything from your personal dashboard.', icon: HeartHandshake },
];

const WHY_US = [
  { icon: Award, title: 'IRDAI Compliant', desc: 'Platform built to meet all regulatory requirements for life insurance operations in India.' },
  { icon: ShieldCheck, title: 'Secure & Private', desc: 'Bank-grade encryption, role-based access, and comprehensive audit trails for every action.' },
  { icon: Users, title: 'Self-Service Portal', desc: 'Manage policies, file claims, make payments, and track renewals — all from one dashboard.' },
  { icon: Heart, title: 'Family Protection', desc: 'Nominate beneficiaries, add riders for critical illness, and secure your family\'s financial future.' },
];

export default function LandingPage() {
  const { theme, toggleTheme } = useTheme();

  return (
    <div className="min-h-screen bg-background">
      <header className="sticky top-0 z-50 border-b bg-background/95 backdrop-blur supports-[backdrop-filter]:bg-background/60">
        <div className="mx-auto flex h-16 max-w-6xl items-center justify-between px-4">
          <Link to="/" className="flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-primary text-primary-foreground shadow-sm">
              <Shield className="h-5 w-5" />
            </div>
            <div className="flex flex-col">
              <span className="text-lg font-bold tracking-tight">PolicyKart</span>
              <span className="hidden text-[10px] leading-none text-muted-foreground sm:block">Life Insurance Platform</span>
            </div>
          </Link>
          <nav className="hidden items-center gap-6 md:flex">
            <Link to="/features" className="text-sm font-medium text-muted-foreground transition-colors hover:text-foreground">Plans</Link>
            <Link to="/features" className="text-sm font-medium text-muted-foreground transition-colors hover:text-foreground">Features</Link>
            <a href="#how-it-works" className="text-sm font-medium text-muted-foreground transition-colors hover:text-foreground">How It Works</a>
          </nav>
          <div className="flex items-center gap-2">
            <Button variant="ghost" size="icon" onClick={toggleTheme} className="h-9 w-9">
              {theme === 'dark' ? <Sun className="h-4 w-4" /> : <Moon className="h-4 w-4" />}
            </Button>
            <Button variant="ghost" size="sm" asChild>
              <Link to="/login">Sign In</Link>
            </Button>
            <Button size="sm" asChild>
              <Link to="/register">Get Started</Link>
            </Button>
          </div>
        </div>
      </header>

      {/* Hero */}
      <section className="relative overflow-hidden">
        <div className="absolute inset-0 -z-10 bg-gradient-to-br from-primary/5 via-background to-emerald-500/5" />
        <div className="absolute -top-24 right-0 -z-10 h-72 w-72 rounded-full bg-primary/5 blur-3xl" />
        <div className="absolute bottom-0 left-0 -z-10 h-72 w-72 rounded-full bg-emerald-500/5 blur-3xl" />
        <div className="mx-auto max-w-6xl px-4 py-20 md:py-28 lg:py-32">
          <div className="grid items-center gap-12 lg:grid-cols-2">
            <div>
              <Badge variant="secondary" className="mb-5 gap-1.5 px-3 py-1 text-xs font-medium">
                <Umbrella className="h-3 w-3" /> Trusted Life Insurance Platform
              </Badge>
              <h1 className="text-4xl font-bold leading-tight tracking-tight md:text-5xl lg:text-[3.4rem]">
                Protect What
                <span className="bg-gradient-to-r from-primary to-emerald-600 bg-clip-text text-transparent"> Matters Most</span>
              </h1>
              <p className="mt-5 max-w-lg text-lg leading-relaxed text-muted-foreground">
                Comprehensive life insurance plans designed for Indian families.
                Get instant quotes, apply online, and manage your policies — all in one place.
              </p>
              <div className="mt-8 flex flex-wrap gap-3">
                <Button size="lg" className="h-12 px-6 text-base" asChild>
                  <Link to="/register">
                    Get Free Quote <ArrowRight className="ml-2 h-4 w-4" />
                  </Link>
                </Button>
                <Button size="lg" variant="outline" className="h-12 px-6 text-base" asChild>
                  <Link to="/login">Explore Plans</Link>
                </Button>
              </div>
              <div className="mt-8 flex items-center gap-6 text-sm text-muted-foreground">
                <span className="flex items-center gap-1.5">
                  <CheckCircle2 className="h-4 w-4 text-emerald-500" /> No medical exam
                </span>
                <span className="flex items-center gap-1.5">
                  <CheckCircle2 className="h-4 w-4 text-emerald-500" /> Instant approval
                </span>
              </div>
            </div>
            <div className="hidden lg:block">
              <div className="relative">
                <div className="rounded-2xl border bg-card p-8 shadow-xl">
                  <div className="mb-4 flex items-center justify-between">
                    <span className="text-sm font-medium text-muted-foreground">Quick Premium Estimate</span>
                    <Badge className="bg-emerald-100 text-emerald-700 dark:bg-emerald-900/50 dark:text-emerald-300">Popular</Badge>
                  </div>
                  <div className="space-y-4">
                    <div className="rounded-lg bg-muted/50 p-4">
                      <p className="text-xs text-muted-foreground">Term Life Plan</p>
                      <div className="mt-1 flex items-baseline gap-1">
                        <span className="text-3xl font-bold">₹490</span>
                        <span className="text-sm text-muted-foreground">/month</span>
                      </div>
                      <p className="mt-1 text-xs text-muted-foreground">For ₹1 Cr coverage, age 25-30</p>
                    </div>
                    <div className="space-y-2">
                      {['Life cover up to ₹2 Crore', 'Tax savings under Section 80C', 'Accidental death benefit rider'].map((item) => (
                        <div key={item} className="flex items-center gap-2 text-sm">
                          <CheckCircle2 className="h-3.5 w-3.5 shrink-0 text-emerald-500" />
                          <span>{item}</span>
                        </div>
                      ))}
                    </div>
                    <Button className="w-full" asChild>
                      <Link to="/calculator">Calculate Your Premium</Link>
                    </Button>
                  </div>
                </div>
                <div className="absolute -bottom-4 -left-4 rounded-xl border bg-card p-3 shadow-lg">
                  <div className="flex items-center gap-2">
                    <div className="flex h-8 w-8 items-center justify-center rounded-full bg-emerald-100 dark:bg-emerald-900/50">
                      <CheckCircle2 className="h-4 w-4 text-emerald-600 dark:text-emerald-400" />
                    </div>
                    <div>
                      <p className="text-xs font-medium">Claim Settled</p>
                      <p className="text-[10px] text-muted-foreground">₹25,00,000 — 2 days ago</p>
                    </div>
                  </div>
                </div>
                <div className="absolute -right-3 top-12 rounded-xl border bg-card p-3 shadow-lg">
                  <div className="flex items-center gap-2">
                    <div className="flex">
                      {[...Array(5)].map((_, i) => (
                        <Star key={i} className="h-3 w-3 fill-amber-400 text-amber-400" />
                      ))}
                    </div>
                    <span className="text-xs font-medium">4.9/5</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>

      {/* Trust Stats */}
      <section className="border-y bg-muted/30">
        <div className="mx-auto max-w-6xl px-4 py-10">
          <div className="grid grid-cols-2 gap-8 md:grid-cols-4">
            {TRUST_STATS.map(({ value, label, icon: Icon }) => (
              <div key={label} className="text-center">
                <Icon className="mx-auto mb-2 h-5 w-5 text-primary" />
                <p className="text-2xl font-bold md:text-3xl">{value}</p>
                <p className="mt-1 text-xs font-medium text-muted-foreground">{label}</p>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* Insurance Plans */}
      <section className="py-20">
        <div className="mx-auto max-w-6xl px-4">
          <div className="mb-12 text-center">
            <Badge variant="secondary" className="mb-3">Our Plans</Badge>
            <h2 className="text-3xl font-bold tracking-tight md:text-4xl">
              Choose the Right Plan for Your Family
            </h2>
            <p className="mt-3 text-muted-foreground">
              Flexible life insurance plans with coverage from ₹25 Lakh to ₹2 Crore
            </p>
          </div>
          <div className="grid gap-6 md:grid-cols-3">
            {PLANS.map(({ icon: Icon, name, tagline, highlight, features, color, bg, popular }) => (
              <Card key={name} className={`relative overflow-hidden transition-all hover:shadow-lg ${popular ? 'border-primary shadow-md' : ''}`}>
                {popular && (
                  <div className="absolute right-4 top-4">
                    <Badge className="bg-primary text-primary-foreground">Most Popular</Badge>
                  </div>
                )}
                <CardContent className="p-6">
                  <div className={`mb-4 flex h-12 w-12 items-center justify-center rounded-xl ${bg}`}>
                    <Icon className={`h-6 w-6 ${color}`} />
                  </div>
                  <h3 className="text-lg font-bold">{name}</h3>
                  <p className="mt-1 text-sm text-muted-foreground">{tagline}</p>
                  <p className={`mt-3 text-sm font-semibold ${color}`}>{highlight}</p>
                  <ul className="mt-4 space-y-2.5">
                    {features.map((f) => (
                      <li key={f} className="flex items-center gap-2 text-sm">
                        <CheckCircle2 className="h-3.5 w-3.5 shrink-0 text-emerald-500" />
                        {f}
                      </li>
                    ))}
                  </ul>
                  <Button variant={popular ? 'default' : 'outline'} className="mt-6 w-full" asChild>
                    <Link to="/register">Get Quote <ChevronRight className="ml-1 h-4 w-4" /></Link>
                  </Button>
                </CardContent>
              </Card>
            ))}
          </div>
        </div>
      </section>

      {/* How It Works */}
      <section id="how-it-works" className="border-t bg-muted/30 py-20">
        <div className="mx-auto max-w-6xl px-4">
          <div className="mb-12 text-center">
            <Badge variant="secondary" className="mb-3">Simple Process</Badge>
            <h2 className="text-3xl font-bold tracking-tight md:text-4xl">
              Get Insured in 4 Easy Steps
            </h2>
          </div>
          <div className="grid gap-8 md:grid-cols-2 lg:grid-cols-4">
            {STEPS.map(({ step, title, desc, icon: Icon }) => (
              <div key={step} className="relative text-center">
                <div className="mx-auto mb-4 flex h-14 w-14 items-center justify-center rounded-2xl bg-primary/10 text-primary">
                  <Icon className="h-6 w-6" />
                </div>
                <span className="mb-2 block text-xs font-bold uppercase tracking-widest text-primary">Step {step}</span>
                <h3 className="text-lg font-semibold">{title}</h3>
                <p className="mt-2 text-sm leading-relaxed text-muted-foreground">{desc}</p>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* Why PolicyKart */}
      <section className="py-20">
        <div className="mx-auto max-w-6xl px-4">
          <div className="mb-12 text-center">
            <Badge variant="secondary" className="mb-3">Why PolicyKart</Badge>
            <h2 className="text-3xl font-bold tracking-tight md:text-4xl">
              Insurance Made Simple and Transparent
            </h2>
          </div>
          <div className="grid gap-6 sm:grid-cols-2">
            {WHY_US.map(({ icon: Icon, title, desc }) => (
              <Card key={title} className="transition-all hover:shadow-md">
                <CardContent className="flex gap-4 p-6">
                  <div className="flex h-12 w-12 shrink-0 items-center justify-center rounded-xl bg-primary/10 text-primary">
                    <Icon className="h-6 w-6" />
                  </div>
                  <div>
                    <h3 className="text-base font-semibold">{title}</h3>
                    <p className="mt-1.5 text-sm leading-relaxed text-muted-foreground">{desc}</p>
                  </div>
                </CardContent>
              </Card>
            ))}
          </div>
        </div>
      </section>

      {/* CTA */}
      <section className="border-t">
        <div className="mx-auto max-w-6xl px-4 py-20">
          <div className="relative overflow-hidden rounded-2xl bg-primary p-10 text-center text-primary-foreground md:p-16">
            <div className="absolute -left-10 -top-10 h-40 w-40 rounded-full bg-white/10 blur-2xl" />
            <div className="absolute -bottom-10 -right-10 h-40 w-40 rounded-full bg-white/10 blur-2xl" />
            <div className="relative">
              <h2 className="text-3xl font-bold tracking-tight md:text-4xl">
                Your Family Deserves the Best Protection
              </h2>
              <p className="mx-auto mt-4 max-w-xl text-primary-foreground/80">
                Join thousands of families who trust PolicyKart for their life insurance needs.
                Get a personalized quote in under 2 minutes.
              </p>
              <div className="mt-8 flex flex-col items-center gap-3 sm:flex-row sm:justify-center">
                <Button size="lg" variant="secondary" className="h-12 px-8 text-base" asChild>
                  <Link to="/register">
                    Start Your Application <ArrowRight className="ml-2 h-4 w-4" />
                  </Link>
                </Button>
                <Button size="lg" variant="outline" className="h-12 border-primary-foreground/20 px-8 text-base text-primary-foreground hover:bg-primary-foreground/10" asChild>
                  <Link to="/login">Sign In to Dashboard</Link>
                </Button>
              </div>
            </div>
          </div>
        </div>
      </section>

      {/* Footer */}
      <footer className="border-t py-12">
        <div className="mx-auto max-w-6xl px-4">
          <div className="grid gap-8 sm:grid-cols-2 md:grid-cols-4">
            <div>
              <div className="flex items-center gap-2">
                <div className="flex h-8 w-8 items-center justify-center rounded-lg bg-primary text-primary-foreground">
                  <Shield className="h-4 w-4" />
                </div>
                <span className="font-bold">PolicyKart</span>
              </div>
              <p className="mt-3 text-sm leading-relaxed text-muted-foreground">
                Comprehensive life insurance management platform for the modern Indian family.
              </p>
            </div>
            <div>
              <h4 className="mb-3 text-sm font-semibold">Products</h4>
              <ul className="space-y-2 text-sm text-muted-foreground">
                <li><Link to="/features" className="transition-colors hover:text-foreground">Term Life</Link></li>
                <li><Link to="/features" className="transition-colors hover:text-foreground">Whole Life</Link></li>
                <li><Link to="/features" className="transition-colors hover:text-foreground">Endowment</Link></li>
                <li><Link to="/features" className="transition-colors hover:text-foreground">Money Back</Link></li>
              </ul>
            </div>
            <div>
              <h4 className="mb-3 text-sm font-semibold">Platform</h4>
              <ul className="space-y-2 text-sm text-muted-foreground">
                <li><Link to="/login" className="transition-colors hover:text-foreground">Customer Portal</Link></li>
                <li><Link to="/login" className="transition-colors hover:text-foreground">Agent Portal</Link></li>
                <li><Link to="/features" className="transition-colors hover:text-foreground">Claims Process</Link></li>
                <li><Link to="/register" className="transition-colors hover:text-foreground">Get Started</Link></li>
              </ul>
            </div>
            <div>
              <h4 className="mb-3 text-sm font-semibold">Legal</h4>
              <ul className="space-y-2 text-sm text-muted-foreground">
                <li className="transition-colors hover:text-foreground cursor-default">Privacy Policy</li>
                <li className="transition-colors hover:text-foreground cursor-default">Terms of Service</li>
                <li className="transition-colors hover:text-foreground cursor-default">Grievance Redressal</li>
              </ul>
            </div>
          </div>
          <div className="mt-10 border-t pt-6 text-center text-xs text-muted-foreground">
            <p>&copy; {new Date().getFullYear()} PolicyKart — Life Insurance Management Platform</p>
            <p className="mt-1">IRDAI Registration No. DEMO-2024 | CIN: U66000MH2024PLC000000</p>
          </div>
        </div>
      </footer>
    </div>
  );
}
