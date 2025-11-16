import { describe, it, expect, beforeEach, vi } from 'vitest';
import { render, screen, waitFor } from '../test/testUtils';
import { App } from '../App';
import userEvent from '@testing-library/user-event';

// Mock the ProductSearchService
vi.mock('../services/ProductSearchService', () => {
  return {
    ProductSearchService: vi.fn().mockImplementation(() => ({
      runSearch: vi.fn(),
      resetFilters: vi.fn(),
    })),
  };
});

// Mock InventoryService for navigation tests
vi.mock('../services/InventoryService', () => {
  return {
    InventoryService: vi.fn().mockImplementation(() => ({
      getInventorySummary: vi.fn().mockResolvedValue({
        products: [],
        categoryTotals: [],
        overallSummary: {
          totalProducts: 0,
          totalQuantity: 0,
          categoriesCount: 0,
        },
      }),
    })),
  };
});

describe('App', () => {
  beforeEach(() => {
    // Reset fetch mock before each test
    vi.clearAllMocks();
  });

  it('renders the app header with title', () => {
    render(<App />);
    expect(screen.getByText(/local marketplace/i)).toBeInTheDocument();
    expect(screen.getByText(/discover local products/i)).toBeInTheDocument();
  });

  it('renders SearchPanel component', () => {
    render(<App />);
    // Check for elements that are unique to SearchPanel
    expect(screen.getByLabelText(/search/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/category/i)).toBeInTheDocument();
  });

  it('renders ResultsSection component', () => {
    const { container } = render(<App />);
    // Check for elements that are unique to ResultsSection
    expect(screen.getByRole('heading', { name: /search results/i })).toBeInTheDocument();
    // Table is hidden by default, so we query it directly
    const table = container.querySelector('table');
    expect(table).toBeInTheDocument();
  });

  it('has correct layout structure', () => {
    const { container } = render(<App />);
    const main = container.querySelector('main');
    const header = container.querySelector('header');
    
    expect(header).toBeInTheDocument();
    expect(main).toBeInTheDocument();
  });

  it('renders navigation with Browse Products and Seller links', () => {
    render(<App />);
    expect(screen.getByRole('link', { name: /browse products/i })).toBeInTheDocument();
    expect(screen.getByRole('link', { name: /seller/i })).toBeInTheDocument();
  });

  it('navigates to seller inventory summary page when Seller link is clicked', async () => {
    const user = userEvent.setup();
    render(<App />);
    
    const sellerLink = screen.getByRole('link', { name: /seller/i });
    expect(sellerLink).toHaveAttribute('href', '/seller/inventory-summary');
    
    await user.click(sellerLink);

    // Wait for navigation and check that inventory summary page elements appear
    await waitFor(() => {
      expect(window.location.pathname).toBe('/seller/inventory-summary');
    }, { timeout: 1000 });
  });
});

