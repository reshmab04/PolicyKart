import { useState } from 'react';
import { useSearchParams, useNavigate } from 'react-router-dom';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { ArrowLeft, FileText, CheckCircle2, Loader2 } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Label } from '@/components/ui/label';
import { Textarea } from '@/components/ui/textarea';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { toast } from 'sonner';
import { quoteService } from '@/services/quoteService';
import { applicationService } from '@/services/applicationService';

export default function ApplicationSubmit() {
  const [searchParams] = useSearchParams();
  const quoteId = searchParams.get('quoteId');
  const navigate = useNavigate();
  const queryClient = useQueryClient();

  const [medicalDeclaration, setMedicalDeclaration] = useState('');
  const [riskInformation, setRiskInformation] = useState('');
  const [previousInsurance, setPreviousInsurance] = useState('');
  const [previousClaimHistory, setPreviousClaimHistory] = useState('');

  const { data: quote, isLoading } = useQuery({
    queryKey: ['quote', quoteId],
    queryFn: async () => {
      const res = await quoteService.getById(Number(quoteId));
      return res.data.data;
    },
    enabled: !!quoteId,
  });

  const mutation = useMutation({
    mutationFn: () =>
      applicationService.submit({
        quoteId: Number(quoteId),
        medicalDeclaration: medicalDeclaration || undefined,
        riskInformation: riskInformation || undefined,
        previousInsurance: previousInsurance || undefined,
        previousClaimHistory: previousClaimHistory || undefined,
      }),
    onSuccess: (res) => {
      queryClient.invalidateQueries({ queryKey: ['applications'] });
      queryClient.invalidateQueries({ queryKey: ['quotes'] });
      toast.success('Application submitted successfully');
      navigate(`/applications/${res.data.data.id}`);
    },
    onError: () => {
      toast.error('Failed to submit application');
    },
  });

  if (!quoteId) {
    return (
      <div className="p-4 md:p-6">
        <p className="text-muted-foreground">No quote selected. Go to Quotes to start an application.</p>
      </div>
    );
  }

  if (isLoading) {
    return (
      <div className="p-4 md:p-6 space-y-6">
        <Skeleton className="h-8 w-48" />
        <Skeleton className="h-64 w-full" />
      </div>
    );
  }

  if (!quote) {
    return (
      <div className="p-4 md:p-6">
        <p className="text-muted-foreground">Quote not found.</p>
      </div>
    );
  }

  return (
    <div className="p-4 md:p-6 space-y-6 max-w-3xl mx-auto">
      <div className="flex items-center gap-4">
        <Button variant="ghost" size="sm" onClick={() => navigate(`/quotes/${quoteId}`)}>
          <ArrowLeft className="mr-1 h-4 w-4" /> Back to Quote
        </Button>
      </div>

      <div>
        <h2 className="text-2xl font-semibold">Submit Application</h2>
        <p className="text-sm text-muted-foreground mt-1">
          Complete the application form for quote {quote.quoteNumber}
        </p>
      </div>

      {/* Quote Summary */}
      <Card>
        <CardHeader>
          <CardTitle className="text-base flex items-center gap-2">
            <FileText className="h-4 w-4" /> Quote Summary
          </CardTitle>
        </CardHeader>
        <CardContent>
          <div className="grid gap-3 sm:grid-cols-2">
            <div>
              <p className="text-xs text-muted-foreground">Product</p>
              <p className="font-medium">{quote.productName}</p>
            </div>
            <div>
              <p className="text-xs text-muted-foreground">Customer</p>
              <p className="font-medium">{quote.customerName}</p>
            </div>
            <div>
              <p className="text-xs text-muted-foreground">Coverage</p>
              <p className="font-medium">₹{Number(quote.coverageAmount).toLocaleString('en-IN')}</p>
            </div>
            <div>
              <p className="text-xs text-muted-foreground">Annual Premium</p>
              <p className="font-medium text-lg">₹{Number(quote.finalPremium).toLocaleString('en-IN')}</p>
            </div>
            <div>
              <p className="text-xs text-muted-foreground">Duration</p>
              <p className="font-medium">{quote.policyDuration} year(s)</p>
            </div>
            <div>
              <p className="text-xs text-muted-foreground">Customer Age</p>
              <p className="font-medium">{quote.customerAge} years</p>
            </div>
          </div>
        </CardContent>
      </Card>

      {/* Declaration Form */}
      <Card>
        <CardHeader>
          <CardTitle className="text-base">Declarations & History</CardTitle>
          <p className="text-xs text-muted-foreground">
            Provide accurate information — this affects risk assessment and application processing
          </p>
        </CardHeader>
        <CardContent className="space-y-4">
          <div className="space-y-2">
            <Label>Medical Declaration</Label>
            <Textarea
              placeholder='List any medical conditions, ongoing treatments, or medications. Enter "None" if not applicable.'
              value={medicalDeclaration}
              onChange={(e) => setMedicalDeclaration(e.target.value)}
              rows={3}
            />
          </div>
          <div className="space-y-2">
            <Label>Risk Information</Label>
            <Textarea
              placeholder="Occupation details, lifestyle factors (smoking, alcohol), hazardous activities"
              value={riskInformation}
              onChange={(e) => setRiskInformation(e.target.value)}
              rows={3}
            />
          </div>
          <div className="space-y-2">
            <Label>Previous Insurance</Label>
            <Textarea
              placeholder='Details of any existing or previous insurance policies. Enter "None" if not applicable.'
              value={previousInsurance}
              onChange={(e) => setPreviousInsurance(e.target.value)}
              rows={2}
            />
          </div>
          <div className="space-y-2">
            <Label>Previous Claim History</Label>
            <Textarea
              placeholder='Details of any past insurance claims. Enter "None" if not applicable.'
              value={previousClaimHistory}
              onChange={(e) => setPreviousClaimHistory(e.target.value)}
              rows={2}
            />
          </div>
        </CardContent>
      </Card>

      {/* Submit */}
      <div className="flex justify-end gap-3">
        <Button variant="outline" onClick={() => navigate(`/quotes/${quoteId}`)}>
          Cancel
        </Button>
        <Button onClick={() => mutation.mutate()} disabled={mutation.isPending}>
          {mutation.isPending ? (
            <Loader2 className="mr-2 h-4 w-4 animate-spin" />
          ) : (
            <CheckCircle2 className="mr-2 h-4 w-4" />
          )}
          Submit Application
        </Button>
      </div>
    </div>
  );
}
