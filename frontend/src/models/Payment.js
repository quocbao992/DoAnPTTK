export class Payment {
  constructor(data = {}) {
    this.id = data.id || "";
    this.orderId = data.orderId || "";
    this.totalAmount = Number(data.totalAmount) || 0;
    this.paymentMethod = data.paymentMethod || "BANK_TRANSFER";
    this.paymentStatus = data.paymentStatus || "PENDING";
    this.paymentDate = data.paymentDate || null;
  }

  isSuccess() {
    return this.paymentStatus === "SUCCESS";
  }

  getMethodName() {
    switch (this.paymentMethod) {
      case "BANK_TRANSFER":
        return "Chuyển khoản Ngân hàng (QR)";
      case "CARD":
        return "Thẻ Tín dụng / Ghi nợ";
      case "CASH":
        return "Tiền mặt tại quầy";
      default:
        return this.paymentMethod;
    }
  }

  formatAmount() {
    return new Intl.NumberFormat("vi-VN", {
      style: "currency",
      currency: "VND"
    }).format(this.totalAmount);
  }
}
