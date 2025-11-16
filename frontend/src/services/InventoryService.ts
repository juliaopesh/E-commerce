import type { InventorySummaryResponse } from '../types';

const API_BASE = '/api/inventory/summary';

export class InventoryService {
  async getInventorySummary(): Promise<InventorySummaryResponse | null> {
    try {
      const response = await fetch(API_BASE);
      if (!response.ok) {
        throw new Error(`HTTP ${response.status}: ${response.statusText}`);
      }
      return await response.json();
    } catch (error) {
      console.error('Failed to fetch inventory summary:', error);
      return null;
    }
  }
}

