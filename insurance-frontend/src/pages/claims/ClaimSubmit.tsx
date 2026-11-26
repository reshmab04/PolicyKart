import { useState } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { useQuery, useMutation } from '@tanstack/react-query';
import {
  ArrowLeft, FileWarning, Loader2,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Textarea } from '@/components/ui/textarea';
import {
  Select, SelectContent, SelectItem, SelectTrigger, SelectValue,
} from '@/components/ui/select';
import { toast } from 'sonner';
import { policyService } from '@/services/policyService';
import { claimService } from '@/services/claimService';

export default function ClaimSubmit() {
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const policyIdParam = searchParams.get('policyId');

  const [policyId, setPolicyId] = useState(policyIdParam || '');
  const [claimType, setClaimType] = useState('');
  const [claimCategory, setClaimCategory] = useState('');
  const [incidentDate, setIncidentDate] = useState('');
  const [incidentLocation, setIncidentLocation] = useState('');
  const [incidentDescription, setIncidentDescription] = useState('');
  const [requestedAmount, setRequestedAmount] = useState('');

  const { data: policy } = useQuery({
    queryKey: ['policy-for-claim', policyId],
    queryFn: async () => {
      const res = await policyService.getById(Number(policyId));
      return res.data.data;
    },
    enabled: !!policyId && !isNaN(Number(policyId)),
  });

  const submitMutation = useMutation({
    mutationFn: () => claimService.submit({
      policyId: Number(policyId),
      claimType,
      claimCategory: claimCategory || undefined,
      incidentDate,
      incidentLocation: incidentLocation || undefined,
      incidentDescription,
      requestedAmount: Number(requestedAmount),
    }),
    onSuccess: (res) => {
      toast.success('Claim submitted successfully');
      navigate(`/claims/${res.data.data.id}`);
    },
    onError: () => toast.error('Failed to submit claim'),
  });

  const isValid = policyId && claimType && incidentDate && incidentDescription && requestedAmount;

  return (
    <div className="p-4 md:p-6 space-y-6 max-w-3xl">
      <div className="flex items-center gap-4">
        <Button variant="ghost" size="sm" onClick={() => navigate('/claims')}>
          <ArrowLeft className="mr-1 h-4 w-4" /> Back
        </Button>
      </div>

      <div>
        <h2 className="text-2xl font-semibold flex items-center gap-2">
          <FileWarning className="h-6 w-6" /> File a Claim
        </h2>
        <p className="text-sm text-muted-foreground mt-1">
          Submit a new insurance claim against an active policy
        </p>
      </div>

      {/* Policy Info */}
      {policy && (
        <Card className="border-blue-500/20 bg-blue-500/5">
          <CardContent className="pt-4">
            <div className="grid gap-2 sm:grid-cols-3">
              <div>
                <p className="text-xs text-muted-foreground">Policy</p>
                <p className="font-mono text-sm font-semibold">{policy.policyNumber}</p>
              </div>
              <div>
                <p className="text-xs text-muted-foreground">Product</p>
                <p className="text-sm font-medium">{policy.productName}</p>
              </div>
              <div>
                <p className="text-xs text-muted-foreground">Coverage</p>
                <p className="text-sm font-medium">₹{Number(policy.coverageAmount).toLocaleString('en-IN')}</p>
              </div>
            </div>
          </CardContent>
        </Card>
      )}

      {/* Form */}
      <Card>
        <CardHeader>
          <CardTitle className="text-base">Claim Details</CardTitle>
        </CardHeader>
        <CardContent className="space-y-4">
          {!policyIdParam && (
            <div className="space-y-1">
              <Label>Policy ID</Label>
              <Input
                type="number"
                placeholder="Enter policy ID"
                value={policyId}
                onChange={(e) => setPolicyId(e.target.value)}
              />
            </div>
          )}

          <div className="grid gap-4 sm:grid-cols-2">
            <div className="space-y-1">
              <Label>Claim Type *</Label>
              <Select value={claimType} onValueChange={setClaimType}>
                <SelectTrigger>
                  <SelectValue placeholder="Select type" />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="Hospitalization">Hospitalization</SelectItem>
                  <SelectItem value="Surgery">Surgery</SelectItem>
                  <SelectItem value="Accident">Accident</SelectItem>
                  <SelectItem value="Critical Illness">Critical Illness</SelectItem>
                  <SelectItem value="Maternity">Maternity</SelectItem>
                  <SelectItem value="Death">Death Benefit</SelectItem>
                  <SelectItem value="Disability">Disability</SelectItem>
                  <SelectItem value="Other">Other</SelectItem>
                </SelectContent>
              </Select>
            </div>
            <div className="space-y-1">
              <Label>Category</Label>
              <Select value={claimCategory} onValueChange={setClaimCategory}>
                <SelectTrigger>
                  <SelectValue placeholder="Select category" />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="HEALTH">Health</SelectItem>
                  <SelectItem value="LIFE">Life</SelectItem>
                  <SelectItem value="MOTOR">Motor</SelectItem>
                  <SelectItem value="PROPERTY">Property</SelectItem>
                  <SelectItem value="TRAVEL">Travel</SelectItem>
                </SelectContent>
              </Select>
            </div>
          </div>

          <div className="grid gap-4 sm:grid-cols-2">
            <div className="space-y-1">
              <Label>Incident Date *</Label>
              <Input
                type="date"
                value={incidentDate}
                onChange={(e) => setIncidentDate(e.target.value)}
              />
            </div>
            <div className="space-y-1">
              <Label>Requested Amount (₹) *</Label>
              <Input
                type="number"
                placeholder="e.g. 150000"
                value={requestedAmount}
                onChange={(e) => setRequestedAmount(e.target.value)}
              />
            </div>
          </div>

          <div className="space-y-1">
            <Label>Incident Location</Label>
            <Input
              placeholder="e.g. City Hospital, Mumbai"
              value={incidentLocation}
              onChange={(e) => setIncidentLocation(e.target.value)}
            />
          </div>

          <div className="space-y-1">
            <Label>Incident Description *</Label>
            <Textarea
              placeholder="Describe the incident in detail..."
              rows={4}
              value={incidentDescription}
              onChange={(e) => setIncidentDescription(e.target.value)}
            />
          </div>

          <Button
            className="w-full"
            onClick={() => submitMutation.mutate()}
            disabled={!isValid || submitMutation.isPending}
          >
            {submitMutation.isPending ? (
              <Loader2 className="mr-2 h-4 w-4 animate-spin" />
            ) : (
              <FileWarning className="mr-2 h-4 w-4" />
            )}
            Submit Claim
          </Button>
        </CardContent>
      </Card>
    </div>
  );
}
