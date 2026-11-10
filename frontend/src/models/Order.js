import { OrderItem } from "./OrderItem.js";

export class Order {
  constructor(data = {}) {
    this.id = data.id || "";
    this.customerId = data.customerId || "";
    this.totalAmount = Number(data.totalAmount) || 0;
    this.status = data.status || "PENDING";
    this.createdAt = data.createdAt || new Date().toISOString();
    this.items = Array.isArray(data.items)
      ? data.items.map((i) => new OrderItem(i))
      : [];
  }

  formatTotal() {
    return new Intl.NumberFormat("vi-VN", {
      style: "currency",
      currency: "VND"
    }).format(this.totalAmount);
  }

  isCompleted() {
    return this.status === "COMPLETED" || this.status === "SUCCESS";
  }

  isPending() {
    return this.status === "PENDING";
  }

  isCancelled() {
    return this.status === "CANCELLED";
  }

  getStatusBadge() {
    switch (this.status) {
      case "COMPLETED":
      case "SUCCESS":
        return { text: "Thành công", className: "badge-success" };
      case "PENDING":
        return { text: "Chờ thanh toán", className: "badge-warning" };
      case "CANCELLED":
        return { text: "Đã hủy", className: "badge-danger" };
      default:
        return { text: this.status, className: "badge-neutral" };
    }
  }
}
