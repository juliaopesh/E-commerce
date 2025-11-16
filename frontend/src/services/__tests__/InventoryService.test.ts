import { describe, it, expect, beforeEach, vi, afterEach } from 'vitest';
import { InventoryService } from '../InventoryService';
import {
  mockInventorySummary,
  mockEmptyInventorySummary,
} from '../../test/mockData';

describe('InventoryService', () => {
  let service: InventoryService;

  beforeEach(() => {
    service = new InventoryService();
    vi.clearAllMocks();
  });

  afterEach(() => {
    vi.restoreAllMocks();
  });

  describe('getInventorySummary', () => {
    it('fetches and returns inventory summary successfully', async () => {
      global.fetch = vi.fn().mockResolvedValue({
        ok: true,
        json: async () => mockInventorySummary,
      });

      const result = await service.getInventorySummary();

      expect(global.fetch).toHaveBeenCalledWith('/api/inventory/summary');
      expect(result).toEqual(mockInventorySummary);
    });

    it('returns null when API call fails', async () => {
      global.fetch = vi.fn().mockRejectedValue(new Error('Network error'));

      const result = await service.getInventorySummary();

      expect(result).toBeNull();
    });

    it('returns null when API returns non-ok response', async () => {
      global.fetch = vi.fn().mockResolvedValue({
        ok: false,
        status: 500,
        statusText: 'Internal Server Error',
      });

      const result = await service.getInventorySummary();

      expect(result).toBeNull();
    });

    it('handles empty inventory summary', async () => {
      global.fetch = vi.fn().mockResolvedValue({
        ok: true,
        json: async () => mockEmptyInventorySummary,
      });

      const result = await service.getInventorySummary();

      expect(result).toEqual(mockEmptyInventorySummary);
      expect(result?.products).toEqual([]);
      expect(result?.overallSummary?.totalProducts).toBe(0);
    });

    it('handles HTTP 404 error', async () => {
      global.fetch = vi.fn().mockResolvedValue({
        ok: false,
        status: 404,
        statusText: 'Not Found',
      });

      const result = await service.getInventorySummary();

      expect(result).toBeNull();
    });

    it('handles HTTP 500 error', async () => {
      global.fetch = vi.fn().mockResolvedValue({
        ok: false,
        status: 500,
        statusText: 'Internal Server Error',
      });

      const result = await service.getInventorySummary();

      expect(result).toBeNull();
    });
  });
});

