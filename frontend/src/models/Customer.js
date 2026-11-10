export class Customer {
  constructor(data = {}) {
    this.id = data.id || "";
    this.userId = data.userId || "";
    this.name = data.name || "";
    this.dateOfBirth = data.dateOfBirth || "";
    this.gender = data.gender !== undefined ? Boolean(data.gender) : true;
    this.address = data.address || "";
    this.phone = data.phone || "";
    this.packageName = data.packageName || "";
    this.startDate = data.startDate || null;
    this.endDate = data.endDate || null;
    this.subscriptionStatus = data.subscriptionStatus || "";
    this.daysRemaining = data.daysRemaining !== undefined && data.daysRemaining !== null ? Number(data.daysRemaining) : null;
  }

  getGenderText() {
    return this.gender ? "Nam" : "Nữ";
  }

  getDisplayInfo() {
    return `${this.name} (${this.phone || "Không có SĐT"})`;
  }

  hasActiveSubscription() {
    return Boolean(this.packageName && (this.subscriptionStatus === "ACTIVE" || (this.daysRemaining !== null && this.daysRemaining > 0)));
  }

  getRemainingDays() {
    if (this.daysRemaining !== null && this.daysRemaining !== undefined) {
      return this.daysRemaining;
    }
    if (!this.endDate) return 0;
    const end = new Date(this.endDate);
    const now = new Date();
    const diff = Math.ceil((end - now) / (1000 * 60 * 60 * 24));
    return diff > 0 ? diff : 0;
  }
}
