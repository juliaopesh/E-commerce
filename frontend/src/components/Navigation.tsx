import React from 'react';
import { Link, useLocation } from 'react-router-dom';

const navLinkStyles: React.CSSProperties = {
  padding: '8px 16px',
  borderRadius: 8,
  textDecoration: 'none',
  fontSize: 14,
  fontWeight: 500,
  transition: 'all 0.18s ease',
  color: '#9ca3af',
  border: '1px solid transparent',
};

const activeNavLinkStyles: React.CSSProperties = {
  ...navLinkStyles,
  color: '#38bdf8',
  background: 'rgba(56, 189, 248, 0.1)',
  borderColor: 'rgba(56, 189, 248, 0.3)',
};

const navContainerStyles: React.CSSProperties = {
  display: 'flex',
  gap: 8,
  padding: '12px 16px',
  borderBottom: '1px solid rgba(31, 41, 55, 0.9)',
  background: 'rgba(5, 8, 20, 0.96)',
  flexWrap: 'wrap',
};

export const Navigation: React.FC = () => {
  const location = useLocation();

  const isActive = (path: string) => location.pathname === path;

  return (
    <nav style={navContainerStyles}>
      <Link
        to="/"
        style={isActive('/') ? activeNavLinkStyles : navLinkStyles}
      >
        Browse Products
      </Link>
      <Link
        to="/seller/inventory-summary"
        style={isActive('/seller/inventory-summary') ? activeNavLinkStyles : navLinkStyles}
      >
        Seller
      </Link>
    </nav>
  );
};

