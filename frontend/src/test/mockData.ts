import type { Product, ProductResponse, InventorySummaryResponse } from '../types';

export const mockProducts: Product[] = [
  {
    id: 1,
    name: 'Test Product 1',
    category: 'Home & Kitchen',
    price: 19.99,
    inStock: true,
  },
  {
    id: 2,
    name: 'Test Product 2',
    category: 'Electronics & Gadgets',
    price: 49.99,
    inStock: false,
  },
  {
    id: 3,
    name: 'Test Product 3',
    category: 'Toys & Games',
    price: 9.99,
    inStock: true,
  },
];

export const mockProductResponse: ProductResponse = {
  products: mockProducts,
  totalElements: 3,
  total: 3,
};

export const mockEmptyResponse: ProductResponse = {
  products: [],
  totalElements: 0,
  total: 0,
};

export const mockLargeResponse: ProductResponse = {
  products: Array.from({ length: 150 }, (_, i) => ({
    id: i + 1,
    name: `Product ${i + 1}`,
    category: 'Home & Kitchen',
    price: (i + 1) * 10,
    inStock: i % 2 === 0,
  })),
  totalElements: 150,
  total: 150,
};

// Mock inventory summary data
export const mockInventorySummary: InventorySummaryResponse = {
  products: [
    {
      id: 1,
      sku: 'SKU001',
      name: 'Test Product 1',
      category: 'Home & Kitchen',
      quantity: 100,
    },
    {
      id: 2,
      sku: 'SKU002',
      name: 'Test Product 2',
      category: 'Electronics & Gadgets',
      quantity: 50,
    },
    {
      id: 3,
      sku: 'SKU003',
      name: 'Test Product 3',
      category: 'Toys & Games',
      quantity: 0, // Zero stock product
    },
    {
      id: 4,
      sku: 'SKU004',
      name: 'Test Product 4',
      category: 'Home & Kitchen',
      quantity: 75,
    },
  ],
  categoryTotals: [
    {
      category: 'Home & Kitchen',
      totalQuantity: 175,
      productCount: 2,
    },
    {
      category: 'Electronics & Gadgets',
      totalQuantity: 50,
      productCount: 1,
    },
    {
      category: 'Toys & Games',
      totalQuantity: 0,
      productCount: 1,
    },
  ],
  overallSummary: {
    totalProducts: 4,
    totalQuantity: 225,
    categoriesCount: 3,
  },
};

export const mockInventorySummaryWithZeroStock: InventorySummaryResponse = {
  products: [
    {
      id: 1,
      sku: 'SKU001',
      name: 'Out of Stock Product',
      category: 'Home & Kitchen',
      quantity: 0,
    },
    {
      id: 2,
      sku: 'SKU002',
      name: 'Another Zero Stock',
      category: 'Electronics & Gadgets',
      quantity: 0,
    },
  ],
  categoryTotals: [
    {
      category: 'Home & Kitchen',
      totalQuantity: 0,
      productCount: 1,
    },
    {
      category: 'Electronics & Gadgets',
      totalQuantity: 0,
      productCount: 1,
    },
  ],
  overallSummary: {
    totalProducts: 2,
    totalQuantity: 0,
    categoriesCount: 2,
  },
};

export const mockEmptyInventorySummary: InventorySummaryResponse = {
  products: [],
  categoryTotals: [],
  overallSummary: {
    totalProducts: 0,
    totalQuantity: 0,
    categoriesCount: 0,
  },
};

