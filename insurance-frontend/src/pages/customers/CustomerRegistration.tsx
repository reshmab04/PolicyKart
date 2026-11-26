import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useMutation } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { toast } from 'sonner';
import {
  ArrowLeft, ArrowRight, Check, User, MapPin, FileText, Users,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import {
  Select, SelectContent, SelectItem, SelectTrigger, SelectValue,
} from '@/components/ui/select';
import { Textarea } from '@/components/ui/textarea';
import { Separator } from '@/components/ui/separator';
import { customerService, type CustomerRequest } from '@/services/customerService';

const steps = [
  { id: 'personal', label: 'Personal Info', icon: User },
  { id: 'address', label: 'Address', icon: MapPin },
  { id: 'kyc', label: 'KYC Documents', icon: FileText },
  { id: 'nominee', label: 'Nominee', icon: Users },
] as const;

const personalSchema = z.object({
  firstName: z.string().min(2, 'First name is required'),
  middleName: z.string().optional(),
  lastName: z.string().min(1, 'Last name is required'),
  dateOfBirth: z.string().min(1, 'Date of birth is required'),
  gender: z.string().optional(),
  maritalStatus: z.string().optional(),
  nationality: z.string().optional(),
  occupation: z.string().optional(),
  annualIncome: z.string().optional(),
  mobileNumber: z.string().min(10, 'Valid mobile number required'),
  alternateMobile: z.string().optional(),
  email: z.string().email('Valid email required'),
  notes: z.string().optional(),
});

const addressSchema = z.object({
  addressType: z.string().min(1),
  addressLine1: z.string().min(1, 'Address line 1 is required'),
  addressLine2: z.string().optional(),
  city: z.string().min(1, 'City is required'),
  state: z.string().min(1, 'State is required'),
  country: z.string().default('India'),
  pinCode: z.string().min(5, 'Pin code is required'),
});

const kycSchema = z.object({
  documentType: z.string().min(1, 'Document type is required'),
  documentNumber: z.string().min(1, 'Document number is required'),
});

const nomineeSchema = z.object({
  fullName: z.string().min(1, 'Nominee name is required'),
  relationship: z.string().min(1, 'Relationship is required'),
  dateOfBirth: z.string().optional(),
  contactNumber: z.string().optional(),
  percentage: z.string().optional(),
  address: z.string().optional(),
});

type PersonalData = z.infer<typeof personalSchema>;
type AddressData = z.infer<typeof addressSchema>;
type KycData = z.infer<typeof kycSchema>;
type NomineeData = z.infer<typeof nomineeSchema>;

export default function CustomerRegistration() {
  const navigate = useNavigate();
  const [currentStep, setCurrentStep] = useState(0);
  const [addresses, setAddresses] = useState<AddressData[]>([]);
  const [kycDocs, setKycDocs] = useState<KycData[]>([]);
  const [nominees, setNominees] = useState<NomineeData[]>([]);

  const personalForm = useForm<PersonalData>({
    resolver: zodResolver(personalSchema),
    defaultValues: { nationality: 'Indian' },
  });

  const addressForm = useForm<AddressData>({
    resolver: zodResolver(addressSchema),
    defaultValues: { addressType: 'PERMANENT', country: 'India' },
  });

  const kycForm = useForm<KycData>({
    resolver: zodResolver(kycSchema),
    defaultValues: { documentType: 'AADHAAR' },
  });

  const nomineeForm = useForm<NomineeData>({
    resolver: zodResolver(nomineeSchema),
  });

  const createMutation = useMutation({
    mutationFn: (data: CustomerRequest) => customerService.create(data),
    onSuccess: (res) => {
      toast.success('Customer registered successfully');
      navigate(`/customers/${res.data.data.id}`);
    },
    onError: () => {
      toast.error('Failed to register customer');
    },
  });

  const addAddress = (data: AddressData) => {
    setAddresses([...addresses, data]);
    addressForm.reset({ addressType: 'CORRESPONDENCE', country: 'India' });
  };

  const addKyc = (data: KycData) => {
    setKycDocs([...kycDocs, data]);
    kycForm.reset({ documentType: 'PAN' });
  };

  const addNominee = (data: NomineeData) => {
    setNominees([...nominees, data]);
    nomineeForm.reset();
  };

  const handleNext = async () => {
    if (currentStep === 0) {
      const valid = await personalForm.trigger();
      if (!valid) return;
    }
    setCurrentStep((s) => Math.min(s + 1, steps.length - 1));
  };

  const handleBack = () => setCurrentStep((s) => Math.max(s - 1, 0));

  const handleSubmit = () => {
    const personal = personalForm.getValues();
    const request: CustomerRequest = {
      ...personal,
      annualIncome: personal.annualIncome ? Number(personal.annualIncome) : undefined,
      addresses: addresses.length > 0 ? addresses : undefined,
      kycDocuments: kycDocs.length > 0 ? kycDocs : undefined,
      nominees: nominees.length > 0
        ? nominees.map((n) => ({
            ...n,
            percentage: n.percentage ? Number(n.percentage) : undefined,
          }))
        : undefined,
    };
    createMutation.mutate(request);
  };

  return (
    <div className="p-4 md:p-6 space-y-6">
      <div className="flex items-center gap-4">
        <Button variant="ghost" size="sm" onClick={() => navigate('/customers')}>
          <ArrowLeft className="mr-1 h-4 w-4" /> Back
        </Button>
        <div>
          <h2 className="text-2xl font-semibold">Register Customer</h2>
          <p className="text-sm text-muted-foreground">
            Complete all steps to register a new customer
          </p>
        </div>
      </div>

      {/* Stepper */}
      <div className="flex items-center justify-center gap-2">
        {steps.map((step, i) => {
          const Icon = step.icon;
          const isActive = i === currentStep;
          const isDone = i < currentStep;
          return (
            <div key={step.id} className="flex items-center gap-2">
              {i > 0 && (
                <div className={`h-px w-8 sm:w-16 ${isDone ? 'bg-primary' : 'bg-border'}`} />
              )}
              <button
                type="button"
                onClick={() => i < currentStep && setCurrentStep(i)}
                className={`flex items-center gap-2 rounded-lg px-3 py-2 text-xs font-medium transition-colors ${
                  isActive
                    ? 'bg-primary text-primary-foreground'
                    : isDone
                    ? 'bg-primary/10 text-primary cursor-pointer'
                    : 'bg-muted text-muted-foreground'
                }`}
              >
                {isDone ? <Check className="h-3.5 w-3.5" /> : <Icon className="h-3.5 w-3.5" />}
                <span className="hidden sm:inline">{step.label}</span>
              </button>
            </div>
          );
        })}
      </div>

      {/* Step Content */}
      <Card>
        <CardHeader>
          <CardTitle className="text-lg">
            {steps[currentStep].label}
          </CardTitle>
        </CardHeader>
        <CardContent>
          {currentStep === 0 && (
            <div className="grid gap-4 sm:grid-cols-2">
              <div>
                <Label>First Name *</Label>
                <Input {...personalForm.register('firstName')} placeholder="Enter first name" />
                {personalForm.formState.errors.firstName && (
                  <p className="text-xs text-destructive mt-1">{personalForm.formState.errors.firstName.message}</p>
                )}
              </div>
              <div>
                <Label>Middle Name</Label>
                <Input {...personalForm.register('middleName')} placeholder="Enter middle name" />
              </div>
              <div>
                <Label>Last Name *</Label>
                <Input {...personalForm.register('lastName')} placeholder="Enter last name" />
                {personalForm.formState.errors.lastName && (
                  <p className="text-xs text-destructive mt-1">{personalForm.formState.errors.lastName.message}</p>
                )}
              </div>
              <div>
                <Label>Date of Birth *</Label>
                <Input type="date" {...personalForm.register('dateOfBirth')} />
                {personalForm.formState.errors.dateOfBirth && (
                  <p className="text-xs text-destructive mt-1">{personalForm.formState.errors.dateOfBirth.message}</p>
                )}
              </div>
              <div>
                <Label>Gender</Label>
                <Select
                  value={personalForm.watch('gender') || ''}
                  onValueChange={(v) => personalForm.setValue('gender', v)}
                >
                  <SelectTrigger><SelectValue placeholder="Select gender" /></SelectTrigger>
                  <SelectContent>
                    <SelectItem value="MALE">Male</SelectItem>
                    <SelectItem value="FEMALE">Female</SelectItem>
                    <SelectItem value="OTHER">Other</SelectItem>
                  </SelectContent>
                </Select>
              </div>
              <div>
                <Label>Marital Status</Label>
                <Select
                  value={personalForm.watch('maritalStatus') || ''}
                  onValueChange={(v) => personalForm.setValue('maritalStatus', v)}
                >
                  <SelectTrigger><SelectValue placeholder="Select status" /></SelectTrigger>
                  <SelectContent>
                    <SelectItem value="SINGLE">Single</SelectItem>
                    <SelectItem value="MARRIED">Married</SelectItem>
                    <SelectItem value="DIVORCED">Divorced</SelectItem>
                    <SelectItem value="WIDOWED">Widowed</SelectItem>
                  </SelectContent>
                </Select>
              </div>
              <div>
                <Label>Mobile Number *</Label>
                <Input {...personalForm.register('mobileNumber')} placeholder="10-digit mobile" />
                {personalForm.formState.errors.mobileNumber && (
                  <p className="text-xs text-destructive mt-1">{personalForm.formState.errors.mobileNumber.message}</p>
                )}
              </div>
              <div>
                <Label>Email *</Label>
                <Input type="email" {...personalForm.register('email')} placeholder="email@example.com" />
                {personalForm.formState.errors.email && (
                  <p className="text-xs text-destructive mt-1">{personalForm.formState.errors.email.message}</p>
                )}
              </div>
              <div>
                <Label>Nationality</Label>
                <Input {...personalForm.register('nationality')} placeholder="Indian" />
              </div>
              <div>
                <Label>Occupation</Label>
                <Input {...personalForm.register('occupation')} placeholder="Enter occupation" />
              </div>
              <div>
                <Label>Annual Income</Label>
                <Input type="number" {...personalForm.register('annualIncome')} placeholder="e.g. 500000" />
              </div>
              <div>
                <Label>Alternate Mobile</Label>
                <Input {...personalForm.register('alternateMobile')} placeholder="Optional" />
              </div>
              <div className="sm:col-span-2">
                <Label>Notes</Label>
                <Textarea {...personalForm.register('notes')} placeholder="Any additional notes..." rows={2} />
              </div>
            </div>
          )}

          {currentStep === 1 && (
            <div className="space-y-6">
              {addresses.length > 0 && (
                <div className="space-y-2">
                  <p className="text-sm font-medium">Added Addresses</p>
                  {addresses.map((a, i) => (
                    <div key={i} className="flex items-center justify-between rounded-lg border p-3">
                      <div>
                        <p className="text-sm font-medium">{a.addressType}</p>
                        <p className="text-xs text-muted-foreground">
                          {a.addressLine1}, {a.city}, {a.state} - {a.pinCode}
                        </p>
                      </div>
                      <Button variant="ghost" size="sm" onClick={() => setAddresses(addresses.filter((_, j) => j !== i))}>
                        Remove
                      </Button>
                    </div>
                  ))}
                  <Separator />
                </div>
              )}
              <div className="grid gap-4 sm:grid-cols-2">
                <div>
                  <Label>Address Type</Label>
                  <Select
                    value={addressForm.watch('addressType')}
                    onValueChange={(v) => addressForm.setValue('addressType', v)}
                  >
                    <SelectTrigger><SelectValue /></SelectTrigger>
                    <SelectContent>
                      <SelectItem value="PERMANENT">Permanent</SelectItem>
                      <SelectItem value="CORRESPONDENCE">Correspondence</SelectItem>
                      <SelectItem value="OFFICE">Office</SelectItem>
                    </SelectContent>
                  </Select>
                </div>
                <div>
                  <Label>Pin Code *</Label>
                  <Input {...addressForm.register('pinCode')} placeholder="6-digit PIN" />
                  {addressForm.formState.errors.pinCode && (
                    <p className="text-xs text-destructive mt-1">{addressForm.formState.errors.pinCode.message}</p>
                  )}
                </div>
                <div className="sm:col-span-2">
                  <Label>Address Line 1 *</Label>
                  <Input {...addressForm.register('addressLine1')} placeholder="House/Flat No, Street" />
                  {addressForm.formState.errors.addressLine1 && (
                    <p className="text-xs text-destructive mt-1">{addressForm.formState.errors.addressLine1.message}</p>
                  )}
                </div>
                <div className="sm:col-span-2">
                  <Label>Address Line 2</Label>
                  <Input {...addressForm.register('addressLine2')} placeholder="Landmark, Area" />
                </div>
                <div>
                  <Label>City *</Label>
                  <Input {...addressForm.register('city')} placeholder="City" />
                </div>
                <div>
                  <Label>State *</Label>
                  <Input {...addressForm.register('state')} placeholder="State" />
                </div>
                <div>
                  <Label>Country</Label>
                  <Input {...addressForm.register('country')} />
                </div>
              </div>
              <Button
                type="button"
                variant="secondary"
                onClick={addressForm.handleSubmit(addAddress)}
              >
                + Add Address
              </Button>
            </div>
          )}

          {currentStep === 2 && (
            <div className="space-y-6">
              {kycDocs.length > 0 && (
                <div className="space-y-2">
                  <p className="text-sm font-medium">Added Documents</p>
                  {kycDocs.map((k, i) => (
                    <div key={i} className="flex items-center justify-between rounded-lg border p-3">
                      <div>
                        <p className="text-sm font-medium">{k.documentType}</p>
                        <p className="text-xs text-muted-foreground font-mono">{k.documentNumber}</p>
                      </div>
                      <Button variant="ghost" size="sm" onClick={() => setKycDocs(kycDocs.filter((_, j) => j !== i))}>
                        Remove
                      </Button>
                    </div>
                  ))}
                  <Separator />
                </div>
              )}
              <div className="grid gap-4 sm:grid-cols-2">
                <div>
                  <Label>Document Type *</Label>
                  <Select
                    value={kycForm.watch('documentType')}
                    onValueChange={(v) => kycForm.setValue('documentType', v)}
                  >
                    <SelectTrigger><SelectValue /></SelectTrigger>
                    <SelectContent>
                      <SelectItem value="AADHAAR">Aadhaar Card</SelectItem>
                      <SelectItem value="PAN">PAN Card</SelectItem>
                      <SelectItem value="PASSPORT">Passport</SelectItem>
                      <SelectItem value="DRIVING_LICENSE">Driving License</SelectItem>
                      <SelectItem value="VOTER_ID">Voter ID</SelectItem>
                    </SelectContent>
                  </Select>
                </div>
                <div>
                  <Label>Document Number *</Label>
                  <Input {...kycForm.register('documentNumber')} placeholder="Enter document number" />
                  {kycForm.formState.errors.documentNumber && (
                    <p className="text-xs text-destructive mt-1">{kycForm.formState.errors.documentNumber.message}</p>
                  )}
                </div>
              </div>
              <Button
                type="button"
                variant="secondary"
                onClick={kycForm.handleSubmit(addKyc)}
              >
                + Add Document
              </Button>
            </div>
          )}

          {currentStep === 3 && (
            <div className="space-y-6">
              {nominees.length > 0 && (
                <div className="space-y-2">
                  <p className="text-sm font-medium">Added Nominees</p>
                  {nominees.map((n, i) => (
                    <div key={i} className="flex items-center justify-between rounded-lg border p-3">
                      <div>
                        <p className="text-sm font-medium">{n.fullName}</p>
                        <p className="text-xs text-muted-foreground">
                          {n.relationship} {n.percentage ? `— ${n.percentage}%` : ''}
                        </p>
                      </div>
                      <Button variant="ghost" size="sm" onClick={() => setNominees(nominees.filter((_, j) => j !== i))}>
                        Remove
                      </Button>
                    </div>
                  ))}
                  <Separator />
                </div>
              )}
              <div className="grid gap-4 sm:grid-cols-2">
                <div>
                  <Label>Full Name *</Label>
                  <Input {...nomineeForm.register('fullName')} placeholder="Nominee full name" />
                  {nomineeForm.formState.errors.fullName && (
                    <p className="text-xs text-destructive mt-1">{nomineeForm.formState.errors.fullName.message}</p>
                  )}
                </div>
                <div>
                  <Label>Relationship *</Label>
                  <Select
                    value={nomineeForm.watch('relationship') || ''}
                    onValueChange={(v) => nomineeForm.setValue('relationship', v)}
                  >
                    <SelectTrigger><SelectValue placeholder="Select relationship" /></SelectTrigger>
                    <SelectContent>
                      <SelectItem value="SPOUSE">Spouse</SelectItem>
                      <SelectItem value="CHILD">Child</SelectItem>
                      <SelectItem value="PARENT">Parent</SelectItem>
                      <SelectItem value="SIBLING">Sibling</SelectItem>
                      <SelectItem value="OTHER">Other</SelectItem>
                    </SelectContent>
                  </Select>
                </div>
                <div>
                  <Label>Date of Birth</Label>
                  <Input type="date" {...nomineeForm.register('dateOfBirth')} />
                </div>
                <div>
                  <Label>Contact Number</Label>
                  <Input {...nomineeForm.register('contactNumber')} placeholder="Phone number" />
                </div>
                <div>
                  <Label>Share Percentage</Label>
                  <Input type="number" {...nomineeForm.register('percentage')} placeholder="e.g. 100" />
                </div>
                <div>
                  <Label>Address</Label>
                  <Input {...nomineeForm.register('address')} placeholder="Nominee address" />
                </div>
              </div>
              <Button
                type="button"
                variant="secondary"
                onClick={nomineeForm.handleSubmit(addNominee)}
              >
                + Add Nominee
              </Button>
            </div>
          )}
        </CardContent>
      </Card>

      {/* Navigation Buttons */}
      <div className="flex justify-between">
        <Button
          variant="outline"
          onClick={handleBack}
          disabled={currentStep === 0}
        >
          <ArrowLeft className="mr-1 h-4 w-4" /> Previous
        </Button>
        {currentStep < steps.length - 1 ? (
          <Button onClick={handleNext}>
            Next <ArrowRight className="ml-1 h-4 w-4" />
          </Button>
        ) : (
          <Button
            onClick={handleSubmit}
            disabled={createMutation.isPending}
          >
            {createMutation.isPending ? 'Registering...' : 'Register Customer'}
          </Button>
        )}
      </div>
    </div>
  );
}
