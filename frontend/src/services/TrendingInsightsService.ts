import type { Product, ProductResponse, TrendingInsights } from '../types';

const TRENDING_API = '/api/products/trending';
const SEARCH_API = '/api/products/search';
const FALLBACK_PRODUCT_LIMIT = 6;
const FALLBACK_CATEGORY_LIMIT = 4;

export class TrendingInsightsService {
  async getTrendingInsights(): Promise<TrendingInsights | null> {
    const primary = await this.fetchTrendingInsights();
    if (primary && this.hasSignals(primary)) {
      return primary;
    }

    const fallback = await this.buildFallbackInsights();
    if (fallback) {
      return fallback;
    }
    return primary;
  }

  private hasSignals(insights: TrendingInsights): boolean {
    return Boolean((insights.products && insights.products.length) || (insights.categories && insights.categories.length));
  }

  private async fetchTrendingInsights(): Promise<TrendingInsights | null> {
    try {
      const response = await fetch(TRENDING_API);
      if (!response.ok) {
        throw new Error(`HTTP ${response.status}: ${response.statusText}`);
      }
      return await response.json();
    } catch (error) {
      console.error('Failed to fetch trending insights:', error);
      return null;
    }
  }

  private async buildFallbackInsights(): Promise<TrendingInsights | null> {
    try {
      const params = new URLSearchParams({
        size: '200',
        sort: 'availableQuantity,DESC',
      });
      const response = await fetch(`${SEARCH_API}?${params.toString()}`);
      if (!response.ok) {
        throw new Error(`HTTP ${response.status}: ${response.statusText}`);
      }
      const payload = (await response.json()) as ProductResponse | Product[];
      const products = this.normalizeProducts(payload);
      if (!products.length) {
        return null;
      }

      const fallbackProducts = this.buildFallbackProducts(products);
      const fallbackCategories = this.buildFallbackCategories(products);

      return {
        products: fallbackProducts,
        categories: fallbackCategories,
        refreshedAt: new Date().toISOString(),
        productsAnalyzed: products.length,
      };
    } catch (error) {
      console.error('Failed to build fallback insights:', error);
      return null;
    }
  }

  private buildFallbackProducts(products: Product[]) {
    const maxAvailable = products.reduce((max, product) => Math.max(max, this.getAvailable(product)), 0) || 1;
    return products.slice(0, FALLBACK_PRODUCT_LIMIT).map((product, index) => {
      const available = this.getAvailable(product);
      const score = Math.max(35, Math.min(100, Math.round((available / maxAvailable) * 100)));
      return {
        id: product.id ?? product.sku ?? `fallback-${index}`,
        sku: product.sku,
        name: product.name ?? product.productName ?? product.title ?? 'Untitled Product',
        category: product.category ?? product.categoryName ?? 'Uncategorized',
        price: this.getPrice(product),
        availableQuantity: available,
        popularityScore: score,
        trendReason: this.describePopularity(score),
      };
    });
  }

  private buildFallbackCategories(products: Product[]) {
    const rollups = new Map<
      string,
      {
        totalPurchases: number;
        productCount: number;
      }
    >();

    products.forEach((product) => {
      const category = product.category ?? product.categoryName ?? 'Uncategorized';
      const stats = rollups.get(category) ?? { totalPurchases: 0, productCount: 0 };
      stats.totalPurchases += this.getAvailable(product);
      stats.productCount += 1;
      rollups.set(category, stats);
    });

    const totals = Array.from(rollups.entries());
    const grandTotal = totals.reduce((sum, [_, stats]) => sum + stats.totalPurchases, 0) || 1;

    return totals
      .sort((a, b) => b[1].totalPurchases - a[1].totalPurchases)
      .slice(0, FALLBACK_CATEGORY_LIMIT)
      .map(([name, stats]) => ({
        name,
        totalPurchases: stats.totalPurchases,
        productCount: stats.productCount,
        shareOfActivity: Math.round(((stats.totalPurchases / grandTotal) * 100 + Number.EPSILON) * 10) / 10,
      }));
  }

  private normalizeProducts(data: ProductResponse | Product[] | null): Product[] {
    if (!data) return [];
    if (Array.isArray(data)) return data;
    if (Array.isArray((data as ProductResponse).products)) return (data as ProductResponse).products as Product[];
    if (Array.isArray((data as ProductResponse).items)) return (data as ProductResponse).items as Product[];
    if (Array.isArray((data as ProductResponse).content)) return (data as ProductResponse).content as Product[];
    return [];
  }

  private getAvailable(product: Product): number {
    const raw = product.availableQuantity ?? product.inStock ?? product.available ?? product.stockAvailable;
    const num = typeof raw === 'number' ? raw : Number(raw);
    return Number.isFinite(num) ? Math.max(0, num) : 0;
  }

  private getPrice(product: Product): number {
    const raw = product.price ?? product.unitPrice ?? product.listPrice;
    const num = typeof raw === 'number' ? raw : Number(raw);
    return Number.isFinite(num) ? num : 0;
  }

  private describePopularity(score: number): string {
    if (score >= 80) return 'Neighborhood favorite';
    if (score >= 60) return 'Selling quickly';
    if (score >= 45) return 'Gaining momentum';
    return 'Freshly stocked';
  }
}
