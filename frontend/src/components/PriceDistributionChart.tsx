import React, { useState, useEffect, useMemo } from 'react';
import { BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer } from 'recharts';
import type { PriceDistributionBin } from '../types';

const API_BASE = '/api/products/stats/distribution';

interface PriceDistributionChartProps {
  categories: string[];
}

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

const labelStyles: React.CSSProperties = {
  fontSize: 11,
  textTransform: 'uppercase',
  letterSpacing: '0.1em',
  color: '#9ca3af',
  marginBottom: 6,
  display: 'block',
};

const selectStyles: React.CSSProperties = {
  padding: '8px 12px',
  borderRadius: 8,
  border: '1px solid rgba(31, 41, 55, 0.9)',
  background: 'rgba(9, 9, 15, 0.96)',
  color: '#e5e7eb',
  fontSize: 13,
  outline: 'none',
  cursor: 'pointer',
  width: '100%',
  maxWidth: '400px',
};

const emptyStyles: React.CSSProperties = {
  padding: '40px',
  textAlign: 'center',
  color: '#9ca3af',
  fontSize: 14,
  border: '1px dashed rgba(75, 85, 99, 0.7)',
  borderRadius: 10,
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

export const PriceDistributionChart: React.FC<PriceDistributionChartProps> = ({ categories }) => {
  const [selectedCategory, setSelectedCategory] = useState<string>('');
  const [distributionData, setDistributionData] = useState<PriceDistributionBin[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  // Set default category when categories are available
  useEffect(() => {
    if (categories.length > 0 && !selectedCategory) {
      setSelectedCategory(categories[0]);
    }
  }, [categories, selectedCategory]);

  // Fetch distribution data when category changes
  useEffect(() => {
    if (!selectedCategory) {
      setDistributionData([]);
      setError(null);
      return;
    }

    const fetchDistribution = async () => {
      setLoading(true);
      setError(null);
      try {
        const encodedCategory = encodeURIComponent(selectedCategory);
        const response = await fetch(`${API_BASE}?category=${encodedCategory}`);
        
        if (!response.ok) {
          if (response.status === 400) {
            throw new Error('Invalid category. Please select a different category.');
          }
          throw new Error(`Failed to load price distribution: ${response.statusText}`);
        }

        const data = await response.json();
        // Ensure data is always an array
        if (Array.isArray(data)) {
          setDistributionData(data);
        } else {
          console.error('Invalid response format: expected array, got', typeof data);
          setDistributionData([]);
        }
      } catch (err) {
        console.error('Error fetching price distribution:', err);
        setError(err instanceof Error ? err.message : 'An error occurred while loading price distribution.');
        setDistributionData([]);
      } finally {
        setLoading(false);
      }
    };

    fetchDistribution();
  }, [selectedCategory]);

  // Transform data for chart display
  const chartData = useMemo(() => {
    // Ensure distributionData is always an array
    if (!Array.isArray(distributionData)) {
      return [];
    }
    return distributionData.map((bin) => ({
      range: `$${bin.rangeStart.toFixed(2)} - $${bin.rangeEnd.toFixed(2)}`,
      rangeStart: bin.rangeStart,
      rangeEnd: bin.rangeEnd,
      count: bin.count,
      // For display, use a shorter label
      label: `$${bin.rangeStart.toFixed(2)}-$${bin.rangeEnd.toFixed(2)}`,
    }));
  }, [distributionData]);

  const hasData = chartData.length > 0 && chartData.some((item) => item.count > 0);

  return (
    <div style={sectionStyles}>
      <h2 style={titleStyles}>Price Distribution by Category</h2>
      
      <div style={{ marginBottom: 20 }}>
        <label htmlFor="priceDistributionCategory" style={labelStyles}>
          Select Category
        </label>
        <select
          id="priceDistributionCategory"
          value={selectedCategory}
          onChange={(e) => setSelectedCategory(e.target.value)}
          style={selectStyles}
        >
          <option value="">-- Select a category --</option>
          {categories.map((cat) => (
            <option key={cat} value={cat}>
              {cat}
            </option>
          ))}
        </select>
      </div>

      {loading && (
        <div style={loadingStyles}>Loading price distribution...</div>
      )}

      {error && (
        <div style={errorStyles}>{error}</div>
      )}

      {!loading && !error && !hasData && selectedCategory && (
        <div style={emptyStyles}>
          No products found in the selected category. This category may be empty or have no valid price data.
        </div>
      )}

      {!loading && !error && hasData && (
        <ResponsiveContainer width="100%" height={400}>
          <BarChart data={chartData} margin={{ top: 20, right: 30, left: 20, bottom: 80 }}>
            <CartesianGrid strokeDasharray="3 3" stroke="#1f2937" />
            <XAxis
              dataKey="label"
              angle={-45}
              textAnchor="end"
              height={100}
              tick={{ fill: '#9ca3af', fontSize: 11 }}
              interval={0}
            />
            <YAxis 
              tick={{ fill: '#9ca3af', fontSize: 11 }}
              label={{ 
                value: 'Number of Products', 
                angle: -90, 
                position: 'insideLeft',
                style: { textAnchor: 'middle', fill: '#9ca3af', fontSize: 12 }
              }}
            />
            <Tooltip
              formatter={(value: number) => {
                return [`${value} products`, ''];
              }}
              labelFormatter={(label, payload) => {
                if (payload && payload[0] && payload[0].payload) {
                  const { rangeStart, rangeEnd } = payload[0].payload;
                  return `Price Range: $${rangeStart.toFixed(2)} - $${rangeEnd.toFixed(2)}`;
                }
                return label;
              }}
              contentStyle={{
                background: 'rgba(5, 8, 20, 0.98)',
                border: '1px solid rgba(31, 41, 55, 0.9)',
                borderRadius: 8,
                color: '#e5e7eb',
              }}
            />
            <Bar 
              dataKey="count" 
              fill="#38bdf8" 
              name="Products"
              radius={[4, 4, 0, 0]}
            />
          </BarChart>
        </ResponsiveContainer>
      )}

      {!selectedCategory && !loading && (
        <div style={emptyStyles}>
          Please select a category to view price distribution.
        </div>
      )}
    </div>
  );
};

