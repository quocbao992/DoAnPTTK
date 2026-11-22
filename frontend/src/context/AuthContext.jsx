import React, { createContext, useContext, useState, useEffect } from "react";
import { authApi } from "../api/authApi.js";

const AuthContext = createContext(null);

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(() => authApi.getCurrentUser());
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    const saved = authApi.getCurrentUser();
    if (saved) {
      setUser(saved);
    }
  }, []);

  const login = async (username, password) => {
    setLoading(true);
    try {
      const res = await authApi.login({ username, password });
      if (!res || !res.userId) {
        authApi.clearSession();
        setUser(null);
        return {
          success: false,
          error: "Tài khoản không tồn tại hoặc thông tin đăng nhập không hợp lệ!"
        };
      }
      setUser(res);
      return { success: true, data: res };
    } catch (err) {
      authApi.clearSession();
      setUser(null);
      return {
        success: false,
        error: err.data?.message || err.data?.error || err.message || "Đăng nhập thất bại"
      };
    } finally {
      setLoading(false);
    }
  };

  const register = async (registerData) => {
    setLoading(true);
    try {
      const res = await authApi.register(registerData);
      return { success: true, data: res };
    } catch (err) {
      return {
        success: false,
        error: err.data?.message || err.data?.error || err.message || "Đăng ký thất bại"
      };
    } finally {
      setLoading(false);
    }
  };

  const logout = async () => {
    await authApi.logout();
    setUser(null);
  };

  const role = user?.role || "";
  const isAdmin = role.toUpperCase().includes("ADMIN");

  const value = {
    user,
    loading,
    isAuthenticated: Boolean(user && user.userId),
    isAdmin,
    role,
    login,
    register,
    logout,
    setUser
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
};

export const useAuth = () => {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error("useAuth must be used within an AuthProvider");
  }
  return context;
};
