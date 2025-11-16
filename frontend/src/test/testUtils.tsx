import React, { ReactElement } from 'react';
import { render, RenderOptions } from '@testing-library/react';
import { BrowserRouter } from 'react-router-dom';

// Custom render function that includes any providers
// Note: App component already includes BrowserRouter, so we don't wrap here
// Individual components that need router should wrap themselves
const AllTheProviders = ({ children }: { children: React.ReactNode }) => {
  return <>{children}</>;
};

const customRender = (
  ui: ReactElement,
  options?: Omit<RenderOptions, 'wrapper'>,
) => render(ui, { wrapper: AllTheProviders, ...options });

// Helper to render with router for components that need it
export const renderWithRouter = (
  ui: ReactElement,
  options?: Omit<RenderOptions, 'wrapper'>,
) => {
  return render(<BrowserRouter>{ui}</BrowserRouter>, options);
};

export * from '@testing-library/react';
export { customRender as render };

