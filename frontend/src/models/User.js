export class User {
  constructor(data = {}) {
    this.id = data.id || data.userId || "";
    this.username = data.username || "";
    this.name = data.name || data.fullName || "";
    this.role = (data.role || "CUSTOMER").toUpperCase();
    this.email = data.email || "";
    this.avatarUrl = data.avatarUrl || null;
  }

  isAdmin() {
    return this.role.includes("ADMIN");
  }

  isStaff() {
    return this.role.includes("STAFF") || this.role.includes("BARISTA");
  }

  isCustomer() {
    return this.role.includes("CUSTOMER") || this.role.includes("USER");
  }

  getDisplayName() {
    return this.name || this.username || "Người dùng";
  }

  getAvatarInitial() {
    const name = this.getDisplayName();
    return name.trim().charAt(0).toUpperCase();
  }
}
