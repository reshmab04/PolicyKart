import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { useNavigate } from 'react-router-dom';
import {
  Search, Heart, Car, Plane, Shield, Activity, ArrowRight, GitCompareArrows,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardFooter } from '@/components/ui/card';
import { Input } from '@/components/ui/input';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { Tabs, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { productService, type Product } from '@/services/productService';

const categoryIcons: Record<string, typeof Heart> = {
  HEALTH: Heart,
  LIFE: Shield,
  TERM: Activity,
  MOTOR: Car,
  TRAVEL: Plane,
};

const categoryColors: Record<string, string> = {
  HEALTH: 'bg-rose-500/10 text-rose-700 dark:text-rose-400',
  LIFE: 'bg-blue-500/10 text-blue-700 dark:text-blue-400',
  TERM: 'bg-violet-500/10 text-violet-700 dark:text-violet-400',
  MOTOR: 'bg-amber-500/10 text-amber-700 dark:text-amber-400',
  TRAVEL: 'bg-teal-500/10 text-teal-700 dark:text-teal-400',
};

export default function ProductCatalog() {
  const navigate = useNavigate();
  const [category, setCategory] = useState('ALL');
  const [search, setSearch] = useState('');

  const { data: products, isLoading } = useQuery({
    queryKey: ['products', category],
    queryFn: async () => {
      const res = await productService.getAll(category !== 'ALL' ? category : undefined);
      return res.data.data;
    },
  });

  const filtered = products?.filter((p) =>
    !search || p.productName.toLowerCase().includes(search.toLowerCase())
      || p.description?.toLowerCase().includes(search.toLowerCase())
  );

  return (
    <div className="p-4 md:p-6 space-y-6">
      <div>
        <h2 className="text-2xl font-semibold">Insurance Products</h2>
        <p className="text-sm text-muted-foreground">
          Browse our range of insurance products
        </p>
      </div>

      <div className="flex justify-end">
        <Button variant="outline" size="sm" onClick={() => navigate('/products/compare')}>
          <GitCompareArrows className="mr-1.5 h-4 w-4" />
          Compare Plans
        </Button>
      </div>

      <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <Tabs value={category} onValueChange={setCategory}>
          <TabsList>
            <TabsTrigger value="ALL">All</TabsTrigger>
            <TabsTrigger value="HEALTH">Health</TabsTrigger>
            <TabsTrigger value="LIFE">Life</TabsTrigger>
            <TabsTrigger value="TERM">Term</TabsTrigger>
            <TabsTrigger value="MOTOR">Motor</TabsTrigger>
            <TabsTrigger value="TRAVEL">Travel</TabsTrigger>
          </TabsList>
        </Tabs>
        <div className="relative sm:w-72">
          <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
          <Input
            placeholder="Search products..."
            className="pl-9"
            value={search}
            onChange={(e) => setSearch(e.target.value)}
          />
        </div>
      </div>

      {isLoading ? (
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
          {Array.from({ length: 6 }).map((_, i) => (
            <Skeleton key={i} className="h-56" />
          ))}
        </div>
      ) : !filtered || filtered.length === 0 ? (
        <div className="flex flex-col items-center justify-center p-12 text-center">
          <Shield className="h-12 w-12 text-muted-foreground/50" />
          <h3 className="mt-4 text-lg font-semibold">No products found</h3>
          <p className="mt-1 text-sm text-muted-foreground">
            {search ? 'Try a different search term' : 'No products in this category'}
          </p>
        </div>
      ) : (
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
          {filtered.map((product) => (
            <ProductCard key={product.id} product={product} onClick={() => navigate(`/products/${product.id}`)} />
          ))}
        </div>
      )}
    </div>
  );
}

function ProductCard({ product, onClick }: { product: Product; onClick: () => void }) {
  const Icon = categoryIcons[product.category] || Shield;
  const colorClass = categoryColors[product.category] || '';

  return (
    <Card className="flex flex-col hover:shadow-md transition-shadow cursor-pointer" onClick={onClick}>
      <CardContent className="flex-1 p-5">
        <div className="flex items-start justify-between mb-3">
          <div className={`rounded-lg p-2.5 ${colorClass}`}>
            <Icon className="h-5 w-5" />
          </div>
          <Badge variant="secondary" className={colorClass}>
            {product.category}
          </Badge>
        </div>
        <h3 className="font-semibold mb-1">{product.productName}</h3>
        <p className="text-sm text-muted-foreground line-clamp-2 mb-3">
          {product.description || 'Comprehensive insurance coverage for your needs'}
        </p>
        <div className="flex items-baseline gap-1">
          {product.basePremium && (
            <>
              <span className="text-lg font-bold">
                ₹{Number(product.basePremium).toLocaleString('en-IN')}
              </span>
              <span className="text-xs text-muted-foreground">/ year</span>
            </>
          )}
        </div>
        {product.insuranceProvider && (
          <p className="text-xs text-muted-foreground mt-1">
            by {product.insuranceProvider}
          </p>
        )}
      </CardContent>
      <CardFooter className="border-t p-3">
        <Button variant="ghost" size="sm" className="w-full justify-between">
          View Details <ArrowRight className="h-4 w-4" />
        </Button>
      </CardFooter>
    </Card>
  );
}
