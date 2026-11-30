import { CartItem } from "./CartItem.js";

export class Cart {
  constructor(data = {}) {
    this.items = Array.isArray(data.items)
      ? data.items.map((i) => new CartItem(i))
      : [];
  }

  getSubtotal() {
    return this.items.reduce((sum, item) => sum + item.getTotalPrice(), 0);
  }

  getTotalCount() {
    return this.items.reduce((sum, item) => sum + item.quantity, 0);
  }

  formatSubtotal() {
    return new Intl.NumberFormat("vi-VN", {
      style: "currency",
      currency: "VND"
    }).format(this.getSubtotal());
  }

  isEmpty() {
    return this.items.length === 0;
  }
}
