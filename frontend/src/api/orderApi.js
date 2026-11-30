import { httpClient } from "../core/httpClient.js";

export class OrderApi {
  constructor() {
    this.endpoint = "/api/orders";
  }

  async checkout(orderPayload) {
    return await httpClient.post(`${this.endpoint}/checkout`, orderPayload);
  }

  async getOrderDetails(orderId) {
    return await httpClient.get(`${this.endpoint}/${orderId}`);
  }

  async cancelOrder(orderId, reason = "Khách hàng hủy đơn") {
    return await httpClient.put(`${this.endpoint}/${orderId}/cancel`, { reason });
  }

  async getAllOrdersForAdmin() {
    return await httpClient.get(`${this.endpoint}/admin/all`);
  }

  async getOrdersByCustomer(customerId) {
    return await httpClient.get(`${this.endpoint}/customer/${customerId}`);
  }

  async updateOrderStatus(orderId, status) {
    return await httpClient.put(`${this.endpoint}/admin/${orderId}/status`, { status });
  }
}

export const orderApi = new OrderApi();
