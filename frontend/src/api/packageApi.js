import { httpClient } from "../core/httpClient.js";
import { GymPackage } from "../models/GymPackage.js";

export class PackageApi {
  constructor() {
    this.endpoint = "/api/package";
  }

  async getAllActive() {
    const data = await httpClient.get(this.endpoint);
    return Array.isArray(data) ? data.map(item => new GymPackage(item)) : [];
  }

  async getAll() {
    return this.getAllActive();
  }

  async getById(packageId) {
    const data = await httpClient.get(`${this.endpoint}/${packageId}`);
    return new GymPackage(data);
  }

  async getAllForAdmin() {
    const data = await httpClient.get(`${this.endpoint}/admin`);
    return Array.isArray(data) ? data.map(item => new GymPackage(item)) : [];
  }

  async create(packageData) {
    return await httpClient.post(`${this.endpoint}/admin/create`, packageData);
  }

  async update(packageId, packageData) {
    return await httpClient.put(`${this.endpoint}/admin/update/${packageId}`, packageData);
  }

  async updateStatus(packageId, active) {
    return await httpClient.put(`${this.endpoint}/admin/status/${packageId}?active=${active}`);
  }

  async getByDuration(min, max) {
    const data = await httpClient.get(`${this.endpoint}/admin/duration?min=${min}&max=${max}`);
    return Array.isArray(data) ? data.map(item => new GymPackage(item)) : [];
  }
}

export const packageApi = new PackageApi();
