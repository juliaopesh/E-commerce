import React, { useEffect, useState, useMemo } from 'react';
import { BarChart, Bar, PieChart, Pie, Cell, XAxis, YAxis, CartesianGrid, Tooltip, Legend, ResponsiveContainer } from 'recharts';
import { InventoryService } from '../services/InventoryService';
import { PriceDistributionChart } from '../components/PriceDistributionChart';
import type { InventorySummaryResponse, ProductInventory } from '../types';

const COLORS = [
  '#38bdf8',
  '#8b5cf6',
  '#ec4899',
  '#f59e0b',
  '#10b981',
  '#ef4444',
  '#06b6d4',
  '#a855f7',
  '#f97316',
  '#14b8a6',
];

const pageStyles: React.CSSProperties = {
  flex: 1,
  padding: '16px',
  display: 'flex',
  flexDirection: 'column',
  gap: 20,
  maxWidth: '1400px',
  margin: '0 auto',
  width: '100%',
};

const sectionStyles: React.CSSProperties = {
  borderRadius: 18,
  boxShadow: '0 18px 40px rgba(2, 6, 23, 0.85)',
  border: '1px solid rgba(31, 41, 55, 0.9)',
  padding: '20px 24px',
  background: 'rgba(5, 8, 20, 0.96)',
};

const titleStyles: React.CSSProperties = {
  fontSize: 20,
  fontWeight: 600,
  margin: '0 0 16px 0',
  color: '#e5e7eb',
};

const summaryGridStyles: React.CSSProperties = {
  display: 'grid',
  gridTemplateColumns: 'repeat(auto-fit, minmax(min(100%, 180px), 1fr))',
  gap: 16,
  marginBottom: 24,
};

const summaryCardStyles: React.CSSProperties = {
  padding: '16px 20px',
  borderRadius: 12,
  background: 'rgba(56, 189, 248, 0.08)',
  border: '1px solid rgba(56, 189, 248, 0.2)',
};

const summaryLabelStyles: React.CSSProperties = {
  fontSize: 12,
  textTransform: 'uppercase',
  letterSpacing: '0.1em',
  color: '#9ca3af',
  marginBottom: 8,
};

const summaryValueStyles: React.CSSProperties = {
  fontSize: 28,
  fontWeight: 700,
  color: '#38bdf8',
};

const chartContainerStyles: React.CSSProperties = {
  display: 'grid',
  gridTemplateColumns: 'repeat(auto-fit, minmax(min(100%, 400px), 1fr))',
  gap: 24,
  marginTop: 16,
};

const tableWrapperStyles: React.CSSProperties = {
  marginTop: 16,
  borderRadius: 10,
  overflowX: 'auto',
  overflowY: 'auto',
  border: '1px solid rgba(31, 41, 55, 0.9)',
  maxHeight: '600px',
};

const tableStyles: React.CSSProperties = {
  width: '100%',
  borderCollapse: 'collapse',
  fontSize: 13,
};

const thStyles: React.CSSProperties = {
  padding: '12px 16px',
  textAlign: 'left',
  background: 'rgba(9, 9, 15, 0.98)',
  fontSize: 11,
  textTransform: 'uppercase',
  letterSpacing: '0.12em',
  color: '#9ca3af',
  fontWeight: 600,
  position: 'sticky',
  top: 0,
  zIndex: 10,
};

const tdStyles: React.CSSProperties = {
  padding: '10px 16px',
  borderBottom: '1px solid rgba(31, 41, 55, 0.9)',
  color: '#e5e7eb',
};

const loadingStyles: React.CSSProperties = {
  padding: '40px',
  textAlign: 'center',
  color: '#9ca3af',
  fontSize: 14,
};

const errorStyles: React.CSSProperties = {
  padding: '20px',
  borderRadius: 10,
  background: 'rgba(248, 113, 113, 0.08)',
  color: '#f97373',
  border: '1px solid rgba(248, 113, 113, 0.38)',
  fontSize: 14,
};

const emptyStyles: React.CSSProperties = {
  padding: '40px',
  textAlign: 'center',
  color: '#9ca3af',
  fontSize: 14,
  border: '1px dashed rgba(75, 85, 99, 0.7)',
  borderRadius: 10,
};

const inputStyles: React.CSSProperties = {
  padding: '8px 12px',
  borderRadius: 8,
  border: '1px solid rgba(31, 41, 55, 0.9)',
  background: 'rgba(9, 9, 15, 0.96)',
  color: '#e5e7eb',
  fontSize: 13,
  outline: 'none',
  width: '100%',
};

const selectStyles: React.CSSProperties = {
  ...inputStyles,
  cursor: 'pointer',
};

const inlineInputStyles: React.CSSProperties = {
  width: 90,
  padding: '6px 10px',
  borderRadius: 8,
  border: '1px solid rgba(31, 41, 55, 0.9)',
  background: 'rgba(9, 9, 15, 0.96)',
  color: '#e5e7eb',
  fontSize: 12,
  outline: 'none',
};

const updateButtonStyles: React.CSSProperties = {
  padding: '6px 10px',
  borderRadius: 8,
  border: '1px solid rgba(56, 189, 248, 0.38)',
  background: 'rgba(56, 189, 248, 0.12)',
  color: '#38bdf8',
  cursor: 'pointer',
  fontSize: 12,
  fontWeight: 600,
};

const updateButtonDisabledStyles: React.CSSProperties = {
  ...updateButtonStyles,
  opacity: 0.6,
  cursor: 'not-allowed',
};

const statusMessageStyles: React.CSSProperties = {
  fontSize: 12,
  color: '#9ca3af',
  marginTop: 8,
};

const filterContainerStyles: React.CSSProperties = {
  display: 'flex',
  flexDirection: 'column',
  gap: 12,
  marginBottom: 16,
  padding: '16px',
  background: 'rgba(9, 9, 15, 0.5)',
  borderRadius: 10,
  border: '1px solid rgba(31, 41, 55, 0.5)',
};

const filterRowStyles: React.CSSProperties = {
  display: 'grid',
  gridTemplateColumns: 'repeat(auto-fit, minmax(200px, 1fr))',
  gap: 12,
};

const labelStyles: React.CSSProperties = {
  fontSize: 11,
  textTransform: 'uppercase',
  letterSpacing: '0.1em',
  color: '#9ca3af',
  marginBottom: 6,
  display: 'block',
};

const sortButtonStyles: React.CSSProperties = {
  background: 'transparent',
  border: 'none',
  color: '#9ca3af',
  cursor: 'pointer',
  padding: '4px 8px',
  fontSize: 11,
  textTransform: 'uppercase',
  letterSpacing: '0.1em',
  display: 'flex',
  alignItems: 'center',
  gap: 4,
};

const sortButtonActiveStyles: React.CSSProperties = {
  ...sortButtonStyles,
  color: '#38bdf8',
};

// Helper function to filter invalid product names (same logic as ProductSearchService)
const shouldFilterProductName = (name: string | null | undefined): boolean => {
  if (!name) return false;
  const trimmed = name.trim();
  
  const invalidNames = new Set([
    '?',
    '??',
    '?? missing',
    '???',
    '?????',
    '""damages""',
    '???lost',
    'display',
    'lost',
    '?missing',
    '????damages????',
    '?display?',
    '?lost',
    'damaged', // Explicitly filter out "damaged"
  ]);
  
  if (invalidNames.has(trimmed)) {
    return true;
  }
  
  const normalized = trimmed.toLowerCase().replace(/[?"]/g, '');
  const invalidPatterns = ['display', 'lost', 'damages', 'missing', 'damaged'];
  
  if (invalidPatterns.includes(normalized)) {
    return true;
  }
  
  const questionMarkOnly = /^[?\s"]+$/.test(trimmed);
  if (questionMarkOnly) {
    return true;
  }
  
  return false;
};

type SortField = 'name' | 'category' | 'quantity' | 'sku';
type SortDirection = 'asc' | 'desc';

const inventoryService = new InventoryService();

export const InventorySummaryPage: React.FC = () => {
  const [data, setData] = useState<InventorySummaryResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [searchQuery, setSearchQuery] = useState('');
  const [categoryFilter, setCategoryFilter] = useState('');
  const [quantityFilter, setQuantityFilter] = useState<'all' | 'zero' | 'inStock'>('all');
  const [sortField, setSortField] = useState<SortField>('name');
  const [sortDirection, setSortDirection] = useState<SortDirection>('asc');
  const [quantityDrafts, setQuantityDrafts] = useState<Record<string, string>>({});
  const [updatingId, setUpdatingId] = useState<string | number | null>(null);
  const [updateMessage, setUpdateMessage] = useState<string | null>(null);

  const syncQuantityDrafts = (products: ProductInventory[]) => {
    const next: Record<string, string> = {};
    products.forEach((p) => {
      if (p && p.id != null) {
        next[String(p.id)] = String(p.quantity ?? 0);
      }
    });
    setQuantityDrafts(next);
  };

  useEffect(() => {
    const fetchData = async () => {
      try {
        setLoading(true);
        setError(null);
        const result = await inventoryService.getInventorySummary();
        if (result) {
          setData(result);
          syncQuantityDrafts(result.products || []);
        } else {
          setError('Failed to load inventory summary. Please try again later.');
        }
      } catch (err) {
        console.error('Error fetching inventory summary:', err);
        setError('An error occurred while loading the inventory summary. Please try again later.');
      } finally {
        setLoading(false);
      }
    };

    fetchData();
  }, []);

  // All hooks must be called before any early returns
  const products = useMemo(() => (data?.products || []).filter((p) => p != null), [data]);
  const categoryTotals = useMemo(() => (data?.categoryTotals || []).filter((cat) => cat != null), [data]);
  const summary = useMemo(() => data?.overallSummary || {}, [data]);

  // Prepare data for charts
  const categoryChartData = useMemo(() => {
    return categoryTotals.map((cat) => ({
      name: cat?.category || 'Uncategorized',
      quantity: cat?.totalQuantity || 0,
      products: cat?.productCount || 0,
    })).filter((item) => item.quantity >= 0);
  }, [categoryTotals]);

  // Filter and sort products for display
  const filteredAndSortedProducts = useMemo(() => {
    const filtered = products.filter((p) => {
      // Search filter
      if (searchQuery) {
        const query = searchQuery.toLowerCase();
        const matchesSearch =
          (p.name || '').toLowerCase().includes(query) ||
          (p.sku || '').toLowerCase().includes(query) ||
          (p.category || '').toLowerCase().includes(query);
        if (!matchesSearch) return false;
      }

      // Category filter
      if (categoryFilter && p.category !== categoryFilter) {
        return false;
      }

      // Quantity filter
      const qty = p.quantity || 0;
      if (quantityFilter === 'zero' && qty !== 0) return false;
      if (quantityFilter === 'inStock' && qty === 0) return false;

      return true;
    });

    // Sort
    filtered.sort((a, b) => {
      let aVal: string | number = '';
      let bVal: string | number = '';

      switch (sortField) {
        case 'name':
          aVal = (a.name || '').toLowerCase();
          bVal = (b.name || '').toLowerCase();
          break;
        case 'category':
          aVal = (a.category || '').toLowerCase();
          bVal = (b.category || '').toLowerCase();
          break;
        case 'quantity':
          aVal = a.quantity || 0;
          bVal = b.quantity || 0;
          break;
        case 'sku':
          aVal = (a.sku || '').toLowerCase();
          bVal = (b.sku || '').toLowerCase();
          break;
      }

      if (typeof aVal === 'string' && typeof bVal === 'string') {
        return sortDirection === 'asc'
          ? aVal.localeCompare(bVal)
          : bVal.localeCompare(aVal);
      } else {
        return sortDirection === 'asc'
          ? (aVal as number) - (bVal as number)
          : (bVal as number) - (aVal as number);
      }
    });

    return filtered;
  }, [products, searchQuery, categoryFilter, quantityFilter, sortField, sortDirection]);

  // Top products by quantity (limit to top 10, filtered)
  const topProducts = useMemo(() => {
    return [...products]
      .filter((p) => !shouldFilterProductName(p.name))
      .sort((a, b) => (b.quantity || 0) - (a.quantity || 0))
      .slice(0, 10)
      .map((p) => ({
        name: p.name || 'Unnamed',
        quantity: p.quantity || 0,
      }));
  }, [products]);

  // Get unique categories for filter dropdown
  const uniqueCategories = useMemo(() => {
    const cats = new Set(products.map((p) => p.category || 'Uncategorized').filter(Boolean));
    return Array.from(cats).sort();
  }, [products]);

  // Helper functions (not hooks, so can be after useMemo)
  const handleSort = (field: SortField) => {
    if (sortField === field) {
      setSortDirection(sortDirection === 'asc' ? 'desc' : 'asc');
    } else {
      setSortField(field);
      setSortDirection('asc');
    }
  };

  const getSortIcon = (field: SortField) => {
    if (sortField !== field) return '↕';
    return sortDirection === 'asc' ? '↑' : '↓';
  };

  const handleQuantityDraftChange = (productId: number | string, value: string) => {
    setQuantityDrafts((prev) => ({
      ...prev,
      [String(productId)]: value,
    }));
  };

  const handleUpdateQuantity = async (product: ProductInventory) => {
    if (!product || product.id == null) {
      setUpdateMessage('Unable to update this product because it has no id.');
      return;
    }

    const rawValue = quantityDrafts[String(product.id)] ?? '';
    const parsedQuantity = Number(rawValue);

    if (Number.isNaN(parsedQuantity) || parsedQuantity < 0) {
      setUpdateMessage('Quantity must be a non-negative number.');
      return;
    }

    setUpdatingId(product.id);
    setUpdateMessage(null);

    const updated = await inventoryService.updateQuantity(product.id, parsedQuantity);
    if (!updated) {
      setUpdateMessage('Failed to update quantity. Please try again.');
      setUpdatingId(null);
      return;
    }

    const newQuantity = updated.quantity ?? parsedQuantity;

    if (data) {
      const targetCategory = product.category || 'Uncategorized';
      const delta = newQuantity - (product.quantity ?? 0);

      const nextProducts = (data.products || []).map((p) =>
        p && p.id === product.id ? { ...p, quantity: newQuantity } : p
      );

      let categoryFound = false;
      const nextCategoryTotals = (data.categoryTotals || []).map((cat) => {
        if (!cat) return cat;
        if ((cat.category || 'Uncategorized') === targetCategory) {
          categoryFound = true;
          return {
            ...cat,
            totalQuantity: (cat.totalQuantity || 0) + delta,
          };
        }
        return cat;
      });

      if (!categoryFound) {
        nextCategoryTotals.push({
          category: targetCategory,
          totalQuantity: newQuantity,
          productCount: 1,
        });
      }

      const nextOverall = {
        ...data.overallSummary,
        totalQuantity: (data.overallSummary?.totalQuantity || 0) + delta,
      };

      const nextData = {
        ...data,
        products: nextProducts,
        categoryTotals: nextCategoryTotals,
        overallSummary: nextOverall,
      };

      setData(nextData);
      syncQuantityDrafts(nextProducts);
    }

    const refreshed = await inventoryService.getInventorySummary();
    if (refreshed) {
      setData(refreshed);
      syncQuantityDrafts(refreshed.products || []);
      setUpdateMessage('Quantity updated.');
    } else {
      setUpdateMessage('Quantity saved, but failed to refresh totals.');
    }

    setUpdatingId(null);
  };

  // Early returns after all hooks
  if (loading) {
    return (
      <div style={pageStyles}>
        <div style={sectionStyles}>
          <div style={loadingStyles}>Loading inventory summary...</div>
        </div>
      </div>
    );
  }

  if (error) {
    return (
      <div style={pageStyles}>
        <div style={sectionStyles}>
          <div style={errorStyles}>{error}</div>
        </div>
      </div>
    );
  }

  if (!data || !data.products || data.products.length === 0) {
    return (
      <div style={pageStyles}>
        <div style={sectionStyles}>
          <h1 style={titleStyles}>Inventory Summary</h1>
          <div style={emptyStyles}>
            No inventory data available. Products will appear here once they are added to the system.
          </div>
        </div>
      </div>
    );
  }

  return (
    <div style={pageStyles}>
      {/* Summary Cards */}
      <div style={sectionStyles}>
        <h1 style={titleStyles}>Inventory Summary</h1>
        <div style={summaryGridStyles}>
          <div style={summaryCardStyles}>
            <div style={summaryLabelStyles}>Total Products</div>
            <div style={summaryValueStyles}>{summary.totalProducts || 0}</div>
          </div>
          <div style={summaryCardStyles}>
            <div style={summaryLabelStyles}>Total Quantity</div>
            <div style={summaryValueStyles}>{summary.totalQuantity?.toLocaleString() || 0}</div>
          </div>
          <div style={summaryCardStyles}>
            <div style={summaryLabelStyles}>Categories</div>
            <div style={summaryValueStyles}>{summary.categoriesCount || 0}</div>
          </div>
        </div>
      </div>

      {/* Price Distribution Chart */}
      {uniqueCategories.length > 0 && (
        <PriceDistributionChart categories={uniqueCategories} />
      )}

      {/* Charts */}
      {categoryChartData.length > 0 && (
        <div style={sectionStyles}>
          <h2 style={titleStyles}>Inventory Distribution</h2>
          <div style={chartContainerStyles}>
            {/* Bar Chart - Category Totals */}
            <div>
              <h3 style={{ fontSize: 16, fontWeight: 500, marginBottom: 16, color: '#e5e7eb' }}>
                By Category (Quantity)
              </h3>
              <ResponsiveContainer width="100%" height={300}>
                <BarChart data={categoryChartData}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#1f2937" />
                  <XAxis
                    dataKey="name"
                    angle={-45}
                    textAnchor="end"
                    height={100}
                    tick={{ fill: '#9ca3af', fontSize: 11 }}
                  />
                  <YAxis tick={{ fill: '#9ca3af', fontSize: 11 }} />
                  <Tooltip
                    contentStyle={{
                      background: 'rgba(5, 8, 20, 0.98)',
                      border: '1px solid rgba(31, 41, 55, 0.9)',
                      borderRadius: 8,
                      color: '#e5e7eb',
                    }}
                  />
                  <Legend wrapperStyle={{ color: '#9ca3af' }} />
                  <Bar dataKey="quantity" fill="#38bdf8" name="Total Quantity" />
                </BarChart>
              </ResponsiveContainer>
            </div>

            {/* Pie Chart - Category Distribution */}
            <div>
              <h3 style={{ fontSize: 16, fontWeight: 500, marginBottom: 16, color: '#e5e7eb' }}>
                Category Distribution
              </h3>
              <ResponsiveContainer width="100%" height={300}>
                <PieChart>
                  <Pie
                    data={categoryChartData}
                    cx="50%"
                    cy="50%"
                    labelLine={false}
                    label={false}
                    outerRadius={80}
                    fill="#8884d8"
                    dataKey="quantity"
                  >
                    {categoryChartData.map((entry, index) => (
                      <Cell key={`cell-${index}`} fill={COLORS[index % COLORS.length]} />
                    ))}
                  </Pie>
                  <Tooltip
                    formatter={(value: number, name: string, props: { payload: { quantity: number; name: string } }) => {
                      const total = categoryChartData.reduce((sum, d) => sum + d.quantity, 0);
                      const percent = total > 0 ? ((props.payload.quantity / total) * 100).toFixed(1) : '0';
                      return [`${value.toLocaleString()} (${percent}%)`, props.payload.name];
                    }}
                    contentStyle={{
                      background: 'rgba(5, 8, 20, 0.98)',
                      border: '1px solid rgba(31, 41, 55, 0.9)',
                      borderRadius: 8,
                      color: '#e5e7eb',
                    }}
                  />
                  <Legend
                    wrapperStyle={{ color: '#9ca3af', fontSize: '12px' }}
                    formatter={(value) => {
                      const data = categoryChartData.find((d) => d.name === value);
                      const total = categoryChartData.reduce((sum, d) => sum + d.quantity, 0);
                      const percent = data && total > 0 ? ((data.quantity / total) * 100).toFixed(1) : '0';
                      return `${value} (${percent}%)`;
                    }}
                  />
                </PieChart>
              </ResponsiveContainer>
            </div>
          </div>
        </div>
      )}

      {/* Top Products Chart */}
      {topProducts.length > 0 && (
        <div style={sectionStyles}>
          <h2 style={titleStyles}>Top Products by Quantity</h2>
          <ResponsiveContainer width="100%" height={Math.max(300, topProducts.length * 40)}>
            <BarChart data={topProducts} layout="vertical" margin={{ left: 10, right: 20, top: 5, bottom: 5 }}>
              <CartesianGrid strokeDasharray="3 3" stroke="#1f2937" />
              <XAxis type="number" tick={{ fill: '#9ca3af', fontSize: 11 }} />
              <YAxis
                type="category"
                dataKey="name"
                width={200}
                tick={{ fill: '#9ca3af', fontSize: 10 }}
                interval={0}
                angle={0}
                textAnchor="end"
                dx={-5}
              />
              <Tooltip
                contentStyle={{
                  background: 'rgba(5, 8, 20, 0.98)',
                  border: '1px solid rgba(31, 41, 55, 0.9)',
                  borderRadius: 8,
                  color: '#e5e7eb',
                }}
              />
              <Bar dataKey="quantity" fill="#8b5cf6" name="Quantity" />
            </BarChart>
          </ResponsiveContainer>
        </div>
      )}

      {/* Product Table */}
      <div style={sectionStyles}>
        <h2 style={titleStyles}>All Products</h2>
        
        {/* Filters and Search */}
        <div style={filterContainerStyles}>
          <div>
            <label htmlFor="searchInput" style={labelStyles}>
              Search
            </label>
            <input
              id="searchInput"
              type="text"
              placeholder="Search by name, SKU, or category..."
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              style={inputStyles}
            />
          </div>
          <div style={filterRowStyles}>
            <div>
              <label htmlFor="categoryFilter" style={labelStyles}>
                Category
              </label>
              <select
                id="categoryFilter"
                value={categoryFilter}
                onChange={(e) => setCategoryFilter(e.target.value)}
                style={selectStyles}
              >
                <option value="">All Categories</option>
                {uniqueCategories.map((cat) => (
                  <option key={cat} value={cat}>
                    {cat}
                  </option>
                ))}
              </select>
            </div>
            <div>
              <label htmlFor="quantityFilter" style={labelStyles}>
                Stock Status
              </label>
              <select
                id="quantityFilter"
                value={quantityFilter}
                onChange={(e) => setQuantityFilter(e.target.value as 'all' | 'zero' | 'inStock')}
                style={selectStyles}
              >
                <option value="all">All Products</option>
                <option value="inStock">In Stock Only</option>
                <option value="zero">Out of Stock Only</option>
              </select>
            </div>
          </div>
          <div style={{ fontSize: 12, color: '#9ca3af', marginTop: 4 }}>
            Showing {filteredAndSortedProducts.length} of {products.length} products
          </div>
          {updateMessage && (
            <div style={statusMessageStyles}>{updateMessage}</div>
          )}
        </div>

        {filteredAndSortedProducts.length === 0 ? (
          <div style={emptyStyles}>
            No products match your search criteria. Try adjusting your filters.
          </div>
        ) : (
          <div style={tableWrapperStyles}>
            <table style={tableStyles}>
              <thead>
                <tr>
                  <th style={thStyles}>
                    <button
                      onClick={() => handleSort('sku')}
                      style={sortField === 'sku' ? sortButtonActiveStyles : sortButtonStyles}
                    >
                      SKU {getSortIcon('sku')}
                    </button>
                  </th>
                  <th style={thStyles}>
                    <button
                      onClick={() => handleSort('name')}
                      style={sortField === 'name' ? sortButtonActiveStyles : sortButtonStyles}
                    >
                      Product Name {getSortIcon('name')}
                    </button>
                  </th>
                  <th style={thStyles}>
                    <button
                      onClick={() => handleSort('category')}
                      style={sortField === 'category' ? sortButtonActiveStyles : sortButtonStyles}
                    >
                      Category {getSortIcon('category')}
                    </button>
                  </th>
                  <th style={thStyles}>
                    <button
                      onClick={() => handleSort('quantity')}
                      style={sortField === 'quantity' ? sortButtonActiveStyles : sortButtonStyles}
                    >
                      Quantity {getSortIcon('quantity')}
                    </button>
                  </th>
                  <th style={thStyles}>Update</th>
                </tr>
              </thead>
              <tbody>
                {filteredAndSortedProducts.map((product: ProductInventory, index: number) => {
                  const productKey = product.id ?? index;
                  const draftValue = quantityDrafts[String(productKey)] ?? String(product.quantity ?? 0);
                  const isUpdating = updatingId === product.id;

                  return (
                    <tr
                      key={product.id || index}
                      style={{
                        background: index % 2 === 0 ? 'rgba(9, 9, 15, 0.5)' : 'transparent',
                      }}
                    >
                      <td style={tdStyles}>{product.sku || '-'}</td>
                      <td style={tdStyles}>{product.name || 'Unnamed'}</td>
                      <td style={tdStyles}>{product.category || 'Uncategorized'}</td>
                      <td
                        style={{
                          ...tdStyles,
                          color: (product.quantity || 0) === 0 ? '#f97373' : '#e5e7eb',
                          fontWeight: (product.quantity || 0) === 0 ? 600 : 400,
                        }}
                      >
                        {product.quantity?.toLocaleString() || 0}
                      </td>
                      <td style={tdStyles}>
                        <div style={{ display: 'flex', alignItems: 'center', gap: 8, flexWrap: 'wrap' }}>
                          <input
                            type="number"
                            min={0}
                            style={inlineInputStyles}
                            value={draftValue}
                            onChange={(e) => handleQuantityDraftChange(productKey, e.target.value)}
                          />
                          <button
                            style={isUpdating || product.id == null ? updateButtonDisabledStyles : updateButtonStyles}
                            onClick={() => handleUpdateQuantity(product)}
                            disabled={isUpdating || product.id == null}
                            title={product.id == null ? 'Cannot update item without an id' : 'Save quantity'}
                          >
                            {isUpdating ? 'Saving...' : 'Save'}
                          </button>
                        </div>
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
};

