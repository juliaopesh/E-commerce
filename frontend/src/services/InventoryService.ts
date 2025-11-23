import type { InventorySummaryResponse, ProductInventory } from '../types';

const API_BASE = '/api/inventory';

export class InventoryService {
  async getInventorySummary(): Promise<InventorySummaryResponse | null> {
    try {
      const response = await fetch(`${API_BASE}/summary`);
      if (!response.ok) {
        throw new Error(`HTTP ${response.status}: ${response.statusText}`);
      }
      return await response.json();
    } catch (error) {
      console.error('Failed to fetch inventory summary:', error);
      return null;
    }
  }

  async updateQuantity(productId: number | string, quantity: number): Promise<ProductInventory | null> {
    try {
      const response = await fetch(`${API_BASE}/${productId}/quantity`, {
        method: 'PATCH',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({ quantity }),
      });

      if (!response.ok) {
        throw new Error(`HTTP ${response.status}: ${response.statusText}`);
      }

      return await response.json();
    } catch (error) {
      console.error(`Failed to update quantity for product ${productId}:`, error);
      return null;
    }
  }
}

