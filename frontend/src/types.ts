export type Product = {
  id?: number | string;
  name?: string;
  productName?: string;
  title?: string;
  category?: string;
  categoryName?: string;
  price?: number;
  unitPrice?: number;
  listPrice?: number;
  inStock?: boolean | string | number;
  available?: boolean | string | number;
  stockAvailable?: boolean | string | number;
  vendor?: string;
  supplier?: string;
  seller?: string;
  [key: string]: unknown;
};

export type ProductResponse =
  | {
      products?: Product[];
      items?: Product[];
      content?: Product[];
      totalElements?: number;
      total?: number;
      [key: string]: unknown;
    }
  | Product[];

export type UiState = 'idle' | 'loading' | 'error' | 'empty' | 'ready';