import React, { useEffect, useRef } from 'react';
import { ProductSearchService } from '../services/ProductSearchService';
import { SearchPanel } from '../components/SearchPanel';
import { ResultsSection } from '../components/ResultsSection';
import { TrendingSection } from '../components/TrendingSection';

export const HomePage: React.FC = () => {
  const containerRef = useRef<HTMLDivElement>(null);
  const serviceRef = useRef<ProductSearchService | null>(null);

  useEffect(() => {
    if (containerRef.current && !serviceRef.current) {
      serviceRef.current = new ProductSearchService(containerRef.current);
    }
  }, []);

  return (
    <main
      ref={containerRef}
      style={{
        flex: 1,
        padding: '10px 24px 24px',
        display: 'grid',
        gridTemplateRows: 'auto auto 1fr',
        gap: 14,
      }}
    >
      <SearchPanel />
      <TrendingSection />
      <ResultsSection />
    </main>
  );
};

