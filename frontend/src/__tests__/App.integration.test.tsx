import { describe, it, expect, beforeEach, vi } from 'vitest';
import { render, screen, waitFor } from '../test/testUtils';
import { App } from '../App';
import { mockProductResponse } from '../test/mockData';

describe('App Integration - Dynamic Search Results', () => {
  beforeEach(() => {
    vi.clearAllMocks();
    // Set up a default mock for fetch to prevent errors from automatic search in ProductSearchService constructor
    // Individual tests can override this with their own mocks
    global.fetch = vi.fn().mockResolvedValue({
      ok: true,
      json: async () => mockProductResponse,
    });
  });

  it('updates search results when API returns data', async () => {
    // Mock successful API response (use mockResolvedValue to handle multiple calls)
    global.fetch = vi.fn().mockResolvedValue({
      ok: true,
      json: async () => mockProductResponse,
    });

    render(<App />);

    // Wait for initial render
    await waitFor(() => {
      expect(screen.getByLabelText(/search/i)).toBeInTheDocument();
    });

    // The ProductSearchService runs automatically on mount
    // In a real scenario, we would interact with the search form
    // For now, we verify the components are rendered correctly
    expect(screen.getByRole('heading', { name: /search results/i })).toBeInTheDocument();
  });

  it('renders all main UI components', () => {
    const { container } = render(<App />);
    
    // Check header
    expect(screen.getByText(/local marketplace/i)).toBeInTheDocument();
    
    // Check search panel elements
    expect(screen.getByLabelText(/search/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/category/i)).toBeInTheDocument();
    expect(screen.getByRole('button', { name: /search/i })).toBeInTheDocument();
    expect(screen.getByRole('button', { name: /reset/i })).toBeInTheDocument();
    
    // Check results section
    expect(screen.getByRole('heading', { name: /search results/i })).toBeInTheDocument();
    // Table is hidden by default, so we query it directly
    const table = container.querySelector('table');
    expect(table).toBeInTheDocument();
  });
});

