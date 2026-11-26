import { useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import {
  ArrowLeft, Shield, AlertTriangle, CheckCircle2, XCircle,
  FileQuestion, ArrowUpRight, Loader2,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Label } from '@/components/ui/label';
import { Textarea } from '@/components/ui/textarea';
import {
  Select, SelectContent, SelectItem, SelectTrigger, SelectValue,
} from '@/components/ui/select';
import { Skeleton } from '@/components/ui/skeleton';
import { toast } from 'sonner';
import { underwritingService, applicationService } from '@/services/applicationService';

const priorityColors: Record<string, string> = {
  LOW: 'bg-blue-500/10 text-blue-700 dark:text-blue-400',
  MEDIUM: 'bg-amber-500/10 text-amber-700 dark:text-amber-400',
  HIGH: 'bg-orange-500/10 text-orange-700 dark:text-orange-400',
  CRITICAL: 'bg-red-500/10 text-red-700 dark:text-red-400',
};

function InfoRow({ label, value }: { label: string; value: string | null | undefined }) {
  return (
    <div className="flex justify-between py-2 border-b last:border-b-0">
      <span className="text-sm text-muted-foreground">{label}</span>
      <span className="text-sm font-medium text-right max-w-[60%]">{value || '—'}</span>
    </div>
  );
}

export default function ReviewDecision() {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const queryClient = useQueryClient();

  const [decision, setDecision] = useState('');
  const [decisionReason, setDecisionReason] = useState('');
  const [approvalConditions, setApprovalConditions] = useState('');
  const [reviewComments, setReviewComments] = useState('');

  const { data: review, isLoading } = useQuery({
    queryKey: ['review', id],
    queryFn: async () => {
      const res = await underwritingService.getReviewById(Number(id));
      return res.data.data;
    },
    enabled: !!id,
  });

  const { data: app } = useQuery({
    queryKey: ['application', review?.applicationId],
    queryFn: async () => {
      const res = await applicationService.getById(review!.applicationId);
      return res.data.data;
    },
    enabled: !!review?.applicationId,
  });

  const mutation = useMutation({
    mutationFn: () =>
      underwritingService.submitDecision(Number(id), {
        decision,
        decisionReason: decisionReason || undefined,
        approvalConditions: approvalConditions || undefined,
        reviewComments: reviewComments || undefined,
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['reviews'] });
      queryClient.invalidateQueries({ queryKey: ['applications'] });
      queryClient.invalidateQueries({ queryKey: ['review', id] });
      toast.success('Decision submitted successfully');
      navigate('/underwriting');
    },
    onError: () => {
      toast.error('Failed to submit decision');
    },
  });

  if (isLoading) {
    return (
      <div className="p-4 md:p-6 space-y-6">
        <Skeleton className="h-8 w-48" />
        <Skeleton className="h-64 w-full" />
      </div>
    );
  }

  if (!review) {
    return (
      <div className="p-4 md:p-6">
        <p className="text-muted-foreground">Review not found.</p>
      </div>
    );
  }

  const isDecided = !!review.decision;

  return (
    <div className="p-4 md:p-6 space-y-6">
      <div className="flex items-center gap-4">
        <Button variant="ghost" size="sm" onClick={() => navigate('/underwriting')}>
          <ArrowLeft className="mr-1 h-4 w-4" /> Back to Queue
        </Button>
      </div>

      <div className="flex flex-col gap-2 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h2 className="text-2xl font-semibold">Review: {review.applicationNumber}</h2>
          <p className="text-sm text-muted-foreground mt-1">
            {review.reviewType} — {review.triggerReason}
          </p>
        </div>
        <div className="flex items-center gap-2">
          <Badge variant="secondary" className={priorityColors[review.priority] || ''}>
            {review.priority} Priority
          </Badge>
        </div>
      </div>

      <div className="grid gap-6 lg:grid-cols-5">
        {/* Left: Application details */}
        <div className="lg:col-span-3 space-y-4">
          {/* Risk Score */}
          <Card>
            <CardHeader>
              <CardTitle className="text-base flex items-center gap-2">
                <Shield className="h-4 w-4" /> Risk Assessment
              </CardTitle>
            </CardHeader>
            <CardContent>
              <div className="space-y-3">
                <div className="flex justify-between text-sm">
                  <span className="text-muted-foreground">Automated Risk Score</span>
                  <span className="font-bold text-lg">{review.riskScore}/100</span>
                </div>
                <div className="h-3 rounded-full bg-muted overflow-hidden">
                  <div
                    className={`h-full rounded-full transition-all ${
                      review.riskScore <= 30 ? 'bg-emerald-500' :
                      review.riskScore <= 60 ? 'bg-amber-500' :
                      review.riskScore <= 80 ? 'bg-orange-500' : 'bg-red-500'
                    }`}
                    style={{ width: `${review.riskScore}%` }}
                  />
                </div>
              </div>
            </CardContent>
          </Card>

          {/* Application Details */}
          {app && (
            <Card>
              <CardHeader>
                <CardTitle className="text-base">Application Details</CardTitle>
              </CardHeader>
              <CardContent className="space-y-0">
                <InfoRow label="Customer" value={app.customerName} />
                <InfoRow label="Product" value={app.productName} />
                <InfoRow label="Coverage" value={`₹${Number(app.coverageAmount).toLocaleString('en-IN')}`} />
                <InfoRow label="Premium" value={`₹${Number(app.finalPremium).toLocaleString('en-IN')}/yr`} />
                <InfoRow label="Medical Declaration" value={app.medicalDeclaration} />
                <InfoRow label="Risk Information" value={app.riskInformation} />
                <InfoRow label="Previous Insurance" value={app.previousInsurance} />
                <InfoRow label="Claim History" value={app.previousClaimHistory} />
              </CardContent>
            </Card>
          )}
        </div>

        {/* Right: Decision form */}
        <div className="lg:col-span-2">
          <Card className="sticky top-4">
            <CardHeader>
              <CardTitle className="text-base">
                {isDecided ? 'Decision Made' : 'Submit Decision'}
              </CardTitle>
            </CardHeader>
            <CardContent className="space-y-4">
              {isDecided ? (
                <div className="space-y-3">
                  <InfoRow label="Decision" value={review.decision} />
                  <InfoRow label="Reason" value={review.decisionReason} />
                  {review.approvalConditions && (
                    <InfoRow label="Conditions" value={review.approvalConditions} />
                  )}
                  {review.reviewComments && (
                    <InfoRow label="Comments" value={review.reviewComments} />
                  )}
                  <InfoRow label="Decided At" value={
                    review.reviewTimestamp
                      ? new Date(review.reviewTimestamp).toLocaleString('en-IN')
                      : null
                  } />
                </div>
              ) : (
                <>
                  <div className="space-y-2">
                    <Label>Decision *</Label>
                    <Select value={decision} onValueChange={setDecision}>
                      <SelectTrigger>
                        <SelectValue placeholder="Select decision" />
                      </SelectTrigger>
                      <SelectContent>
                        <SelectItem value="APPROVED">
                          <span className="flex items-center gap-2">
                            <CheckCircle2 className="h-4 w-4 text-emerald-600" /> Approve
                          </span>
                        </SelectItem>
                        <SelectItem value="REJECTED">
                          <span className="flex items-center gap-2">
                            <XCircle className="h-4 w-4 text-red-600" /> Reject
                          </span>
                        </SelectItem>
                        <SelectItem value="DOCUMENTS_REQUESTED">
                          <span className="flex items-center gap-2">
                            <FileQuestion className="h-4 w-4 text-orange-600" /> Request Documents
                          </span>
                        </SelectItem>
                        <SelectItem value="ESCALATED">
                          <span className="flex items-center gap-2">
                            <ArrowUpRight className="h-4 w-4 text-violet-600" /> Escalate
                          </span>
                        </SelectItem>
                      </SelectContent>
                    </Select>
                  </div>

                  <div className="space-y-2">
                    <Label>Reason</Label>
                    <Textarea
                      placeholder="Provide the reason for your decision"
                      value={decisionReason}
                      onChange={(e) => setDecisionReason(e.target.value)}
                      rows={3}
                    />
                  </div>

                  {decision === 'APPROVED' && (
                    <div className="space-y-2">
                      <Label>Approval Conditions</Label>
                      <Textarea
                        placeholder="Any conditions attached to the approval"
                        value={approvalConditions}
                        onChange={(e) => setApprovalConditions(e.target.value)}
                        rows={2}
                      />
                    </div>
                  )}

                  <div className="space-y-2">
                    <Label>Review Comments</Label>
                    <Textarea
                      placeholder="Additional comments or notes"
                      value={reviewComments}
                      onChange={(e) => setReviewComments(e.target.value)}
                      rows={2}
                    />
                  </div>

                  <Button
                    className="w-full"
                    onClick={() => mutation.mutate()}
                    disabled={!decision || mutation.isPending}
                  >
                    {mutation.isPending ? (
                      <Loader2 className="mr-2 h-4 w-4 animate-spin" />
                    ) : (
                      <CheckCircle2 className="mr-2 h-4 w-4" />
                    )}
                    Submit Decision
                  </Button>
                </>
              )}
            </CardContent>
          </Card>
        </div>
      </div>
    </div>
  );
}
