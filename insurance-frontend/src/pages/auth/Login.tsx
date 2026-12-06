import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Shield, Eye, EyeOff, ArrowLeft, CheckCircle2, Umbrella, Users, FileText } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { useAuth } from '@/contexts/AuthContext';
import { getDashboardRoute } from '@/lib/constants';

export default function Login() {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const { login } = useAuth();
  const navigate = useNavigate();

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    const err = await login({ email, password });
    if (err) {
      setError(err);
      setLoading(false);
    } else {
      const user = JSON.parse(localStorage.getItem('user') || '{}');
      navigate(getDashboardRoute(user.role), { replace: true });
    }
  };

  const demoCredentials = [
    { label: 'Admin', email: 'admin@cis.com', password: 'Admin@123' },
    { label: 'Customer', email: 'john.doe@email.com', password: 'Customer@123' },
    { label: 'Agent', email: 'agent@cis.com', password: 'Agent@123' },
    { label: 'Underwriter', email: 'underwriter@cis.com', password: 'Under@123' },
    { label: 'Claims', email: 'claims@cis.com', password: 'Claims@123' },
    { label: 'Finance', email: 'finance@cis.com', password: 'Finance@123' },
    { label: 'QA', email: 'qa@cis.com', password: 'Tester@123' },
  ];

  return (
    <div className="flex min-h-screen">
      {/* Left branding panel */}
      <div className="relative hidden w-[480px] shrink-0 bg-primary lg:flex lg:flex-col lg:justify-between">
        <div className="absolute inset-0 bg-gradient-to-b from-primary to-primary/90" />
        <div className="absolute -bottom-20 -left-20 h-60 w-60 rounded-full bg-white/5 blur-2xl" />
        <div className="absolute -right-10 top-20 h-40 w-40 rounded-full bg-white/5 blur-2xl" />
        <div className="relative flex flex-1 flex-col justify-between p-10">
          <Link to="/" className="flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-white/15 text-primary-foreground">
              <Shield className="h-5 w-5" />
            </div>
            <span className="text-lg font-bold text-primary-foreground">PolicyKart</span>
          </Link>

          <div className="space-y-6">
            <h2 className="text-3xl font-bold leading-tight text-primary-foreground">
              Manage Your Insurance,{' '}
              <span className="text-primary-foreground/80">All in One Place</span>
            </h2>
            <div className="space-y-4">
              {[
                { icon: Umbrella, text: '5 insurance product types with real-time quotes' },
                { icon: Users, text: '8 role-based dashboards for complete management' },
                { icon: FileText, text: 'End-to-end policy lifecycle tracking' },
                { icon: CheckCircle2, text: 'Automated claims processing and settlement' },
              ].map(({ icon: Icon, text }) => (
                <div key={text} className="flex items-center gap-3">
                  <div className="flex h-8 w-8 shrink-0 items-center justify-center rounded-lg bg-white/10">
                    <Icon className="h-4 w-4 text-primary-foreground" />
                  </div>
                  <span className="text-sm text-primary-foreground/80">{text}</span>
                </div>
              ))}
            </div>
          </div>

          <p className="text-xs text-primary-foreground/50">
            &copy; {new Date().getFullYear()} PolicyKart — Life Insurance Platform
          </p>
        </div>
      </div>

      {/* Right login form */}
      <div className="flex flex-1 flex-col items-center justify-center bg-background px-4 py-8">
        <div className="w-full max-w-[420px] space-y-6">
          <div className="flex flex-col items-center gap-3 lg:items-start">
            <Link to="/" className="mb-1 flex items-center gap-1.5 text-xs text-muted-foreground transition-colors hover:text-foreground">
              <ArrowLeft className="h-3 w-3" /> Back to home
            </Link>
            <div className="lg:hidden flex h-12 w-12 items-center justify-center rounded-xl bg-primary text-primary-foreground">
              <Shield className="h-6 w-6" />
            </div>
            <div className="text-center lg:text-left">
              <h1 className="text-2xl font-bold tracking-tight">Welcome back</h1>
              <p className="mt-1 text-sm text-muted-foreground">Sign in to your PolicyKart account</p>
            </div>
          </div>

          <Card className="border-0 shadow-sm lg:border">
            <CardContent className="p-0 lg:p-6">
              <form onSubmit={handleSubmit} className="space-y-4">
                {error && (
                  <div className="rounded-lg bg-destructive/10 px-4 py-3 text-sm text-destructive">
                    {error}
                  </div>
                )}
                <div className="space-y-2">
                  <Label htmlFor="email">Email</Label>
                  <Input
                    id="email" type="email" placeholder="you@example.com"
                    value={email} onChange={(e) => setEmail(e.target.value)}
                    required autoFocus className="h-11"
                  />
                </div>
                <div className="space-y-2">
                  <div className="flex items-center justify-between">
                    <Label htmlFor="password">Password</Label>
                    <Link to="/forgot-password" className="text-xs text-muted-foreground transition-colors hover:text-primary">
                      Forgot password?
                    </Link>
                  </div>
                  <div className="relative">
                    <Input
                      id="password" type={showPassword ? 'text' : 'password'}
                      placeholder="Enter password"
                      value={password} onChange={(e) => setPassword(e.target.value)}
                      required className="h-11 pr-10"
                    />
                    <button
                      type="button"
                      onClick={() => setShowPassword(!showPassword)}
                      className="absolute right-3 top-1/2 -translate-y-1/2 text-muted-foreground hover:text-foreground"
                    >
                      {showPassword ? <EyeOff className="h-4 w-4" /> : <Eye className="h-4 w-4" />}
                    </button>
                  </div>
                </div>
                <Button type="submit" className="h-11 w-full text-sm" disabled={loading}>
                  {loading ? 'Signing in...' : 'Sign In'}
                </Button>
              </form>
            </CardContent>
          </Card>

          <p className="text-center text-sm text-muted-foreground">
            Don&apos;t have an account?{' '}
            <Link to="/register" className="font-medium text-primary hover:underline">
              Create account
            </Link>
          </p>

          <Card className="bg-muted/30">
            <CardHeader className="pb-3">
              <CardTitle className="text-xs font-medium uppercase tracking-wider text-muted-foreground">
                Demo Access
              </CardTitle>
              <CardDescription className="text-xs">
                Quick-fill credentials to explore different roles
              </CardDescription>
            </CardHeader>
            <CardContent>
              <div className="grid grid-cols-2 gap-1.5">
                {demoCredentials.map((cred) => (
                  <Button
                    key={cred.email}
                    variant="ghost" size="sm"
                    className="h-8 justify-start text-xs font-medium"
                    onClick={() => {
                      setEmail(cred.email);
                      setPassword(cred.password);
                    }}
                  >
                    {cred.label}
                  </Button>
                ))}
              </div>
            </CardContent>
          </Card>
        </div>
      </div>
    </div>
  );
}
