import { useParams, useNavigate } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import {
  ArrowLeft, FileText, User, Package, Shield, AlertTriangle, Clock,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { Skeleton } from '@/components/ui/skeleton';
import { applicationService, underwritingService } from '@/services/applicationService';
import type { ReviewItem } from '@/services/applicationService';

const statusColors: Record<string, string> = {
  DRAFT: 'bg-gray-500/10 text-gray-700 dark:text-gray-400',
  SUBMITTED: 'bg-blue-500/10 text-blue-700 dark:text-blue-400',
  UNDERWRITING_PENDING: 'bg-violet-500/10 text-violet-700 dark:text-violet-400',
  MANUAL_REVIEW: 'bg-amber-500/10 text-amber-700 dark:text-amber-400',
  DOCUMENTS_REQUIRED: 'bg-orange-500/10 text-orange-700 dark:text-orange-400',
  APPROVED: 'bg-emerald-500/10 text-emerald-700 dark:text-emerald-400',
  REJECTED: 'bg-red-500/10 text-red-700 dark:text-red-400',
  POLICY_ISSUED: 'bg-teal-500/10 text-teal-700 dark:text-teal-400',
};

const riskColors: Record<string, string> = {
  LOW: 'text-emerald-600 dark:text-emerald-400',
  MEDIUM: 'text-amber-600 dark:text-amber-400',
  HIGH: 'text-orange-600 dark:text-orange-400',
  CRITICAL: 'text-red-600 dark:text-red-400',
};

function InfoRow({ label, value }: { label: string; value: string | null | undefined }) {
  return (
    <div className="flex justify-between py-2 border-b last:border-b-0">
      <span className="text-sm text-muted-foreground">{label}</span>
      <span className="text-sm font-medium text-right">{value || '—'}</span>
    </div>
  );
}

function RiskScoreBar({ score }: { score: number }) {
  const color = score <= 30 ? 'bg-emerald-500' : score <= 60 ? 'bg-amber-500' : score <= 80 ? 'bg-orange-500' : 'bg-red-500';
  return (
    <div className="space-y-1">
      <div className="flex justify-between text-sm">
        <span className="text-muted-foreground">Risk Score</span>
        <span className="font-semibold">{score}/100</span>
      </div>
      <div className="h-2 rounded-full bg-muted overflow-hidden">
        <div className={`h-full rounded-full ${color} transition-all`} style={{ width: `${score}%` }} />
      </div>
    </div>
  );
}

function ReviewCard({ review }: { review: ReviewItem }) {
  const priorityColors: Record<string, string> = {
    LOW: 'bg-blue-500/10 text-blue-700',
    MEDIUM: 'bg-amber-500/10 text-amber-700',
    HIGH: 'bg-orange-500/10 text-orange-700',
    CRITICAL: 'bg-red-500/10 text-red-700',
  };

  return (
    <Card>
      <CardContent className="pt-4 space-y-3">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-2">
            <Badge variant="secondary" className={priorityColors[review.priority] || ''}>
              {review.priority}
            </Badge>
            <Badge variant="secondary" className={statusColors[review.status] || ''}>
              {review.status.replace(/_/g, ' ')}
            </Badge>
          </div>
          <span className="text-xs text-muted-foreground">
            {new Date(review.createdAt).toLocaleDateString('en-IN')}
          </span>
        </div>
        <InfoRow label="Review Type" value={review.reviewType} />
        <InfoRow label="Trigger Reason" value={review.triggerReason} />
        <InfoRow label="Assigned To" value={review.assignedReviewerName} />
        {review.decision && (
          <>
            <InfoRow label="Decision" value={review.decision} />
            <InfoRow label="Reason" value={review.decisionReason} />
            {review.approvalConditions && (
              <InfoRow label="Conditions" value={review.approvalConditions} />
            )}
            <InfoRow label="Comments" value={review.reviewComments} />
          </>
        )}
      </CardContent>
    </Card>
  );
}

export default function ApplicationDetail() {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();

  const { data: app, isLoading } = useQuery({
    queryKey: ['application', id],
    queryFn: async () => {
      const res = await applicationService.getById(Number(id));
      return res.data.data;
    },
    enabled: !!id,
  });

  const { data: reviews } = useQuery({
    queryKey: ['application-reviews', id],
    queryFn: async () => {
      const res = await underwritingService.getReviewsByApplication(Number(id));
      return res.data.data;
    },
    enabled: !!id,
  });

  if (isLoading) {
    return (
      <div className="p-4 md:p-6 space-y-6">
        <Skeleton className="h-8 w-48" />
        <Skeleton className="h-64 w-full" />
      </div>
    );
  }

  if (!app) {
    return (
      <div className="p-4 md:p-6">
        <p className="text-muted-foreground">Application not found.</p>
      </div>
    );
  }

  return (
    <div className="p-4 md:p-6 space-y-6">
      <div className="flex items-center gap-4">
        <Button variant="ghost" size="sm" onClick={() => navigate('/applications')}>
          <ArrowLeft className="mr-1 h-4 w-4" /> Back
        </Button>
      </div>

      {/* Header */}
      <div className="flex flex-col gap-2 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <div className="flex items-center gap-3">
            <h2 className="text-2xl font-semibold font-mono">{app.applicationNumber}</h2>
            <Badge variant="secondary" className={`text-sm ${statusColors[app.status] || ''}`}>
              {app.status.replace(/_/g, ' ')}
            </Badge>
          </div>
          <p className="text-sm text-muted-foreground mt-1">
            Submitted {new Date(app.submissionDate).toLocaleDateString('en-IN', {
              year: 'numeric', month: 'long', day: 'numeric',
            })}
          </p>
        </div>
        <div className="text-right">
          <p className="text-sm text-muted-foreground">Annual Premium</p>
          <p className="text-2xl font-bold">
            ₹{Number(app.finalPremium).toLocaleString('en-IN')}
          </p>
        </div>
      </div>

      {/* Risk Score */}
      {app.riskScore !== null && (
        <Card>
          <CardContent className="pt-4">
            <div className="flex items-center gap-3 mb-3">
              <Shield className="h-5 w-5 text-muted-foreground" />
              <h3 className="font-semibold">Risk Assessment</h3>
              {app.riskLevel && (
                <span className={`text-sm font-semibold ${riskColors[app.riskLevel] || ''}`}>
                  {app.riskLevel} RISK
                </span>
              )}
            </div>
            <RiskScoreBar score={app.riskScore} />
            {app.assignedUnderwriterName && (
              <p className="text-sm text-muted-foreground mt-2">
                Assigned to: <span className="font-medium text-foreground">{app.assignedUnderwriterName}</span>
              </p>
            )}
          </CardContent>
        </Card>
      )}

      {/* Summary Cards */}
      <div className="grid gap-4 sm:grid-cols-3">
        <Card>
          <CardContent className="pt-4">
            <div className="flex items-center gap-2 mb-2">
              <User className="h-4 w-4 text-muted-foreground" />
              <span className="text-sm font-medium">Customer</span>
            </div>
            <p className="font-semibold">{app.customerName}</p>
            <p className="text-xs text-muted-foreground">{app.customerEmail}</p>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="pt-4">
            <div className="flex items-center gap-2 mb-2">
              <Package className="h-4 w-4 text-muted-foreground" />
              <span className="text-sm font-medium">Product</span>
            </div>
            <p className="font-semibold">{app.productName}</p>
            <p className="text-xs text-muted-foreground">{app.productCategory}</p>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="pt-4">
            <div className="flex items-center gap-2 mb-2">
              <FileText className="h-4 w-4 text-muted-foreground" />
              <span className="text-sm font-medium">Quote</span>
            </div>
            <p className="font-semibold font-mono">{app.quoteNumber}</p>
            <p className="text-xs text-muted-foreground">
              Coverage: ₹{Number(app.coverageAmount).toLocaleString('en-IN')}
            </p>
          </CardContent>
        </Card>
      </div>

      {/* Tabs */}
      <Tabs defaultValue="details">
        <TabsList>
          <TabsTrigger value="details">Application Details</TabsTrigger>
          <TabsTrigger value="reviews">
            Reviews {reviews && reviews.length > 0 ? `(${reviews.length})` : ''}
          </TabsTrigger>
        </TabsList>

        <TabsContent value="details" className="mt-4">
          <Card>
            <CardHeader>
              <CardTitle className="text-base">Declarations & History</CardTitle>
            </CardHeader>
            <CardContent className="space-y-0">
              <InfoRow label="Medical Declaration" value={app.medicalDeclaration} />
              <InfoRow label="Risk Information" value={app.riskInformation} />
              <InfoRow label="Previous Insurance" value={app.previousInsurance} />
              <InfoRow label="Previous Claim History" value={app.previousClaimHistory} />
              <InfoRow label="KYC Status" value={app.kycStatus} />
              {app.remarks && <InfoRow label="Remarks" value={app.remarks} />}
            </CardContent>
          </Card>
        </TabsContent>

        <TabsContent value="reviews" className="mt-4 space-y-4">
          {!reviews || reviews.length === 0 ? (
            <Card>
              <CardContent className="flex flex-col items-center justify-center py-12 text-center">
                <Clock className="h-10 w-10 text-muted-foreground/50" />
                <p className="mt-3 text-sm text-muted-foreground">
                  No manual reviews for this application
                </p>
              </CardContent>
            </Card>
          ) : (
            reviews.map((review) => <ReviewCard key={review.id} review={review} />)
          )}
        </TabsContent>
      </Tabs>
    </div>
  );
}
