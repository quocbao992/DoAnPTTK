export class CartItem {
  constructor(data = {}) {
    this.id = data.id || "";
    this.name = data.name || "";
    this.price = Number(data.price) || 0;
    this.quantity = Number(data.quantity) || 1;
    this.imageUrl = data.imageUrl || "";
    this.description = data.description || "";
    this.isPackage = Boolean(data.isPackage);
    this.durationInDays = data.durationInDays || null;
  }

  getTotalPrice() {
    return this.price * this.quantity;
  }

  formatPrice() {
    return new Intl.NumberFormat("vi-VN", {
      style: "currency",
      currency: "VND"
    }).format(this.price);
  }

  formatTotalPrice() {
    return new Intl.NumberFormat("vi-VN", {
      style: "currency",
      currency: "VND"
    }).format(this.getTotalPrice());
  }

  getTypeLabel() {
    return this.isPackage ? "Gói tập thể hình" : "Thực phẩm & Phụ kiện";
  }
}
