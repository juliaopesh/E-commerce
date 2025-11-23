// frontend/src/components/ResultsSection.tsx
import React from 'react';

export const ResultsSection: React.FC = () => (
  <section
    style={{
      borderRadius: 18,
      boxShadow: '0 18px 40px rgba(2, 6, 23, 0.85)',
      border: '1px solid rgba(31, 41, 55, 0.9)',
      padding: '16px 18px 14px',
      display: 'flex',
      flexDirection: 'column',
      gap: 10,
      background: 'rgba(5, 8, 20, 0.96)',
    }}
  >
    {/* Header */}
    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
      <h2 style={{ fontSize: 16, fontWeight: 600, margin: 0 }}>Search Results</h2>
      <span id="resultsSummary" style={{ fontSize: 12, color: '#9ca3af' }}></span>
    </div>

    {/* States */}
    <div id="loadingState" hidden style={{
      fontSize: 12, padding: '7px 9px', borderRadius: 10,
      background: 'rgba(56,189,248,0.08)', color: '#38bdf8',
      border: '1px solid rgba(56,189,248,0.38)',
    }}>
      Searching local inventory…
    </div>

    <div id="errorState" hidden style={{
      fontSize: 12, padding: '7px 9px', borderRadius: 10,
      background: 'rgba(248,113,113,0.08)', color: '#f97373',
      border: '1px solid rgba(248,113,113,0.38)',
    }}>
      Something went wrong while fetching results. Please try again.
    </div>

    <div id="emptyState" hidden style={{
      fontSize: 12, padding: '7px 9px', borderRadius: 10,
      background: 'rgba(15,23,42,0.96)', color: '#9ca3af',
      border: '1px dashed rgba(75,85,99,0.7)',
    }}>
      No products matched your search yet. Try a different keyword or loosen your filters.
    </div>

    {/* Table */}
    <div id="tableWrapper" hidden style={{
      marginTop: 4, borderRadius: 10, overflow: 'hidden',
      border: '1px solid rgba(31, 41, 55, 0.9)',
    }}>
      <table style={{ width: '100%', borderCollapse: 'collapse', fontSize: 12 }}>
        <thead>
          <tr style={{
            background: 'rgba(9,9,15,0.98)', fontSize: 10,
            textTransform: 'uppercase', letterSpacing: '0.12em',
            color: '#9ca3af', fontWeight: 500,
          }}>
            <th style={{ padding: '8px 9px', textAlign: 'left' }}>Name</th>
            <th style={{ padding: '8px 9px', textAlign: 'left' }}>Category</th>
            <th style={{ padding: '8px 9px', textAlign: 'left' }}>Country</th>
            <th style={{ padding: '8px 9px', textAlign: 'left' }}>Price</th>
            <th style={{ padding: '8px 9px', textAlign: 'left' }}>Availability</th>
          </tr>
        </thead>
        <tbody id="resultsBody"></tbody>
      </table>
    </div>

    {/* Pagination – hidden by default */}
    <div
      id="pagination"
      style={{
        display: 'none',               // <-- JS will change to 'flex' when needed
        justifyContent: 'center',
        alignItems: 'center',
        gap: 20,
        marginTop: 10,
      }}
    >
      <button
        id="prevPage"
        style={{
          padding: '8px 16px',
          borderRadius: 8,
          background: 'transparent',
          border: '1px solid rgba(148, 163, 253, 0.28)',
          color: '#9ca3af',
          cursor: 'pointer',
          fontSize: 14,
          minWidth: 90,
        }}
        disabled
      >
        Previous
      </button>

      <span
        id="pageInfo"
        style={{
          fontSize: 13,
          color: '#e5e7eb',
          fontWeight: 500,
          minWidth: 100,
          textAlign: 'center',
        }}
      >
        Page 1 of 1
      </span>

      <button
        id="nextPage"
        style={{
          padding: '8px 16px',
          borderRadius: 8,
          background: 'transparent',
          border: '1px solid rgba(148, 163, 253, 0.28)',
          color: '#9ca3af',
          cursor: 'pointer',
          fontSize: 14,
          minWidth: 90,
        }}
      >
        Next
      </button>
    </div>
  </section>
);
