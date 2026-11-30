import { httpClient } from "../core/httpClient.js";

export class CustomerApi {
  constructor() {
    this.endpoint = "/api/customer";
  }

  async getProfile(userId) {
    if (userId) {
      return await httpClient.get(`${this.endpoint}/profile/${userId}`);
    }
    return await httpClient.get(`${this.endpoint}/profile`);
  }

  async getSubscriptions(customerOrUserId) {
    return await httpClient.get(`/api/subscriptions/customer/${customerOrUserId}`);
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
