import { httpClient } from "../core/httpClient.js";

export class CustomerApi {
  constructor() {
    this.endpoint = "/api/customer";
  }

  async getProfile() {
    return await httpClient.get(`${this.endpoint}/profile`);
  }

  async updateProfile(profileData) {
    return await httpClient.put(`${this.endpoint}/profile`, profileData);
  }

  async getAllForAdmin() {
    return await httpClient.get(`${this.endpoint}/admin/all`);
  }

  async getDetails(customerId) {
    return await httpClient.get(`${this.endpoint}/admin/${customerId}`);
  }

  async deleteCustomer(userId) {
    return await httpClient.delete(`${this.endpoint}/admin/${userId}`);
  }
}

export const customerApi = new CustomerApi();
