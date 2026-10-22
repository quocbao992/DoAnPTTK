export class GymPackage {
  constructor(data = {}) {
    this.id = data.id || "";
    this.name = data.name || "";
    this.description = data.description || "";
    this.durationInDays = Number(data.durationInDays) || 30;
    this.price = Number(data.price) || 0;
    this.status = Boolean(data.status);
  }

  formatPrice() {
    return new Intl.NumberFormat("vi-VN", {
      style: "currency",
      currency: "VND"
    }).format(this.price);
  }

  isVip() {
    const uppercaseName = this.name.toUpperCase();
    return uppercaseName.includes("VIP") || this.price >= 3000000 || this.durationInDays >= 365;
  }

  getDurationText() {
    if (this.durationInDays % 30 === 0) {
      const months = Math.floor(this.durationInDays / 30);
      return `${months} Tháng (${this.durationInDays} ngày)`;
    }
    return `${this.durationInDays} Ngày`;
  }

  calculateExpirationDate(startDate = new Date()) {
    const expiry = new Date(startDate);
    expiry.setDate(expiry.getDate() + this.durationInDays);
    return expiry.toLocaleDateString("vi-VN");
  }
}
