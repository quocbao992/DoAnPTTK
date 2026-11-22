import { httpClient } from "../core/httpClient.js";

export class PaymentApi {
  constructor() {
    this.endpoint = "/api/payment";
  }

  async createPayment(orderId, paymentMethod = "BANK_TRANSFER") {
    return await httpClient.post(this.endpoint, { orderId, paymentMethod });
  }

  async retryPayment(orderId, paymentMethod = "BANK_TRANSFER") {
    return await httpClient.post(`${this.endpoint}/retry/${orderId}`, { paymentMethod });
  }

  async confirmPayment(orderId, paymentCode) {
    return await httpClient.post(
      `${this.endpoint}/confirm/${orderId}`,
      paymentCode ? { paymentCode } : {}
    );
  }

  async mockSuccess(orderId) {
    return await httpClient.post(`${this.endpoint}/mock-success`, { orderId });
  }

  async getStatus(orderId) {
    return await httpClient.get(`${this.endpoint}/status/${orderId}`);
  }
}

export const paymentApi = new PaymentApi();
