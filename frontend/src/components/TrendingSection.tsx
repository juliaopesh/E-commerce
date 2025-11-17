import React, { useEffect, useState } from 'react';
import type { TrendingInsights, TrendingProduct, TrendingCategory } from '../types';
import { TrendingInsightsService } from '../services/TrendingInsightsService';

const sectionStyles: React.CSSProperties = {
  borderRadius: 18,
  boxShadow: '0 14px 45px rgba(15, 23, 42, 0.55)',
  border: '1px solid rgba(148, 163, 253, 0.18)',
  padding: '16px 18px 14px',
  display: 'flex',
  flexDirection: 'column',
  gap: 16,
  background: 'rgba(12, 16, 34, 0.92)',
};

const headerStyles: React.CSSProperties = {
  display: 'flex',
  flexDirection: 'column',
  gap: 4,
};

const titleStyles: React.CSSProperties = {
  fontSize: 18,
  fontWeight: 600,
  margin: 0,
};

const subtitleStyles: React.CSSProperties = {
  fontSize: 13,
  color: '#9ca3af',
};

const gridStyles: React.CSSProperties = {
  display: 'grid',
  gridTemplateColumns: 'minmax(260px, 2fr) minmax(200px, 1fr)',
  gap: 16,
  flexWrap: 'wrap',
};

const listCardStyles: React.CSSProperties = {
  display: 'flex',
  flexDirection: 'column',
  gap: 10,
};

const listTitleStyles: React.CSSProperties = {
  fontSize: 14,
  letterSpacing: '0.08em',
  textTransform: 'uppercase',
  color: '#9ca3af',
  fontWeight: 600,
};

const pillStyles: React.CSSProperties = {
  padding: '2px 10px',
  borderRadius: 999,
  fontSize: 11,
  letterSpacing: '0.06em',
  background: 'rgba(56, 189, 248, 0.12)',
  color: '#38bdf8',
  border: '1px solid rgba(56, 189, 248, 0.35)',
};

const errorStyles: React.CSSProperties = {
  padding: '10px 12px',
  borderRadius: 10,
  border: '1px solid rgba(248,113,113,0.35)',
  background: 'rgba(248,113,113,0.1)',
  color: '#fecaca',
  fontSize: 13,
};

const loadingStyles: React.CSSProperties = {
  fontSize: 13,
  color: '#94a3b8',
};

const trendCardStyles: React.CSSProperties = {
  padding: '12px',
  borderRadius: 14,
  border: '1px solid rgba(56, 189, 248, 0.12)',
  background: 'rgba(15, 23, 42, 0.8)',
  display: 'flex',
  flexDirection: 'column',
  gap: 6,
};

const productNameStyles: React.CSSProperties = {
  fontSize: 15,
  fontWeight: 600,
  color: '#e5e7eb',
};

const productMetaStyles: React.CSSProperties = {
  fontSize: 12,
  color: '#9ca3af',
};

const progressTrackStyles: React.CSSProperties = {
  width: '100%',
  height: 6,
  borderRadius: 999,
  background: 'rgba(148, 163, 253, 0.18)',
  overflow: 'hidden',
};

const progressFillStyles = (percent: number): React.CSSProperties => ({
  height: '100%',
  width: `${Math.min(100, Math.max(0, percent))}%`,
  background: 'linear-gradient(90deg, #fbbf24, #34d399)',
});

const formatPrice = (value?: number) => {
  if (!value || Number.isNaN(value)) {
    return '-';
  }
  return `$${value.toFixed(2)}`;
};

const formatTimestamp = (timestamp?: string) => {
  if (!timestamp) return '';
  try {
    return new Date(timestamp).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
  } catch (error) {
    return '';
  }
};

// Helper function to filter out invalid product names
const shouldFilterProductName = (name: string | null | undefined): boolean => {
  if (!name) return false;
  const trimmed = name.trim().toLowerCase();
  
  // Hardcoded filter values: "?", "missing", and "damaged"
  if (trimmed === '?' || trimmed === 'missing' || trimmed === 'damaged') {
    return true;
  }
  
  // Also check if the name contains these as substrings
  if (trimmed.includes('missing') || trimmed.includes('damaged')) {
    return true;
  }
  
  return false;
};

export const TrendingSection: React.FC = () => {
  const [insights, setInsights] = useState<TrendingInsights | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const service = new TrendingInsightsService();
    let cancelled = false;

    (async () => {
      const response = await service.getTrendingInsights();
      if (cancelled) {
        return;
      }
      if (!response) {
        setError('Unable to load trending insights right now.');
      } else {
        setInsights(response);
      }
      setLoading(false);
    })();

    return () => {
      cancelled = true;
    };
  }, []);

  const renderProducts = (products: TrendingProduct[]) => {
    // Filter out products with invalid names: "?", "missing", and "damaged"
    const filteredProducts = products.filter((product) => 
      !shouldFilterProductName(product.name)
    );

    if (!filteredProducts.length) {
      return <span style={loadingStyles}>Not enough data yet.</span>;
    }

    return filteredProducts.map((product) => (
      <div key={product.id || product.sku} style={trendCardStyles}>
        <div style={{ display: 'flex', justifyContent: 'space-between', gap: 12 }}>
          <div>
            <div style={productNameStyles}>{product.name || 'Untitled Product'}</div>
            <div style={productMetaStyles}>
              {product.category || 'Uncategorized'} &middot; {formatPrice(product.price)}
            </div>
          </div>
          <span style={pillStyles}>{Math.min(100, Math.round(product.popularityScore ?? 0))}%</span>
        </div>
        <div style={productMetaStyles}>{product.trendReason || 'Popular with local buyers'}</div>
        <div style={progressTrackStyles}>
          <div style={progressFillStyles(product.popularityScore ?? 0)}></div>
        </div>
      </div>
    ));
  };

  const renderCategories = (categories: TrendingCategory[]) => {
    if (!categories.length) {
      return <span style={loadingStyles}>No categories trending yet.</span>;
    }

    return categories.map((category) => (
      <div key={category.name} style={trendCardStyles}>
        <div style={{ display: 'flex', justifyContent: 'space-between' }}>
          <div style={productNameStyles}>{category.name}</div>
          <span style={productMetaStyles}>{category.totalPurchases.toLocaleString()} sold</span>
        </div>
        <div style={productMetaStyles}>
          {category.productCount} local sellers &middot; {category.shareOfActivity.toFixed(1)}% of activity
        </div>
        <div style={progressTrackStyles}>
          <div style={progressFillStyles(category.shareOfActivity)}></div>
        </div>
      </div>
    ));
  };

  return (
    <section style={sectionStyles}>
      <div style={{ display: 'flex', justifyContent: 'space-between', gap: 12, flexWrap: 'wrap' }}>
        <div style={headerStyles}>
          <h2 style={titleStyles}>Trending in Your Area</h2>
          <p style={subtitleStyles}>Automatically updated from real purchase activity</p>
        </div>
        <div style={{ textAlign: 'right' }}>
          {insights?.productsAnalyzed ? (
            <div style={{ fontSize: 12, color: '#9ca3af' }}>
              Based on {insights.productsAnalyzed} popular items
            </div>
          ) : null}
          {insights?.refreshedAt ? (
            <div style={{ fontSize: 11, color: '#6b7280' }}>
              Updated {formatTimestamp(insights.refreshedAt)}
            </div>
          ) : null}
        </div>
      </div>

      {loading ? (
        <span style={loadingStyles}>Scanning local orders&hellip;</span>
      ) : error ? (
        <div style={errorStyles}>{error}</div>
      ) : insights ? (
        <div style={gridStyles}>
          <div style={listCardStyles}>
            <span style={listTitleStyles}>Products</span>
            {renderProducts(insights.products || [])}
          </div>
          <div style={listCardStyles}>
            <span style={listTitleStyles}>Categories</span>
            {renderCategories(insights.categories || [])}
          </div>
        </div>
      ) : null}
    </section>
  );
};
