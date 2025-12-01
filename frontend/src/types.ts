export type Product = {
  id?: number | string;
  name?: string;
  productName?: string;
  title?: string;
  category?: string;
  categoryName?: string;
  price?: number;
  unitPrice?: number;
  listPrice?: number;
  inStock?: boolean | string | number;
  available?: boolean | string | number;
  stockAvailable?: boolean | string | number;
  vendor?: string;
  supplier?: string;
  seller?: string;
  trending?: boolean;
  popularityScore?: number;
  trendReason?: string;
  [key: string]: unknown;
};

export type ProductResponse =
  | {
      products?: Product[];
      items?: Product[];
      content?: Product[];
      totalElements?: number;
      total?: number;
      [key: string]: unknown;
    }
  | Product[];

export type UiState = 'idle' | 'loading' | 'error' | 'empty' | 'ready';

export type ProductInventory = {
  id?: number | string;
  sku?: string;
  name?: string;
  category?: string;
  quantity?: number;
};

export type CategoryTotal = {
  category?: string;
  totalQuantity?: number;
  productCount?: number;
};

export type InventorySummary = {
  totalProducts?: number;
  totalQuantity?: number;
  categoriesCount?: number;
};

export type InventorySummaryResponse = {
  products?: ProductInventory[];
  categoryTotals?: CategoryTotal[];
  overallSummary?: InventorySummary;
};

export type TrendingProduct = {
  id?: number | string;
  sku?: string;
  name?: string;
  category?: string;
  price?: number;
  availableQuantity?: number;
  popularityScore?: number;
  trendReason?: string;
};

export type TrendingCategory = {
  name: string;
  totalPurchases: number;
  productCount: number;
  shareOfActivity: number;
};

export type TrendingInsights = {
  products: TrendingProduct[];
  categories: TrendingCategory[];
  refreshedAt: string;
  productsAnalyzed: number;
};

export type PriceDistributionBin = {
  rangeStart: number;
  rangeEnd: number;
  count: number;
};
