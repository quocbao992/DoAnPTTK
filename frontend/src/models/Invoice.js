export class Invoice {
  constructor(data = {}) {
    this.id = data.id || "";
    this.invoiceNumber = data.invoiceNumber || "";
    this.orderId = data.orderId || "";
    this.totalPaid = Number(data.totalPaid) || 0;
    this.issuedDate = data.issuedDate || new Date().toISOString();
  }

  formatTotalPaid() {
    return new Intl.NumberFormat("vi-VN", {
      style: "currency",
      currency: "VND"
    }).format(this.totalPaid);
  }

  getFormattedDate() {
    try {
      return new Date(this.issuedDate).toLocaleString("vi-VN");
    } catch {
      return this.issuedDate;
    }
  }
}
