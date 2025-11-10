import { describe, it, expect } from 'vitest';
import { render, screen } from '../../test/testUtils';
import { SearchPanel } from '../SearchPanel';

describe('SearchPanel', () => {
  it('renders the search input field', () => {
    render(<SearchPanel />);
    const searchInput = screen.getByLabelText(/search/i);
    expect(searchInput).toBeInTheDocument();
    expect(searchInput).toHaveAttribute('type', 'text');
    expect(searchInput).toHaveAttribute('id', 'keyword');
  });

  it('renders the category dropdown with all categories', () => {
    render(<SearchPanel />);
    const categorySelect = screen.getByLabelText(/category/i);
    expect(categorySelect).toBeInTheDocument();
    expect(categorySelect).toHaveAttribute('id', 'category');
    
    // Check that "All categories" option exists
    expect(screen.getByRole('option', { name: /all categories/i })).toBeInTheDocument();
    
    // Check for some specific categories
    expect(screen.getByRole('option', { name: 'Home & Kitchen' })).toBeInTheDocument();
    expect(screen.getByRole('option', { name: 'Electronics & Gadgets' })).toBeInTheDocument();
    expect(screen.getByRole('option', { name: 'Toys & Games' })).toBeInTheDocument();
  });

  it('renders all 21 category options', () => {
    render(<SearchPanel />);
    const categorySelect = screen.getByLabelText(/category/i) as HTMLSelectElement;
    // 1 for "All categories" + 21 categories = 22 total options
    expect(categorySelect.options.length).toBe(22);
  });

  it('renders min price input field', () => {
    render(<SearchPanel />);
    const minPriceInput = screen.getByLabelText(/min price/i);
    expect(minPriceInput).toBeInTheDocument();
    expect(minPriceInput).toHaveAttribute('type', 'number');
    expect(minPriceInput).toHaveAttribute('id', 'minPrice');
  });

  it('renders max price input field', () => {
    render(<SearchPanel />);
    const maxPriceInput = screen.getByLabelText(/max price/i);
    expect(maxPriceInput).toBeInTheDocument();
    expect(maxPriceInput).toHaveAttribute('type', 'number');
    expect(maxPriceInput).toHaveAttribute('id', 'maxPrice');
  });

  it('renders in-stock checkbox', () => {
    render(<SearchPanel />);
    const inStockCheckbox = screen.getByLabelText(/in stock only/i);
    expect(inStockCheckbox).toBeInTheDocument();
    expect(inStockCheckbox).toHaveAttribute('type', 'checkbox');
    expect(inStockCheckbox).toHaveAttribute('id', 'inStock');
  });

  it('renders search button', () => {
    render(<SearchPanel />);
    const searchButton = screen.getByRole('button', { name: /search/i });
    expect(searchButton).toBeInTheDocument();
    expect(searchButton).toHaveAttribute('id', 'searchBtn');
  });

  it('renders reset button', () => {
    render(<SearchPanel />);
    const resetButton = screen.getByRole('button', { name: /reset/i });
    expect(resetButton).toBeInTheDocument();
    expect(resetButton).toHaveAttribute('id', 'resetBtn');
  });

  it('renders status message element', () => {
    render(<SearchPanel />);
    const statusMessage = document.getElementById('statusMessage');
    expect(statusMessage).toBeInTheDocument();
  });

  it('has correct placeholder text for search input', () => {
    render(<SearchPanel />);
    const searchInput = screen.getByLabelText(/search/i);
    expect(searchInput).toHaveAttribute(
      'placeholder',
      'Search by product name or keyword (e.g., mug, candle, bread)'
    );
  });
});

