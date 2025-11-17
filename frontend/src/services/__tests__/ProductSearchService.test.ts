import { describe, it, expect, beforeEach, vi, afterEach } from 'vitest';
import { waitFor } from '@testing-library/dom';
import { ProductSearchService } from '../ProductSearchService';
import { mockProductResponse, mockEmptyResponse, mockLargeResponse } from '../../test/mockData';

describe('ProductSearchService', () => {
  let container: HTMLElement;

  beforeEach(() => {
    // Create a container element with all required DOM elements
    container = document.createElement('div');
    container.innerHTML = `
      <input id="keyword" type="text" />
      <select id="category">
        <option value="">All categories</option>
        <option value="Home & Kitchen">Home & Kitchen</option>
      </select>
      <select id="country">
        <option value="">All countries</option>
        <option value="United Kingdom">United Kingdom</option>
      </select>
      <input id="minPrice" type="number" />
      <input id="maxPrice" type="number" />
      <input id="inStock" type="checkbox" />
      <button id="searchBtn">Search</button>
      <button id="resetBtn">Reset</button>
      <span id="statusMessage"></span>
      <span id="resultsSummary"></span>
      <div id="loadingState" hidden>Loading...</div>
      <div id="errorState" hidden>Error</div>
      <div id="emptyState" hidden>Empty</div>
      <div id="tableWrapper" hidden>
        <table>
          <tbody id="resultsBody"></tbody>
        </table>
      </div>
      <div id="pagination" style="display: none;">
        <button id="prevPage" disabled>Previous</button>
        <span id="pageInfo">Page 1 of 1</span>
        <button id="nextPage">Next</button>
      </div>
    `;
    document.body.appendChild(container);
    
    // Set up a default mock for fetch to prevent errors from automatic search in constructor
    // Individual tests can override this with their own mocks
    global.fetch = vi.fn().mockResolvedValue({
      ok: true,
      json: async () => mockProductResponse,
    });
  });

  afterEach(() => {
    if (container && container.parentNode) {
      container.parentNode.removeChild(container);
    }
    vi.clearAllMocks();
  });

  it('initializes with correct DOM elements', () => {
    new ProductSearchService(container);
    expect(container.querySelector('#keyword')).toBeTruthy();
    expect(container.querySelector('#category')).toBeTruthy();
    expect(container.querySelector('#searchBtn')).toBeTruthy();
  });

  it('fetches products successfully and renders results', async () => {
    global.fetch = vi.fn().mockResolvedValue({
      ok: true,
      json: async () => mockProductResponse,
    });

    new ProductSearchService(container);
    
    // Wait for the initial search to complete
    await waitFor(() => {
      const resultsBody = container.querySelector('#resultsBody');
      expect(resultsBody).toBeTruthy();
      expect(resultsBody!.children.length).toBeGreaterThan(0);
    }, { timeout: 3000 });

    const resultsBody = container.querySelector('#resultsBody');
    expect(resultsBody).toBeTruthy();
    expect(resultsBody!.children.length).toBeGreaterThan(0);
  });

  it('handles API errors correctly', async () => {
    global.fetch = vi.fn().mockResolvedValueOnce({
      ok: false,
      status: 500,
    });

    new ProductSearchService(container);
    
    await waitFor(() => {
      const errorState = container.querySelector('#errorState');
      expect(errorState).toBeTruthy();
      expect(errorState!.hasAttribute('hidden')).toBe(false);
    }, { timeout: 3000 });

    const errorState = container.querySelector('#errorState');
    expect(errorState).toBeTruthy();
    expect(errorState!.hasAttribute('hidden')).toBe(false);
  });

  it('displays empty state when no products found', async () => {
    global.fetch = vi.fn().mockResolvedValue({
      ok: true,
      json: async () => mockEmptyResponse,
    });

    new ProductSearchService(container);
    
    await waitFor(() => {
      const emptyState = container.querySelector('#emptyState');
      expect(emptyState).toBeTruthy();
      expect(emptyState!.hasAttribute('hidden')).toBe(false);
    }, { timeout: 3000 });

    const emptyState = container.querySelector('#emptyState');
    expect(emptyState).toBeTruthy();
    expect(emptyState!.hasAttribute('hidden')).toBe(false);
  });

  it('builds correct query parameters', async () => {
    const keywordInput = container.querySelector('#keyword') as HTMLInputElement;
    const categorySelect = container.querySelector('#category') as HTMLSelectElement;
    const minPriceInput = container.querySelector('#minPrice') as HTMLInputElement;
    const maxPriceInput = container.querySelector('#maxPrice') as HTMLInputElement;
    const inStockCheckbox = container.querySelector('#inStock') as HTMLInputElement;

    const capturedUrls: string[] = [];
    global.fetch = vi.fn().mockImplementation((url: string) => {
      capturedUrls.push(url);
      return Promise.resolve({
        ok: true,
        json: async () => mockProductResponse,
      });
    });

    new ProductSearchService(container);
    
    // Wait for the initial search to complete
    await waitFor(() => {
      expect(capturedUrls.length).toBeGreaterThan(0);
    }, { timeout: 2000 });

    // Now set the form values
    keywordInput.value = 'test';
    categorySelect.value = 'Home & Kitchen';
    minPriceInput.value = '10';
    maxPriceInput.value = '50';
    inStockCheckbox.checked = true;

    // Trigger a new search with the form values
    const searchBtn = container.querySelector('#searchBtn') as HTMLButtonElement;
    searchBtn.click();

    // Wait for the new search to complete
    await waitFor(() => {
      const lastUrl = capturedUrls[capturedUrls.length - 1];
      expect(lastUrl).toContain('keyword=test');
    }, { timeout: 3000 });

    const lastUrl = capturedUrls[capturedUrls.length - 1];
    expect(lastUrl).toContain('keyword=test');
    expect(lastUrl).toContain('category=Home+%26+Kitchen');
    expect(lastUrl).toContain('minPrice=10');
    expect(lastUrl).toContain('maxPrice=50');
    expect(lastUrl).toContain('inStock=true');
  });

  it('shows pagination when total count exceeds 100', async () => {
    global.fetch = vi.fn().mockResolvedValue({
      ok: true,
      json: async () => mockLargeResponse,
    });

    new ProductSearchService(container);
    
    await waitFor(() => {
      const pagination = container.querySelector('#pagination') as HTMLElement;
      expect(pagination).toBeTruthy();
      expect(pagination.style.display).not.toBe('none');
    }, { timeout: 3000 });

    const pagination = container.querySelector('#pagination') as HTMLElement;
    expect(pagination).toBeTruthy();
    expect(pagination.style.display).not.toBe('none');
  });

  it('resets filters correctly', async () => {
    const keywordInput = container.querySelector('#keyword') as HTMLInputElement;
    const categorySelect = container.querySelector('#category') as HTMLSelectElement;
    
    keywordInput.value = 'test';
    categorySelect.value = 'Home & Kitchen';

    global.fetch = vi.fn().mockResolvedValue({
      ok: true,
      json: async () => mockProductResponse,
    });

    new ProductSearchService(container);
    
    // Wait for initial search to complete
    await waitFor(() => {
      // Service runs search on init, wait for it
    }, { timeout: 1000 });

    // Reset should clear the values
    const resetBtn = container.querySelector('#resetBtn') as HTMLButtonElement;
    resetBtn.click();

    await waitFor(() => {
      expect(keywordInput.value).toBe('');
      expect(categorySelect.value).toBe('');
    }, { timeout: 3000 });

    expect(keywordInput.value).toBe('');
    expect(categorySelect.value).toBe('');
  });
});

