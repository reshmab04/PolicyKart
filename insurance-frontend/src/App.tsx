import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { Toaster } from '@/components/ui/sonner';
import { AuthProvider, useAuth } from '@/contexts/AuthContext';
import { ProtectedRoute } from '@/components/shared/ProtectedRoute';
import DashboardLayout from '@/layouts/DashboardLayout';
import Login from '@/pages/auth/Login';
import AdminDashboard from '@/pages/dashboard/AdminDashboard';
import CustomerDashboard from '@/pages/dashboard/CustomerDashboard';
import UnderwriterDashboard from '@/pages/dashboard/UnderwriterDashboard';
import ClaimsDashboard from '@/pages/dashboard/ClaimsDashboard';
import GenericDashboard from '@/pages/dashboard/GenericDashboard';
import CustomerList from '@/pages/customers/CustomerList';
import CustomerDetail from '@/pages/customers/CustomerDetail';
import CustomerRegistration from '@/pages/customers/CustomerRegistration';
import ProductCatalog from '@/pages/products/ProductCatalog';
import ProductDetail from '@/pages/products/ProductDetail';
import CompareProducts from '@/pages/products/CompareProducts';
import QuoteList from '@/pages/quotes/QuoteList';
import QuoteWizard from '@/pages/quotes/QuoteWizard';
import QuoteDetail from '@/pages/quotes/QuoteDetail';
import ApplicationList from '@/pages/applications/ApplicationList';
import ApplicationDetail from '@/pages/applications/ApplicationDetail';
import ApplicationSubmit from '@/pages/applications/ApplicationSubmit';
import UnderwriterQueue from '@/pages/underwriting/UnderwriterQueue';
import ReviewDecision from '@/pages/underwriting/ReviewDecision';
import PolicyList from '@/pages/policies/PolicyList';
import PolicyDetail from '@/pages/policies/PolicyDetail';
import PaymentList from '@/pages/payments/PaymentList';
import PaymentDetail from '@/pages/payments/PaymentDetail';
import MockPaymentGateway from '@/pages/payments/MockPaymentGateway';
import RenewalList from '@/pages/renewals/RenewalList';
import ClaimList from '@/pages/claims/ClaimList';
import ClaimDetail from '@/pages/claims/ClaimDetail';
import ClaimSubmit from '@/pages/claims/ClaimSubmit';
import NotificationPage from '@/pages/notifications/NotificationPage';
import AuditLogPage from '@/pages/audit/AuditLog';
import ProfilePage from '@/pages/profile/ProfilePage';
import LandingPage from '@/pages/landing/LandingPage';
import FeaturesPage from '@/pages/landing/FeaturesPage';
import PremiumCalculator from '@/pages/calculator/PremiumCalculator';
import Register from '@/pages/auth/Register';
import ForgotPassword from '@/pages/auth/ForgotPassword';
import NotFound from '@/pages/errors/NotFound';
import { ColdStartBanner } from '@/components/shared/ColdStartBanner';

const queryClient = new QueryClient({
  defaultOptions: {
    queries: { staleTime: 5 * 60 * 1000, retry: 1, refetchOnWindowFocus: false },
  },
});

function DashboardRouter() {
  const { user } = useAuth();
  if (!user) return <GenericDashboard />;
  switch (user.role) {
    case 'SUPER_ADMIN':
    case 'ADMIN':
      return <AdminDashboard />;
    case 'CUSTOMER':
      return <CustomerDashboard />;
    case 'UNDERWRITER':
      return <UnderwriterDashboard />;
    case 'CLAIMS_OFFICER':
      return <ClaimsDashboard />;
    default:
      return <GenericDashboard />;
  }
}

export default function App() {
  return (
    <QueryClientProvider client={queryClient}>
      <BrowserRouter>
        <AuthProvider>
          <Routes>
            <Route path="/" element={<LandingPage />} />
            <Route path="/features" element={<FeaturesPage />} />
            <Route path="/login" element={<Login />} />
            <Route path="/register" element={<Register />} />
            <Route path="/forgot-password" element={<ForgotPassword />} />
            <Route path="/calculator" element={<PremiumCalculator />} />

            <Route element={<ProtectedRoute />}>
              <Route element={<DashboardLayout />}>
                <Route path="/dashboard" element={<DashboardRouter />} />
                <Route path="/customers" element={<CustomerList />} />
                <Route path="/customers/register" element={<CustomerRegistration />} />
                <Route path="/customers/:id" element={<CustomerDetail />} />
                <Route path="/products" element={<ProductCatalog />} />
                <Route path="/products/compare" element={<CompareProducts />} />
                <Route path="/products/:id" element={<ProductDetail />} />
                <Route path="/quotes" element={<QuoteList />} />
                <Route path="/quotes/generate" element={<QuoteWizard />} />
                <Route path="/quotes/:id" element={<QuoteDetail />} />
                <Route path="/applications" element={<ApplicationList />} />
                <Route path="/applications/submit" element={<ApplicationSubmit />} />
                <Route path="/applications/:id" element={<ApplicationDetail />} />
                <Route path="/underwriting" element={<UnderwriterQueue />} />
                <Route path="/underwriting/review/:id" element={<ReviewDecision />} />
                <Route path="/policies" element={<PolicyList />} />
                <Route path="/policies/:id" element={<PolicyDetail />} />
                <Route path="/payments" element={<PaymentList />} />
                <Route path="/payments/gateway" element={<MockPaymentGateway />} />
                <Route path="/payments/:id" element={<PaymentDetail />} />
                <Route path="/renewals" element={<RenewalList />} />
                <Route path="/claims" element={<ClaimList />} />
                <Route path="/claims/submit" element={<ClaimSubmit />} />
                <Route path="/claims/:id" element={<ClaimDetail />} />
                <Route path="/notifications" element={<NotificationPage />} />
                <Route path="/audit" element={<AuditLogPage />} />
                <Route path="/profile" element={<ProfilePage />} />
              </Route>
            </Route>

            <Route path="*" element={<NotFound />} />
          </Routes>
          <ColdStartBanner />
          <Toaster position="top-right" />
        </AuthProvider>
      </BrowserRouter>
    </QueryClientProvider>
  );
}
