import { httpClient } from "../core/httpClient.js";
import { Product } from "../models/Product.js";

export class ProductApi {
  constructor() {
    this.endpoint = "/api/product";
  }

  async getAllActive() {
    const data = await httpClient.get(this.endpoint);
    return Array.isArray(data) ? data.map(item => new Product(item)) : [];
  }

  async getAll() {
    return this.getAllActive();
  }

  async getById(productId) {
    const data = await httpClient.get(`${this.endpoint}/${productId}`);
    return new Product(data);
  }

  async searchByName(name) {
    if (!name || !name.trim()) {
      return this.getAllActive();
    }
    const data = await httpClient.get(`${this.endpoint}/search/${encodeURIComponent(name.trim())}`);
    return Array.isArray(data) ? data.map(item => new Product(item)) : [];
  }

  async getByMinStock(min) {
    const data = await httpClient.get(`${this.endpoint}/stock/${min}`);
    return Array.isArray(data) ? data.map(item => new Product(item)) : [];
  }

  async getAllForAdmin() {
    const data = await httpClient.get(`${this.endpoint}/admin`);
    return Array.isArray(data) ? data.map(item => new Product(item)) : [];
  }

  async create(productData) {
    const data = await httpClient.post(`${this.endpoint}/create`, productData);
    return new Product(data);
  }

  async update(productId, productData) {
    const data = await httpClient.put(`${this.endpoint}/admin/update/${productId}`, productData);
    return new Product(data);
  }

  async delete(productId) {
    return await httpClient.delete(`${this.endpoint}/admin/delete/${productId}`);
  }
}

export const productApi = new ProductApi();
