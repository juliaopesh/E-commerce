import type { Product, ProductResponse } from '../types';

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

