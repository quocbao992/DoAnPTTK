export class Product {
  constructor(data = {}) {
    this.id = data.id || "";
    this.name = data.name || "";
    this.price = Number(data.price) || 0;
    this.stockQuantity = Number(data.stockQuantity) || 0;
    this.description = data.description || "";
    this.imageUrl = data.imageUrl || "https://images.unsplash.com/photo-1579722821273-0f6c7d44362f?auto=format&fit=crop&w=500&q=80";
    this.status = Boolean(data.status);
  }

  formatPrice() {
    return new Intl.NumberFormat("vi-VN", {
      style: "currency",
      currency: "VND"
    }).format(this.price);
  }

  isOutOfStock() {
    return this.stockQuantity <= 0;
  }

  getStockBadge() {
    if (this.stockQuantity <= 0) {
      return { text: "Hết hàng", className: "badge-danger" };
    }
    if (this.stockQuantity <= 5) {
      return { text: `Sắp hết (còn ${this.stockQuantity})`, className: "badge-warning" };
    }
    return { text: `Còn hàng (${this.stockQuantity})`, className: "badge-success" };
  }
}
