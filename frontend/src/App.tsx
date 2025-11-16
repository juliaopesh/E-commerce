import React from 'react';
import { BrowserRouter, Routes, Route } from 'react-router-dom';
import { Navigation } from './components/Navigation';
import { ErrorBoundary } from './components/ErrorBoundary';
import { HomePage } from './pages/HomePage';
import { InventorySummaryPage } from './pages/InventorySummaryPage';

export const App: React.FC = () => {
  return (
    <BrowserRouter>
      <div style={{
        margin: 0,
        padding: 0,
        border: 0,
        outline: 0,
        minHeight: '100vh',
        width: '100%',
        height: '100%',
        fontFamily: 'system-ui, -apple-system, BlinkMacSystemFont, "SF Pro Text", "Segoe UI", sans-serif',
        background: 'radial-gradient(circle at top, #111827 0, #020817 55%, #000 100%)',
        backgroundAttachment: 'fixed',
        color: '#e5e7eb',
        display: 'flex',
        flexDirection: 'column',
        overflowX: 'hidden',
        position: 'relative',
      }}>
        <header style={{ padding: '16px 16px 12px' }}>
          <div style={{ fontWeight: 600, fontSize: 20, letterSpacing: '0.06em', textTransform: 'uppercase', color: '#38bdf8' }}>
            Local Marketplace
          </div>
          <div style={{ marginTop: 4, fontSize: 13, color: '#9ca3af' }}>
            Discover local products backed by real data.
          </div>
        </header>

        <Navigation />

        <Routes>
          <Route path="/" element={<ErrorBoundary><HomePage /></ErrorBoundary>} />
          <Route path="/seller/inventory-summary" element={<ErrorBoundary><InventorySummaryPage /></ErrorBoundary>} />
        </Routes>
      </div>
    </BrowserRouter>
  );
};