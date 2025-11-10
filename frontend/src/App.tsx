import React, { useEffect, useRef } from 'react';
import { ProductSearchService } from './services/ProductSearchService';
import { SearchPanel } from './components/SearchPanel';
import { ResultsSection } from './components/ResultsSection';

export const App: React.FC = () => {
  const containerRef = useRef<HTMLDivElement>(null);
  const serviceRef = useRef<ProductSearchService | null>(null);

  useEffect(() => {
    if (containerRef.current && !serviceRef.current) {
      serviceRef.current = new ProductSearchService(containerRef.current);
    }
  }, []);

  return (
    <div style={{
      margin: 0,
      padding: 0,
      minHeight: '100vh',
      fontFamily: 'system-ui, -apple-system, BlinkMacSystemFont, "SF Pro Text", "Segoe UI", sans-serif',
      background: 'radial-gradient(circle at top, #111827 0, #020817 55%, #000 100%)',
      color: '#e5e7eb',
      display: 'flex',
      flexDirection: 'column',
    }}>
      <header style={{ padding: '22px 32px 12px' }}>
        <div style={{ fontWeight: 600, fontSize: 24, letterSpacing: '0.06em', textTransform: 'uppercase', color: '#38bdf8' }}>
          Local Marketplace
        </div>
        <div style={{ marginTop: 4, fontSize: 14, color: '#9ca3af' }}>
          Discover local products backed by real data.
        </div>
      </header>

      <main ref={containerRef} style={{
        flex: 1,
        padding: '10px 24px 24px',
        display: 'grid',
        gridTemplateRows: 'auto 1fr',
        gap: 14,
      }}>
        <SearchPanel />
        <ResultsSection />
      </main>
    </div>
  );
};