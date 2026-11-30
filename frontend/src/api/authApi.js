import { httpClient } from "../core/httpClient.js";

export class AuthApi {
  constructor() {
    this.endpoint = "/api/auth";
  }

  clearSession() {
    localStorage.removeItem("user_session");
    localStorage.removeItem("auth_token");
  }

  async login(credentials) {
    this.clearSession();
    const data = await httpClient.post(`${this.endpoint}/login`, credentials);
    if (!data || !data.userId) {
      throw new Error(
        data?.message ||
          data?.error ||
          "Tài khoản không tồn tại hoặc thông tin đăng nhập không chính xác!"
      );
    }
    localStorage.setItem("user_session", JSON.stringify(data));
    localStorage.setItem("auth_token", "SESSION_" + data.userId);
    return data;
  }

  async checkAvailability({ username, email, phone } = {}) {
    const params = new URLSearchParams();
    if (username && username.trim()) params.set("username", username.trim());
    if (email && email.trim()) params.set("email", email.trim());
    if (phone && phone.trim()) params.set("phone", phone.trim());
    const qs = params.toString();
    return await httpClient.get(`${this.endpoint}/check-availability${qs ? `?${qs}` : ""}`);
  }

  async register(userData) {
    return await httpClient.post(`${this.endpoint}/signup`, userData);
  }

  async changePassword({ userId, currentPassword, newPassword, confirmPassword }) {
    return await httpClient.post(`${this.endpoint}/change-password`, {
      userId,
      currentPassword,
      newPassword,
      ...(confirmPassword !== undefined ? { confirmPassword } : {})
    });
  }

  async logout() {
    try {
      await httpClient.post(`${this.endpoint}/logout`, {});
    } catch {
    } finally {
      this.clearSession();
    }
    return { success: true };
  }

  getCurrentUser() {
    try {
      const saved = localStorage.getItem("user_session");
      const parsed = saved ? JSON.parse(saved) : null;
      if (!parsed || !parsed.userId) {
        return null;
      }
      return parsed;
    } catch {
      return null;
    }
  }
}

export const authApi = new AuthApi();
