import { describe, it, expect, beforeEach, vi } from 'vitest';
import { render, screen } from '../test/testUtils';
import { App } from '../App';

// Mock the ProductSearchService
vi.mock('../services/ProductSearchService', () => {
  return {
    ProductSearchService: vi.fn().mockImplementation(() => ({
      runSearch: vi.fn(),
      resetFilters: vi.fn(),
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
});

