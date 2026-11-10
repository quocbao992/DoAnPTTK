import { httpClient } from "../core/httpClient.js";

export class AuthApi {
  constructor() {
    this.endpoint = "/api/auth";
  }

  async login(credentials) {
    const data = await httpClient.post(`${this.endpoint}/login`, credentials);
    if (data && data.userId) {
      localStorage.setItem("user_session", JSON.stringify(data));
      localStorage.setItem("auth_token", "SESSION_" + data.userId);
    }
    return data;
  }

  async register(userData) {
    return await httpClient.post(`${this.endpoint}/signup`, userData);
  }

  async logout() {
    try {
      await httpClient.post(`${this.endpoint}/logout`, {});
    } catch {
      // Ignored
    } finally {
      localStorage.removeItem("user_session");
      localStorage.removeItem("auth_token");
    }
    return { success: true };
  }

  getCurrentUser() {
    try {
      const saved = localStorage.getItem("user_session");
      return saved ? JSON.parse(saved) : null;
    } catch {
      return null;
    }
  }
}

export const authApi = new AuthApi();
