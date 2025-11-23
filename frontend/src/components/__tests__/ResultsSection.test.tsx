import { describe, it, expect } from 'vitest';
import { render, screen } from '../../test/testUtils';
import { ResultsSection } from '../ResultsSection';

describe('ResultsSection', () => {
  it('renders the results section', () => {
    render(<ResultsSection />);
    const heading = screen.getByRole('heading', { name: /search results/i });
    expect(heading).toBeInTheDocument();
  });

  it('renders results summary element', () => {
    render(<ResultsSection />);
    const resultsSummary = document.getElementById('resultsSummary');
    expect(resultsSummary).toBeInTheDocument();
  });

  it('renders loading state element (hidden by default)', () => {
    render(<ResultsSection />);
    const loadingState = document.getElementById('loadingState');
    expect(loadingState).toBeInTheDocument();
    expect(loadingState).toHaveAttribute('hidden');
    expect(loadingState).toHaveTextContent(/searching local inventory/i);
  });

  it('renders error state element (hidden by default)', () => {
    render(<ResultsSection />);
    const errorState = document.getElementById('errorState');
    expect(errorState).toBeInTheDocument();
    expect(errorState).toHaveAttribute('hidden');
    expect(errorState).toHaveTextContent(/something went wrong/i);
  });

  it('renders empty state element (hidden by default)', () => {
    render(<ResultsSection />);
    const emptyState = document.getElementById('emptyState');
    expect(emptyState).toBeInTheDocument();
    expect(emptyState).toHaveAttribute('hidden');
    expect(emptyState).toHaveTextContent(/no products matched/i);
  });

  it('renders table wrapper (hidden by default)', () => {
    render(<ResultsSection />);
    const tableWrapper = document.getElementById('tableWrapper');
    expect(tableWrapper).toBeInTheDocument();
    expect(tableWrapper).toHaveAttribute('hidden');
  });

  it('renders results table with correct headers', () => {
    const { container } = render(<ResultsSection />);
    // Table is hidden by default, so we need to query it directly
    const table = container.querySelector('table');
    expect(table).toBeInTheDocument();
    
    // Check for table headers
    expect(container.querySelector('th')).toBeInTheDocument();
    const headers = container.querySelectorAll('th');
    expect(headers.length).toBe(5);
    expect(headers[0]).toHaveTextContent(/name/i);
    expect(headers[1]).toHaveTextContent(/category/i);
    expect(headers[2]).toHaveTextContent(/country/i);
    expect(headers[3]).toHaveTextContent(/price/i);
    expect(headers[4]).toHaveTextContent(/availability/i);
  });

  it('renders results body element', () => {
    render(<ResultsSection />);
    const resultsBody = document.getElementById('resultsBody');
    expect(resultsBody).toBeInTheDocument();
  });

  it('renders pagination controls', () => {
    render(<ResultsSection />);
    const pagination = document.getElementById('pagination');
    expect(pagination).toBeInTheDocument();
    
    const prevButton = document.getElementById('prevPage');
    const nextButton = document.getElementById('nextPage');
    const pageInfo = document.getElementById('pageInfo');
    
    expect(prevButton).toBeInTheDocument();
    expect(nextButton).toBeInTheDocument();
    expect(pageInfo).toBeInTheDocument();
    
    expect(prevButton).toHaveTextContent(/previous/i);
    expect(nextButton).toHaveTextContent(/next/i);
    expect(pageInfo).toHaveTextContent(/page 1 of 1/i);
  });

  it('pagination is hidden by default', () => {
    render(<ResultsSection />);
    const pagination = document.getElementById('pagination');
    expect(pagination).toHaveStyle({ display: 'none' });
  });
});

