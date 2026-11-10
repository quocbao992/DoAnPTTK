export class OrderItem {
  constructor(data = {}) {
    this.id = data.id || "";
    this.orderId = data.orderId || "";
    this.packageId = data.packageId || null;
    this.productId = data.productId || null;
    this.quantity = Number(data.quantity) || 1;
    this.price = Number(data.price) || 0;
  }

  isPackageItem() {
    return Boolean(this.packageId);
  }

  formatPrice() {
    return new Intl.NumberFormat("vi-VN", {
      style: "currency",
      currency: "VND"
    }).format(this.price);
  }

  getTotalPrice() {
    return this.price * this.quantity;
  }

  formatTotalPrice() {
    return new Intl.NumberFormat("vi-VN", {
      style: "currency",
      currency: "VND"
    }).format(this.getTotalPrice());
  }
}
