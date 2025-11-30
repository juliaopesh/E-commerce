// frontend/src/services/ProductSearchService.ts
import type { Product, ProductResponse, UiState } from '../types';

const API_BASE = '/api/products/search';

export class ProductSearchService {
  private els!: Record<
    string,
    HTMLElement | HTMLInputElement | HTMLSelectElement | HTMLButtonElement
  >;
  private state: UiState = 'idle';
  private products: Product[] = [];
  private totalCount = 0;
  private currentPage = 0;
  private totalPages = 1;
  private readonly pageSize = 100; // max 100 per page

  constructor(private container: HTMLElement) {
    this.initElements();
    this.bindEvents();
    this.resetFilters();
    // Automatically run search on page load to show initial results
    // Use setTimeout to ensure DOM is fully ready
    setTimeout(() => {
      this.runSearch(true);
    }, 0);
  }

  /* --------------------------------------------------------------- */
  /*  DOM element references – MUST include prev/next buttons       */
  /* --------------------------------------------------------------- */
  private initElements() {
    const get = (id: string) => this.container.querySelector(`#${id}`)!;
    this.els = {
      keyword: get('keyword') as HTMLInputElement,
      category: get('category') as HTMLSelectElement,
      country: get('country') as HTMLSelectElement,
      minPrice: get('minPrice') as HTMLInputElement,
      maxPrice: get('maxPrice') as HTMLInputElement,
      inStock: get('inStock') as HTMLInputElement,
      searchBtn: get('searchBtn'),
      resetBtn: get('resetBtn'),
      statusMessage: get('statusMessage'),
      resultsSummary: get('resultsSummary'),
      loadingState: get('loadingState'),
      errorState: get('errorState'),
      emptyState: get('emptyState'),
      tableWrapper: get('tableWrapper'),
      resultsBody: get('resultsBody'),
      prevPage: get('prevPage') as HTMLButtonElement,
      nextPage: get('nextPage') as HTMLButtonElement,
      pageInfo: get('pageInfo'),
    };
  }

  /* --------------------------------------------------------------- */
  /*  Event binding – prev/next + search/reset                      */
  /* --------------------------------------------------------------- */
  private bindEvents() {
    this.els.searchBtn.addEventListener('click', () => this.runSearch(true));
    this.els.resetBtn.addEventListener('click', () => this.resetFilters());
    this.els.keyword.addEventListener('keydown', (e) => {
      if (e.key === 'Enter') {
        e.preventDefault();
        this.runSearch(true);
      }
    });
    this.els.prevPage.addEventListener('click', () => this.handlePrevPage());
    this.els.nextPage.addEventListener('click', () => this.handleNextPage());
  }

  /* --------------------------------------------------------------- */
  /*  Page navigation                                                */
  /* --------------------------------------------------------------- */
  private handlePrevPage() {
    if (this.currentPage > 0) {
      this.currentPage--;
      this.runSearch();
    }
  }

  private handleNextPage() {
    if (this.currentPage < this.totalPages - 1) {
      this.currentPage++;
      this.runSearch();
    }
  }

  /* --------------------------------------------------------------- */
  /*  Build query string with page & size                            */
  /* --------------------------------------------------------------- */
  private buildParams(): URLSearchParams {
    const params = new URLSearchParams();
    const kw = this.els.keyword.value.trim();
    if (kw) params.append('keyword', kw);
    if (this.els.category.value) params.append('category', this.els.category.value);
    if (this.els.country.value) params.append('country', this.els.country.value);
    const min = this.els.minPrice.valueAsNumber;
    if (!isNaN(min)) params.append('minPrice', min.toString());
    const max = this.els.maxPrice.valueAsNumber;
    if (!isNaN(max)) params.append('maxPrice', max.toString());
    if (this.els.inStock.checked) params.append('inStock', 'true');

    params.append('page', this.currentPage.toString());
    params.append('size', this.pageSize.toString());
    return params;
  }

  /* --------------------------------------------------------------- */
  /*  Fetch data                                                     */
  /* --------------------------------------------------------------- */
  private async fetchProducts(params: URLSearchParams): Promise<ProductResponse | null> {
    try {
      const url = `${API_BASE}?${params.toString()}`;
      const res = await fetch(url);
      if (!res.ok) throw new Error(`HTTP ${res.status}`);
      return await res.json();
    } catch (err) {
      console.error('Search failed', err);
      return null;
    }
  }

  private normalizeProducts(data: ProductResponse | null): Product[] {
    if (!data) return [];
    if (Array.isArray(data)) return data;
    if (Array.isArray(data.products)) return data.products;
    if (Array.isArray(data.items)) return data.items;
    if (Array.isArray(data.content)) return data.content;
    return [];
  }

  /* --------------------------------------------------------------- */
  /*  Formatting helpers                                             */
  /* --------------------------------------------------------------- */
  private formatPrice(value: unknown): string {
    const num = typeof value === 'number' ? value : Number(value);
    if (Number.isNaN(num)) return '-';
    return `$${num.toFixed(2)}`;
  }


  private inferBoolean(value: unknown): string {
    if (value === true || value === 'true' || value === 1 || value === '1' || (typeof value === 'number' && value > 0))
      return 'Yes';
    if (value === false || value === 'false' || value === 0 || value === '0') return 'No';
    return value != null ? String(value) : '-';
  }

  private getAvailabilityStatus(value: unknown): { label: string; accent: string } {
    const numeric = typeof value === 'number' ? value : Number(value);
    if (!Number.isNaN(numeric)) {
      return numeric > 0
        ? { label: 'Available', accent: '#10b981' }
        : { label: 'Unavailable', accent: '#f97373' };
    }

    const normalized = typeof value === 'string' ? value.toLowerCase() : '';
    if (['true', 'yes'].includes(normalized)) {
      return { label: 'Available', accent: '#10b981' };
    }
    if (['false', 'no'].includes(normalized)) {
      return { label: 'Unavailable', accent: '#f97373' };
    }

    return { label: this.inferBoolean(value), accent: '#e5e7eb' };
  }

  /* --------------------------------------------------------------- */
  /*  Check if product name should be filtered out                   */
  /* --------------------------------------------------------------- */
  private shouldFilterProductName(name: string | null | undefined): boolean {
    if (!name) return false;
    const trimmed = name.trim();
    
    // Hardcoded list of invalid product names to filter out (exact matches)
    const invalidNames = new Set([
      '?',
      '??',
      '?? missing',
      '???',
      '?????',
      '""damages""',
      '???lost',
      'display',
      'lost',
      '?missing',
      '????damages????',
      '?display?',
      '?lost',
    ]);
    
    // Check exact match first
    if (invalidNames.has(trimmed)) {
      return true;
    }
    
    // Check for patterns: names that are just "display", "lost", or "damages" 
    // with optional question marks or quotes around them
    const normalized = trimmed.toLowerCase().replace(/[?"]/g, '');
    const invalidPatterns = ['display', 'lost', 'damages', 'missing'];
    
    // If after removing ? and " the name is just one of these invalid patterns, filter it
    if (invalidPatterns.includes(normalized)) {
      return true;
    }
    
    // Check if name is mostly question marks or special characters
    const questionMarkOnly = /^[?\s"]+$/.test(trimmed);
    if (questionMarkOnly) {
      return true;
    }
    
    return false;
  }

  private getProductName(product: Product): string {
    return product?.name || product?.productName || product?.title || '';
  }

  private filterProducts(products: Product[]): Product[] {
    return products.filter((product) => !this.shouldFilterProductName(this.getProductName(product)));
  }

  private async fetchFilteredPage(
    params: URLSearchParams,
    page: number
  ): Promise<{ filtered: Product[]; totalPagesFromBackend: number } | null> {
    const nextParams = new URLSearchParams(params);
    nextParams.set('page', page.toString());

    const data = await this.fetchProducts(nextParams);
    if (!data) return null;

    const totalFromBackend = data.totalElements ?? data.total ?? 0;
    const totalPagesFromBackend = Math.max(1, Math.ceil(totalFromBackend / this.pageSize));
    return {
      filtered: this.filterProducts(this.normalizeProducts(data)),
      totalPagesFromBackend,
    };
  }

  private async fillFirstPageIfNeeded(params: URLSearchParams, filteredProducts: Product[]): Promise<Product[]> {
    if (this.currentPage !== 0 || filteredProducts.length >= this.pageSize) {
      return filteredProducts;
    }

    let allFilteredProducts = [...filteredProducts];
    let pageToFetch = 1;
    const maxPagesToFetch = 10;

    while (allFilteredProducts.length < this.pageSize && pageToFetch < maxPagesToFetch) {
      const nextPage = await this.fetchFilteredPage(params, pageToFetch);
      if (!nextPage) break;

      const { filtered, totalPagesFromBackend } = nextPage;
      if (filtered.length === 0) break;

      allFilteredProducts = [...allFilteredProducts, ...filtered];
      pageToFetch++;

      if (pageToFetch >= totalPagesFromBackend) {
        break;
      }
    }

    return allFilteredProducts.slice(0, this.pageSize);
  }

  private applyPaginationTotals(data: ProductResponse) {
    const originalTotal = data.totalElements ?? data.total ?? this.products.length;
    this.totalCount = originalTotal;
    this.totalPages = Math.ceil(this.totalCount / this.pageSize);
  }

  private syncCurrentPage(data: ProductResponse, resetPage: boolean) {
    const serverPage = (data as { number?: number }).number;
    if (!resetPage && serverPage != null) {
      this.currentPage = serverPage;
    }
  }

  /* --------------------------------------------------------------- */
  /*  Main search flow                                               */
  /* --------------------------------------------------------------- */
  public async runSearch(resetPage: boolean = false) {
    // Reset to page 1 (index 0) when starting a new search
    if (resetPage) {
      this.currentPage = 0;
    }
    const params = this.buildParams();
    this.setState('loading');

    const data = await this.fetchProducts(params);
    if (!data) {
      this.setState('error');
      return;
    }

    const filteredProducts = this.filterProducts(this.normalizeProducts(data));
    this.products = await this.fillFirstPageIfNeeded(params, filteredProducts);

    this.applyPaginationTotals(data);
    this.syncCurrentPage(data, resetPage);

    this.renderResults();
    this.updatePagination();           // <-- enables/disables buttons
    this.updatePaginationVisibility(); // <-- shows/hides the whole bar
  }

  /* --------------------------------------------------------------- */
  /*  Render table rows                                              */
  /* --------------------------------------------------------------- */
  private renderResults() {
    this.els.resultsBody.innerHTML = '';

    if (!this.products.length) {
      this.setState('empty');
      this.els.resultsSummary.textContent = '';
      return;
    }

    const baseCellStyle = 'padding: 8px 9px; border-bottom: 1px solid rgba(31,41,55,0.9)';

    this.products.forEach((p, idx) => {
      const tr = document.createElement('tr');
      const name = p.name || p.productName || p.title || 'Unnamed';
      const categoryText = p.category || p.categoryName || '-';
      const price = p.price ?? p.unitPrice ?? p.listPrice;
      const inStockVal = p.availableQuantity ?? p.inStock ?? p.available ?? p.stockAvailable ?? null;
      const availability = this.getAvailabilityStatus(inStockVal);
      const countryText = p.Column || p.country || '-';

      const isTrending = this.isTrendingProduct(p);
      tr.style.background = isTrending
        ? 'rgba(37,26,8,0.82)'
        : idx % 2 === 0
          ? 'rgba(9,9,15,0.9)'
          : 'transparent';
      if (isTrending) {
        tr.style.boxShadow = '0 0 0 1px rgba(252,211,77,0.28) inset';
      }

      const nameCell = this.buildNameCell(name, p, baseCellStyle);
      const categoryCell = this.buildSimpleCell(categoryText, baseCellStyle);
      const countryCell = this.buildSimpleCell(countryText, baseCellStyle);
      const priceCell = this.buildSimpleCell(this.formatPrice(price), baseCellStyle);
      const stockCell = this.buildStockCell(availability, baseCellStyle);

      tr.appendChild(nameCell);
      tr.appendChild(categoryCell);
      tr.appendChild(countryCell);
      tr.appendChild(priceCell);
      tr.appendChild(stockCell);

      // Only set background if not trending (trending background is already set above)
      if (!isTrending) {
        tr.style.background = idx % 2 === 0 ? 'rgba(9,9,15,0.9)' : 'transparent';
      }

      this.els.resultsBody.appendChild(tr);
    });

    const trendingHits = this.products.filter((prod) => this.isTrendingProduct(prod)).length;
    const trendingSuffix = trendingHits ? ` | ${trendingHits} trending nearby` : '';
    this.els.resultsSummary.textContent = `${this.totalCount} product${this.totalCount === 1 ? '' : 's'} found${trendingSuffix}`;
    this.setState('ready');
  }

  /* --------------------------------------------------------------- */
  /*  Enable/disable Prev/Next buttons                               */
  /* --------------------------------------------------------------- */
  private updatePagination() {
    this.els.prevPage.disabled = this.currentPage === 0;
    this.els.nextPage.disabled = this.currentPage >= this.totalPages - 1;
    // Update page info display (page numbers are 1-based for display)
    if (this.els.pageInfo) {
      this.els.pageInfo.textContent = `Page ${this.currentPage + 1} of ${this.totalPages}`;
    }
  }

  /* --------------------------------------------------------------- */
  /*  Show pagination bar only when total > 100                      */
  /* --------------------------------------------------------------- */
  private updatePaginationVisibility() {
    const pagination = this.container.querySelector('#pagination') as HTMLElement;
    if (!pagination) return;
    pagination.style.display = this.totalCount > 100 ? 'flex' : 'none';
  }

  /* --------------------------------------------------------------- */
  /*  Reset everything                                               */
  /* --------------------------------------------------------------- */
  public resetFilters() {
    this.els.keyword.value = '';
    this.els.category.value = '';
    this.els.country.value = '';
    this.els.minPrice.value = '';
    this.els.maxPrice.value = '';
    this.els.inStock.checked = false;
    this.currentPage = 0;
    // Run search with cleared filters to show all items
    this.runSearch(true);
  }

  /* --------------------------------------------------------------- */
  /*  UI state handling                                              */
  /* --------------------------------------------------------------- */
  private setState(newState: UiState) {
    this.state = newState;
    this.els.loadingState.hidden = newState !== 'loading';
    this.els.errorState.hidden = newState !== 'error';
    this.els.emptyState.hidden = newState !== 'empty';
    this.els.tableWrapper.hidden = newState !== 'ready';
    this.els.statusMessage.textContent = '';
  }

  private buildNameCell(name: string, product: Product, cellStyles: string): HTMLTableCellElement {
    const cell = document.createElement('td');
    cell.style.cssText = cellStyles;

    const stack = document.createElement('div');
    stack.style.display = 'flex';
    stack.style.flexDirection = 'column';
    stack.style.gap = this.isTrendingProduct(product) ? '6px' : '0px';

    const primaryRow = document.createElement('div');
    primaryRow.style.display = 'flex';
    primaryRow.style.alignItems = 'center';
    primaryRow.style.gap = '8px';

    const nameSpan = document.createElement('span');
    nameSpan.textContent = name;
    nameSpan.style.fontWeight = '600';
    nameSpan.style.color = '#e5e7eb';
    primaryRow.appendChild(nameSpan);

    stack.appendChild(primaryRow);

    if (this.isTrendingProduct(product)) {
      stack.appendChild(this.createTrendingBadge(product));
    }

    cell.appendChild(stack);
    return cell;
  }

  private buildSimpleCell(text: string, cellStyles: string): HTMLTableCellElement {
    const cell = document.createElement('td');
    cell.style.cssText = cellStyles;
    cell.textContent = text;
    return cell;
  }

  private buildStockCell(
    status: { label: string; accent: string },
    cellStyles: string
  ): HTMLTableCellElement {
    const cell = document.createElement('td');
    cell.style.cssText = cellStyles;
    cell.textContent = status.label;
    cell.style.color = status.accent;
    cell.style.fontWeight = status.label === 'Unavailable' ? '700' : '500';
    return cell;
  }

  private isTrendingProduct(product: Product): boolean {
    if (!product) {
      return false;
    }
    if (typeof product.trending === 'boolean') {
      return product.trending;
    }
    if (typeof product.trending === 'string') {
      return product.trending.toLowerCase() === 'true';
    }
    const score = typeof product.popularityScore === 'number'
      ? product.popularityScore
      : Number(product.popularityScore ?? 0);
    return !Number.isNaN(score) && score > 0;
  }

  private createTrendingBadge(product: Product): HTMLElement {
    const wrapper = document.createElement('div');
    wrapper.style.display = 'flex';
    wrapper.style.flexDirection = 'column';
    wrapper.style.gap = '4px';

    const pillRow = document.createElement('div');
    pillRow.style.display = 'flex';
    pillRow.style.alignItems = 'center';
    pillRow.style.gap = '6px';
    pillRow.style.flexWrap = 'wrap';

    const pill = document.createElement('span');
    pill.textContent = 'Trending Now';
    pill.style.padding = '2px 8px';
    pill.style.borderRadius = '999px';
    pill.style.background = 'rgba(250, 204, 21, 0.18)';
    pill.style.color = '#facc15';
    pill.style.fontSize = '10px';
    pill.style.fontWeight = '600';
    pill.style.letterSpacing = '0.08em';
    pill.style.textTransform = 'uppercase';
    pillRow.appendChild(pill);

    if (typeof product.popularityScore === 'number' && !Number.isNaN(product.popularityScore)) {
      const score = document.createElement('span');
      score.textContent = `${Math.min(100, Math.round(product.popularityScore))}% hot`;
      score.style.fontSize = '11px';
      score.style.color = '#fbbf24';
      pillRow.appendChild(score);
    }

    wrapper.appendChild(pillRow);

    const reason = document.createElement('span');
    reason.textContent = product.trendReason || 'Popular with nearby shoppers';
    reason.style.fontSize = '11px';
    reason.style.color = '#fcd34d';
    reason.style.letterSpacing = '0.02em';
    wrapper.appendChild(reason);

    return wrapper;
  }
}
