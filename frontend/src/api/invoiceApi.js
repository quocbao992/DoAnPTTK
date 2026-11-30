import { httpClient } from "../core/httpClient.js";

export class InvoiceApi {
  constructor() {
    this.endpoint = "/api/invoices";
  }

  async getByOrderId(orderId) {
    return await httpClient.get(`${this.endpoint}/order/${orderId}`);
  }

  async getByInvoiceNumber(invoiceNumber) {
    return await httpClient.get(`${this.endpoint}/number/${invoiceNumber}`);
  }

  getPdfUrl(invoiceId) {
    return `${this.endpoint}/${invoiceId}/pdf`;
  }
}

export const invoiceApi = new InvoiceApi();
