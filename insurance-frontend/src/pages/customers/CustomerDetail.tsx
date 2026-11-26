import { useParams, useNavigate } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import {
  ArrowLeft, Mail, Phone, MapPin, FileText, Users,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Separator } from '@/components/ui/separator';
import { Skeleton } from '@/components/ui/skeleton';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { customerService } from '@/services/customerService';

export default function CustomerDetail() {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();

  const { data: customer, isLoading } = useQuery({
    queryKey: ['customer', id],
    queryFn: async () => {
      const res = await customerService.getById(Number(id));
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

  if (!customer) {
    return (
      <div className="p-4 md:p-6">
        <p className="text-muted-foreground">Customer not found.</p>
      </div>
    );
  }

  const age = customer.dateOfBirth
    ? Math.floor((Date.now() - new Date(customer.dateOfBirth).getTime()) / 31557600000)
    : null;

  return (
    <div className="p-4 md:p-6 space-y-6">
      <div className="flex items-center gap-4">
        <Button variant="ghost" size="sm" onClick={() => navigate('/customers')}>
          <ArrowLeft className="mr-1 h-4 w-4" /> Back
        </Button>
        <div className="flex-1">
          <h2 className="text-2xl font-semibold">
            {customer.firstName} {customer.lastName}
          </h2>
          <p className="text-sm text-muted-foreground font-mono">{customer.customerId}</p>
        </div>
        <Badge
          variant="secondary"
          className={customer.status === 'ACTIVE'
            ? 'bg-emerald-500/10 text-emerald-700 dark:text-emerald-400'
            : 'bg-gray-500/10 text-gray-700'}
        >
          {customer.status}
        </Badge>
      </div>

      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <Card>
          <CardContent className="flex items-center gap-3 p-4">
            <Mail className="h-5 w-5 text-muted-foreground" />
            <div className="min-w-0">
              <p className="text-xs text-muted-foreground">Email</p>
              <p className="truncate text-sm font-medium">{customer.email}</p>
            </div>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="flex items-center gap-3 p-4">
            <Phone className="h-5 w-5 text-muted-foreground" />
            <div>
              <p className="text-xs text-muted-foreground">Mobile</p>
              <p className="text-sm font-medium">{customer.mobileNumber}</p>
            </div>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="flex items-center gap-3 p-4">
            <Users className="h-5 w-5 text-muted-foreground" />
            <div>
              <p className="text-xs text-muted-foreground">Age / Gender</p>
              <p className="text-sm font-medium">
                {age ? `${age} years` : '—'} {customer.gender ? `/ ${customer.gender}` : ''}
              </p>
            </div>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="flex items-center gap-3 p-4">
            <FileText className="h-5 w-5 text-muted-foreground" />
            <div>
              <p className="text-xs text-muted-foreground">Registered</p>
              <p className="text-sm font-medium">
                {customer.registrationDate
                  ? new Date(customer.registrationDate).toLocaleDateString('en-IN')
                  : '—'}
              </p>
            </div>
          </CardContent>
        </Card>
      </div>

      <Tabs defaultValue="personal">
        <TabsList>
          <TabsTrigger value="personal">Personal Info</TabsTrigger>
          <TabsTrigger value="address">Addresses</TabsTrigger>
          <TabsTrigger value="kyc">KYC Documents</TabsTrigger>
          <TabsTrigger value="nominees">Nominees</TabsTrigger>
        </TabsList>

        <TabsContent value="personal">
          <Card>
            <CardContent className="p-6">
              <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
                {[
                  ['Full Name', [customer.firstName, customer.middleName, customer.lastName].filter(Boolean).join(' ')],
                  ['Date of Birth', customer.dateOfBirth ? new Date(customer.dateOfBirth).toLocaleDateString('en-IN') : '—'],
                  ['Gender', customer.gender || '—'],
                  ['Marital Status', customer.maritalStatus || '—'],
                  ['Nationality', customer.nationality || '—'],
                  ['Occupation', customer.occupation || '—'],
                  ['Annual Income', customer.annualIncome ? `₹${Number(customer.annualIncome).toLocaleString('en-IN')}` : '—'],
                  ['Alternate Mobile', customer.alternateMobile || '—'],
                ].map(([label, value]) => (
                  <div key={label as string}>
                    <p className="text-xs text-muted-foreground">{label}</p>
                    <p className="text-sm font-medium">{value}</p>
                  </div>
                ))}
              </div>
              {customer.notes && (
                <>
                  <Separator className="my-4" />
                  <div>
                    <p className="text-xs text-muted-foreground">Notes</p>
                    <p className="text-sm">{customer.notes}</p>
                  </div>
                </>
              )}
            </CardContent>
          </Card>
        </TabsContent>

        <TabsContent value="address">
          <Card>
            <CardContent className="p-6">
              {customer.addresses && customer.addresses.length > 0 ? (
                <div className="space-y-4">
                  {customer.addresses.map((addr, i) => (
                    <div key={addr.id || i} className="rounded-lg border p-4">
                      <div className="flex items-center gap-2 mb-2">
                        <MapPin className="h-4 w-4 text-muted-foreground" />
                        <Badge variant="outline" className="text-xs">{addr.addressType}</Badge>
                      </div>
                      <p className="text-sm">{addr.addressLine1}</p>
                      {addr.addressLine2 && <p className="text-sm">{addr.addressLine2}</p>}
                      <p className="text-sm">{addr.city}, {addr.state} - {addr.pinCode}</p>
                      <p className="text-sm text-muted-foreground">{addr.country}</p>
                    </div>
                  ))}
                </div>
              ) : (
                <p className="text-sm text-muted-foreground">No addresses on file.</p>
              )}
            </CardContent>
          </Card>
        </TabsContent>

        <TabsContent value="kyc">
          <Card>
            <CardContent className="p-6">
              {customer.kycDocuments && customer.kycDocuments.length > 0 ? (
                <div className="space-y-3">
                  {customer.kycDocuments.map((kyc, i) => (
                    <div key={kyc.id || i} className="flex items-center justify-between rounded-lg border p-4">
                      <div>
                        <p className="text-sm font-medium">{kyc.documentType}</p>
                        <p className="text-xs text-muted-foreground font-mono">{kyc.documentNumber}</p>
                      </div>
                      <Badge
                        variant="secondary"
                        className={
                          kyc.kycStatus === 'VERIFIED'
                            ? 'bg-emerald-500/10 text-emerald-700 dark:text-emerald-400'
                            : kyc.kycStatus === 'REJECTED'
                            ? 'bg-red-500/10 text-red-700 dark:text-red-400'
                            : 'bg-amber-500/10 text-amber-700 dark:text-amber-400'
                        }
                      >
                        {kyc.kycStatus}
                      </Badge>
                    </div>
                  ))}
                </div>
              ) : (
                <p className="text-sm text-muted-foreground">No KYC documents uploaded.</p>
              )}
            </CardContent>
          </Card>
        </TabsContent>

        <TabsContent value="nominees">
          <Card>
            <CardContent className="p-6">
              {customer.nominees && customer.nominees.length > 0 ? (
                <div className="space-y-3">
                  {customer.nominees.map((nom, i) => (
                    <div key={nom.id || i} className="rounded-lg border p-4">
                      <div className="flex items-center justify-between">
                        <p className="text-sm font-medium">{nom.fullName}</p>
                        {nom.percentage && (
                          <Badge variant="outline">{nom.percentage}%</Badge>
                        )}
                      </div>
                      <p className="text-xs text-muted-foreground">{nom.relationship}</p>
                      {nom.contactNumber && (
                        <p className="text-xs text-muted-foreground mt-1">Phone: {nom.contactNumber}</p>
                      )}
                    </div>
                  ))}
                </div>
              ) : (
                <p className="text-sm text-muted-foreground">No nominees added.</p>
              )}
            </CardContent>
          </Card>
        </TabsContent>
      </Tabs>
    </div>
  );
}
