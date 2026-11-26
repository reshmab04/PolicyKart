import { useParams, useNavigate } from 'react-router-dom';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useState } from 'react';
import {
  ArrowLeft, FileWarning, User, Shield, Calendar,
  Search, CheckCircle, XCircle, Banknote, Loader2,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { Textarea } from '@/components/ui/textarea';
import { Input } from '@/components/ui/input';
import {
  Select, SelectContent, SelectItem, SelectTrigger, SelectValue,
} from '@/components/ui/select';
import { toast } from 'sonner';
import { claimService } from '@/services/claimService';

const statusColors: Record<string, string> = {
  DRAFT: 'bg-gray-500/10 text-gray-700 dark:text-gray-400',
  SUBMITTED: 'bg-blue-500/10 text-blue-700 dark:text-blue-400',
  PENDING_DOCUMENTS: 'bg-amber-500/10 text-amber-700 dark:text-amber-400',
  UNDER_INVESTIGATION: 'bg-purple-500/10 text-purple-700 dark:text-purple-400',
  MANUAL_REVIEW: 'bg-orange-500/10 text-orange-700 dark:text-orange-400',
  APPROVED: 'bg-emerald-500/10 text-emerald-700 dark:text-emerald-400',
  REJECTED: 'bg-red-500/10 text-red-700 dark:text-red-400',
  SETTLEMENT_PENDING: 'bg-amber-500/10 text-amber-700 dark:text-amber-400',
  SETTLED: 'bg-teal-500/10 text-teal-700 dark:text-teal-400',
  CLOSED: 'bg-gray-500/10 text-gray-700 dark:text-gray-400',
};

function InfoRow({ label, value }: { label: string; value: string | null | undefined }) {
  return (
    <div className="flex justify-between py-2 border-b last:border-b-0">
      <span className="text-sm text-muted-foreground">{label}</span>
      <span className="text-sm font-medium text-right max-w-[60%]">{value || '—'}</span>
    </div>
  );
}

export default function ClaimDetail() {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const queryClient = useQueryClient();

  const [decision, setDecision] = useState('');
  const [approvedAmount, setApprovedAmount] = useState('');
  const [rejectionReason, setRejectionReason] = useState('');
  const [investigationNotes, setInvestigationNotes] = useState('');

  const { data: claim, isLoading } = useQuery({
    queryKey: ['claim', id],
    queryFn: async () => {
      const res = await claimService.getById(Number(id));
      return res.data.data;
    },
    enabled: !!id,
  });

  const invalidate = () => {
    queryClient.invalidateQueries({ queryKey: ['claim', id] });
    queryClient.invalidateQueries({ queryKey: ['claims'] });
  };

  const investigateMutation = useMutation({
    mutationFn: () => claimService.investigate(Number(id), investigationNotes || undefined),
    onSuccess: () => { invalidate(); toast.success('Investigation started'); },
    onError: () => toast.error('Failed to start investigation'),
  });

  const decisionMutation = useMutation({
    mutationFn: () => claimService.submitDecision(Number(id), {
      decision,
      approvedAmount: decision === 'APPROVE' ? Number(approvedAmount) : undefined,
      rejectionReason: decision === 'REJECT' ? rejectionReason : undefined,
      investigationNotes: investigationNotes || undefined,
    }),
    onSuccess: () => { invalidate(); toast.success('Decision submitted'); setDecision(''); },
    onError: () => toast.error('Failed to submit decision'),
  });

  const settleMutation = useMutation({
    mutationFn: () => claimService.settle(Number(id), 'BANK_TRANSFER'),
    onSuccess: () => { invalidate(); toast.success('Claim settled'); },
    onError: () => toast.error('Failed to settle claim'),
  });

  const closeMutation = useMutation({
    mutationFn: () => claimService.close(Number(id)),
    onSuccess: () => { invalidate(); toast.success('Claim closed'); },
    onError: () => toast.error('Failed to close claim'),
  });

  if (isLoading) {
    return (
      <div className="p-4 md:p-6 space-y-6">
        <Skeleton className="h-8 w-48" />
        <Skeleton className="h-64 w-full" />
      </div>
    );
  }

  if (!claim) {
    return (
      <div className="p-4 md:p-6">
        <p className="text-muted-foreground">Claim not found.</p>
      </div>
    );
  }

  const canInvestigate = claim.status === 'SUBMITTED' || claim.status === 'PENDING_DOCUMENTS';
  const canDecide = claim.status === 'UNDER_INVESTIGATION' || claim.status === 'SUBMITTED';
  const canSettle = claim.status === 'APPROVED';
  const canClose = claim.status === 'SETTLED' || claim.status === 'REJECTED';

  return (
    <div className="p-4 md:p-6 space-y-6">
      <div className="flex items-center gap-4">
        <Button variant="ghost" size="sm" onClick={() => navigate('/claims')}>
          <ArrowLeft className="mr-1 h-4 w-4" /> Back
        </Button>
      </div>

      {/* Header */}
      <div className="flex flex-col gap-2 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <div className="flex items-center gap-3">
            <h2 className="text-2xl font-semibold font-mono">{claim.claimNumber}</h2>
            <Badge variant="secondary" className={`text-sm ${statusColors[claim.status] || ''}`}>
              {claim.status.replace(/_/g, ' ')}
            </Badge>
          </div>
          <p className="text-sm text-muted-foreground mt-1">
            Filed {claim.submissionDate
              ? new Date(claim.submissionDate).toLocaleDateString('en-IN', {
                  year: 'numeric', month: 'long', day: 'numeric',
                })
              : '—'}
          </p>
        </div>
        <div className="text-right">
          <p className="text-sm text-muted-foreground">Requested Amount</p>
          <p className="text-2xl font-bold">
            ₹{Number(claim.requestedAmount).toLocaleString('en-IN')}
          </p>
          {claim.approvedAmount && (
            <p className="text-sm text-emerald-600">
              Approved: ₹{Number(claim.approvedAmount).toLocaleString('en-IN')}
            </p>
          )}
        </div>
      </div>

      {/* Summary Cards */}
      <div className="grid gap-4 sm:grid-cols-3">
        <Card>
          <CardContent className="pt-4">
            <div className="flex items-center gap-2 mb-2">
              <User className="h-4 w-4 text-muted-foreground" />
              <span className="text-sm font-medium">Customer</span>
            </div>
            <p className="font-semibold">{claim.customerName}</p>
            <p className="text-xs text-muted-foreground">{claim.customerEmail}</p>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="pt-4">
            <div className="flex items-center gap-2 mb-2">
              <Shield className="h-4 w-4 text-muted-foreground" />
              <span className="text-sm font-medium">Policy</span>
            </div>
            <p className="font-semibold font-mono text-sm">{claim.policyNumber}</p>
            <p className="text-xs text-muted-foreground">{claim.productName}</p>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="pt-4">
            <div className="flex items-center gap-2 mb-2">
              <FileWarning className="h-4 w-4 text-muted-foreground" />
              <span className="text-sm font-medium">Claim Info</span>
            </div>
            <p className="font-semibold">{claim.claimType}</p>
            <p className="text-xs text-muted-foreground">{claim.claimCategory || '—'}</p>
          </CardContent>
        </Card>
      </div>

      {/* Incident Details */}
      <Card>
        <CardHeader>
          <CardTitle className="text-base flex items-center gap-2">
            <Calendar className="h-4 w-4" /> Incident Details
          </CardTitle>
        </CardHeader>
        <CardContent className="space-y-0">
          <InfoRow label="Incident Date" value={claim.incidentDate ? new Date(claim.incidentDate).toLocaleDateString('en-IN') : null} />
          <InfoRow label="Location" value={claim.incidentLocation} />
          <InfoRow label="Description" value={claim.incidentDescription} />
          <InfoRow label="Assigned Officer" value={claim.assignedOfficerName} />
        </CardContent>
      </Card>

      {/* Investigation & Decision */}
      {claim.investigationNotes && (
        <Card>
          <CardHeader>
            <CardTitle className="text-base flex items-center gap-2">
              <Search className="h-4 w-4" /> Investigation Notes
            </CardTitle>
          </CardHeader>
          <CardContent>
            <p className="text-sm">{claim.investigationNotes}</p>
          </CardContent>
        </Card>
      )}

      {/* Settlement Info */}
      {(claim.settlementMethod || claim.rejectionReason) && (
        <Card>
          <CardHeader>
            <CardTitle className="text-base flex items-center gap-2">
              <Banknote className="h-4 w-4" /> Resolution
            </CardTitle>
          </CardHeader>
          <CardContent className="space-y-0">
            {claim.rejectionReason && (
              <InfoRow label="Rejection Reason" value={claim.rejectionReason} />
            )}
            {claim.settlementMethod && (
              <>
                <InfoRow label="Settlement Method" value={claim.settlementMethod} />
                <InfoRow label="Settlement Date" value={claim.settlementDate ? new Date(claim.settlementDate).toLocaleDateString('en-IN') : null} />
                <InfoRow label="Payment Reference" value={claim.paymentReference} />
              </>
            )}
            {claim.closureDate && (
              <InfoRow label="Closure Date" value={new Date(claim.closureDate).toLocaleDateString('en-IN')} />
            )}
          </CardContent>
        </Card>
      )}

      {/* Actions */}
      {(canInvestigate || canDecide || canSettle || canClose) && (
        <Card>
          <CardHeader>
            <CardTitle className="text-base">Actions</CardTitle>
          </CardHeader>
          <CardContent className="space-y-4">
            {canInvestigate && (
              <div className="space-y-2">
                <Textarea
                  placeholder="Investigation notes..."
                  value={investigationNotes}
                  onChange={(e) => setInvestigationNotes(e.target.value)}
                />
                <Button onClick={() => investigateMutation.mutate()} disabled={investigateMutation.isPending}>
                  {investigateMutation.isPending && <Loader2 className="mr-2 h-4 w-4 animate-spin" />}
                  <Search className="mr-2 h-4 w-4" /> Start Investigation
                </Button>
              </div>
            )}

            {canDecide && (
              <div className="space-y-3 border-t pt-4">
                <Select value={decision} onValueChange={setDecision}>
                  <SelectTrigger className="w-56">
                    <SelectValue placeholder="Select decision" />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="APPROVE">Approve</SelectItem>
                    <SelectItem value="REJECT">Reject</SelectItem>
                    <SelectItem value="REQUEST_DOCUMENTS">Request Documents</SelectItem>
                  </SelectContent>
                </Select>

                {decision === 'APPROVE' && (
                  <Input
                    type="number"
                    placeholder="Approved amount"
                    value={approvedAmount}
                    onChange={(e) => setApprovedAmount(e.target.value)}
                  />
                )}
                {decision === 'REJECT' && (
                  <Textarea
                    placeholder="Rejection reason..."
                    value={rejectionReason}
                    onChange={(e) => setRejectionReason(e.target.value)}
                  />
                )}
                <Textarea
                  placeholder="Investigation notes (optional)..."
                  value={investigationNotes}
                  onChange={(e) => setInvestigationNotes(e.target.value)}
                />
                <Button
                  onClick={() => decisionMutation.mutate()}
                  disabled={!decision || decisionMutation.isPending}
                >
                  {decisionMutation.isPending && <Loader2 className="mr-2 h-4 w-4 animate-spin" />}
                  Submit Decision
                </Button>
              </div>
            )}

            {canSettle && (
              <Button
                onClick={() => settleMutation.mutate()}
                disabled={settleMutation.isPending}
                className="bg-teal-600 hover:bg-teal-700"
              >
                {settleMutation.isPending && <Loader2 className="mr-2 h-4 w-4 animate-spin" />}
                <Banknote className="mr-2 h-4 w-4" /> Settle Claim (Bank Transfer)
              </Button>
            )}

            {canClose && (
              <Button
                variant="outline"
                onClick={() => closeMutation.mutate()}
                disabled={closeMutation.isPending}
              >
                {closeMutation.isPending && <Loader2 className="mr-2 h-4 w-4 animate-spin" />}
                <CheckCircle className="mr-2 h-4 w-4" /> Close Claim
              </Button>
            )}
          </CardContent>
        </Card>
      )}
    </div>
  );
}
