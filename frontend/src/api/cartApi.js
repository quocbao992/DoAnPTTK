import { httpClient } from "../core/httpClient.js";

export class CartApi {
  constructor() {
    this.endpoint = "/api/cart";
  }

  async getCart(customerId) {
    const qs = customerId ? `?customerId=${encodeURIComponent(customerId)}` : "";
    return await httpClient.get(`${this.endpoint}${qs}`);
  }

  async addItem(customerId, { id, quantity = 1, isPackage = false }) {
    const qs = customerId ? `?customerId=${encodeURIComponent(customerId)}` : "";
    return await httpClient.post(`${this.endpoint}/add-item${qs}`, {
      id,
      quantity,
      isPackage,
      customerId
    });
  }

  async updateQuantity(customerId, { id, quantity, isPackage = false }) {
    const qs = customerId ? `?customerId=${encodeURIComponent(customerId)}` : "";
    return await httpClient.put(`${this.endpoint}/update-quantity${qs}`, {
      id,
      quantity,
      isPackage,
      customerId
    });
  }

  async removeItem(customerId, id, isPackage) {
    const params = new URLSearchParams({
      id,
      isPackage: String(Boolean(isPackage))
    });
    if (customerId) {
      params.set("customerId", customerId);
    }
    return await httpClient.delete(`${this.endpoint}/item?${params.toString()}`);
  }

  async clearCart(customerId) {
    const qs = customerId ? `?customerId=${encodeURIComponent(customerId)}` : "";
    return await httpClient.delete(`${this.endpoint}${qs}`);
  }
}

export const cartApi = new CartApi();
