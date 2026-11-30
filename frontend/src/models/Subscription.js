export class Subscription {
  constructor(data = {}) {
    this.id = data.id || "";
    this.customerId = data.customerId || "";
    this.packageId = data.packageId || "";
    this.startDate = data.startDate || new Date().toISOString();
    this.endDate = data.endDate || new Date().toISOString();
    this.status = data.status || "ACTIVE"; // ACTIVE, QUEUED, EXPIRED, CANCELLED
  }

  isActive() {
    return this.status === "ACTIVE";
  }

  isExpired() {
    return this.status === "EXPIRED" || new Date(this.endDate) < new Date();
  }

  getDaysLeft() {
    try {
      const now = new Date();
      const end = new Date(this.endDate);
      const diffTime = end - now;
      const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24));
      return diffDays > 0 ? diffDays : 0;
    } catch {
      return 0;
    }
  }

  formatEndDate() {
    try {
      return new Date(this.endDate).toLocaleDateString("vi-VN");
    } catch {
      return this.endDate;
    }
  }
}
