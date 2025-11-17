// src/components/SearchPanel.tsx
import React from 'react';

const labelStyles: React.CSSProperties = {
  fontSize: 11,
  textTransform: 'uppercase',
  letterSpacing: '0.12em',
  color: '#9ca3af',
};

const inputStyles: React.CSSProperties = {
  padding: '8px 10px',
  borderRadius: 10,
  border: '1px solid #1f2937',
  background: 'rgba(9, 9, 15, 0.96)',
  color: '#e5e7eb',
  fontSize: 13,
  outline: 'none',
};

const primaryBtnStyles: React.CSSProperties = {
  padding: '8px 16px',
  borderRadius: 999,
  border: '1px solid transparent',
  fontSize: 12,
  cursor: 'pointer',
  display: 'inline-flex',
  alignItems: 'center',
  gap: 6,
  transition: 'all 0.18s ease',
  background: '#38bdf8',
  color: '#020817',
  fontWeight: 600,
  boxShadow: '0 10px 25px rgba(56, 189, 248, 0.32)',
};

const ghostBtnStyles: React.CSSProperties = {
  padding: '8px 16px',
  borderRadius: 999,
  border: '1px solid transparent',
  fontSize: 12,
  cursor: 'pointer',
  display: 'inline-flex',
  alignItems: 'center',
  gap: 6,
  transition: 'all 0.18s ease',
  background: 'transparent',
  color: '#9ca3af',
  borderColor: 'rgba(148, 163, 253, 0.28)',
};

/* ------------------------------------------------------------------
   ALL CATEGORIES THAT EXIST IN ProductCategoryClassifier (Java)
   ------------------------------------------------------------------ */
const ALL_CATEGORIES = [
  'Home & Kitchen',
  'Home & Decor',
  'Lighting & Electrical',
  'Textiles & Linens',
  'Home Organization',
  'Seasonal & Decor',
  'Party Supplies',
  'Stationery & Gifts',
  'Accessories',
  'Jewelry',
  'Toys & Games',
  'Kids & Baby',
  'Garden & Outdoor',
  'Bath & Beauty',
  'Food & Beverage',
  'DIY & Crafts',
  'Travel & Luggage',
  'Pets',
  'Sports & Outdoors',
  'Electronics & Gadgets',
  'Books & Media',
] as const;

/* ------------------------------------------------------------------
   COUNTRIES - Based on your data (United Kingdom, Germany, France, etc.)
   ------------------------------------------------------------------ */
const ALL_COUNTRIES = [
  'United Kingdom',
  'Germany',
  'France',
  'Spain',
  'Italy', // no results
  'Netherlands',
  'Belgium',
  'Portugal',
  'Austria', // no results
  'Switzerland',
  'Poland',
  'Czech Republic', // no results
  'Denmark',
  'Sweden',
  'Norway',
  'Finland', // no results
  'EIRE',
  'Greece',
] as const;

export const SearchPanel: React.FC = () => (
  <section
    style={{
      borderRadius: 18,
      boxShadow: '0 14px 45px rgba(15, 23, 42, 0.55)',
      border: '1px solid rgba(148, 163, 253, 0.18)',
      padding: '16px 18px 14px',
      display: 'flex',
      flexDirection: 'column',
      gap: 10,
      background:
        'linear-gradient(135deg, rgba(56, 189, 248, 0.06), transparent), #0f172a',
    }}
  >
    {/* ---------- Keyword ---------- */}
    <div style={{ display: 'flex', flexDirection: 'column', gap: 4 }}>
      <label htmlFor="keyword" style={labelStyles}>
        Search
      </label>
      <input
        id="keyword"
        type="text"
        style={inputStyles}
        placeholder="Search by product name or keyword (e.g., mug, candle, bread)"
      />
    </div>

    {/* ---------- Filters row ---------- */}
    <div style={{ display: 'flex', flexWrap: 'wrap', gap: 10 }}>
      {/* ----- Category ----- */}
      <div
        style={{
          flex: 1,
          minWidth: 150,
          display: 'flex',
          flexDirection: 'column',
          gap: 4,
        }}
      >
        <label htmlFor="category" style={labelStyles}>
          Category
        </label>
        <select id="category" style={inputStyles}>
          <option value="">All categories</option>
          {ALL_CATEGORIES.map((cat) => (
            <option key={cat} value={cat}>
              {cat}
            </option>
          ))}
        </select>
      </div>

      {/* ----- Country ----- */}
      <div
        style={{
          flex: 1,
          minWidth: 150,
          display: 'flex',
          flexDirection: 'column',
          gap: 4,
        }}
      >
        <label htmlFor="country" style={labelStyles}>
          Country
        </label>
        <select id="country" style={inputStyles}>
          <option value="">All countries</option>
          {ALL_COUNTRIES.map((country) => (
            <option key={country} value={country}>
              {country}
            </option>
          ))}
        </select>
      </div>

      {/* ----- Min Price ----- */}
      <div
        style={{
          flex: 1,
          minWidth: 120,
          display: 'flex',
          flexDirection: 'column',
          gap: 4,
        }}
      >
        <label htmlFor="minPrice" style={labelStyles}>
          Min Price
        </label>
        <input
          id="minPrice"
          type="number"
          min="0"
          step="0.01"
          style={inputStyles}
          placeholder="0.00"
        />
      </div>

      {/* ----- Max Price ----- */}
      <div
        style={{
          flex: 1,
          minWidth: 120,
          display: 'flex',
          flexDirection: 'column',
          gap: 4,
        }}
      >
        <label htmlFor="maxPrice" style={labelStyles}>
          Max Price
        </label>
        <input
          id="maxPrice"
          type="number"
          min="0"
          step="0.01"
          style={inputStyles}
          placeholder="50.00"
        />
      </div>

      {/* ----- In-stock ----- */}
      <div
        style={{
          display: 'flex',
          alignItems: 'center',
          gap: 6,
          marginTop: 18,
        }}
      >
        <input id="inStock" type="checkbox" />
        <label
          htmlFor="inStock"
          style={{ fontSize: 13, color: '#e5e7eb' }}
        >
          In stock only
        </label>
      </div>
    </div>

    {/* ---------- Action buttons ---------- */}
    <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
      <button id="searchBtn" style={primaryBtnStyles}>
        Search
      </button>
      <button id="resetBtn" style={ghostBtnStyles}>
        Reset
      </button>
      <span id="statusMessage" style={{ fontSize: 12, color: '#9ca3af' }}></span>
    </div>
  </section>
);