import { describe, it, expect } from 'vitest';
import { renderWithRouter, screen } from '../../test/testUtils';
import { Navigation } from '../Navigation';

describe('Navigation', () => {
  it('renders Browse Products link', () => {
    renderWithRouter(<Navigation />);
    expect(screen.getByRole('link', { name: /browse products/i })).toBeInTheDocument();
  });

  it('renders Seller link', () => {
    renderWithRouter(<Navigation />);
    expect(screen.getByRole('link', { name: /seller/i })).toBeInTheDocument();
  });

  it('has correct href for Browse Products', () => {
    renderWithRouter(<Navigation />);
    const link = screen.getByRole('link', { name: /browse products/i });
    expect(link).toHaveAttribute('href', '/');
  });

  it('has correct href for Seller', () => {
    renderWithRouter(<Navigation />);
    const link = screen.getByRole('link', { name: /seller/i });
    expect(link).toHaveAttribute('href', '/seller/inventory-summary');
  });
});

