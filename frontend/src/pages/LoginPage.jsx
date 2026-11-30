import React, { useState } from "react";
import { useAuth } from "../context/AuthContext.jsx";
import { useNotification } from "../context/NotificationContext.jsx";
import { validateLoginIdentifier } from "../utils/validators.js";

export default function LoginPage({ onNavigate }) {
  const { login, loading } = useAuth();
  const { showError } = useNotification();
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");

  const handleSubmit = async (e) => {
    e.preventDefault();

    const trimmedIdentifier = username.trim();
    const idError = validateLoginIdentifier(trimmedIdentifier);
    if (idError) {
      showError(idError, "Thông tin chưa hợp lệ");
      return;
    }

    if (!password) {
      showError("Vui lòng nhập mật khẩu", "Thông tin chưa hợp lệ");
      return;
    }

    const res = await login(trimmedIdentifier, password);
    if (res.success && res.data?.userId) {
      const userRole = res.data?.role || "";
      if (userRole.toUpperCase().includes("ADMIN")) {
        onNavigate("admin");
      } else {
        onNavigate("home");
      }
    } else {
      showError(res.error || "Tài khoản hoặc mật khẩu không chính xác", "Đăng nhập thất bại");
    }
  };

  return (
    <div className="auth-screen">
      <div className="auth-card">
        <div className="auth-logo-badge" aria-hidden="true">
          <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
            <path d="M15 3h4a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2h-4" />
            <polyline points="10 17 15 12 10 7" />
            <line x1="15" y1="12" x2="3" y2="12" />
          </svg>
        </div>

        <div className="auth-card-header">
          <h2>Đăng nhập</h2>
          <p>Nhập thông tin tài khoản để tiếp tục</p>
        </div>

        <form onSubmit={handleSubmit} noValidate>
          <div className="auth-field">
            <label htmlFor="login-identifier">Email / Tên đăng nhập / SĐT</label>
            <div className="auth-input-wrap">
              <span className="auth-input-icon" aria-hidden="true">
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
                  <rect x="2" y="4" width="20" height="16" rx="2" />
                  <path d="m22 7-8.97 5.7a1.94 1.94 0 0 1-2.06 0L2 7" />
                </svg>
              </span>
              <input
                id="login-identifier"
                type="text"
                className="auth-input"
                placeholder="email@mail.com"
                value={username}
                onChange={(e) => setUsername(e.target.value)}
              />
            </div>
          </div>

          <div className="auth-field">
            <label htmlFor="login-password">Mật khẩu</label>
            <div className="auth-input-wrap">
              <span className="auth-input-icon" aria-hidden="true">
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
                  <rect x="3" y="11" width="18" height="11" rx="2" ry="2" />
                  <path d="M7 11V7a5 5 0 0 1 10 0v4" />
                </svg>
              </span>
              <input
                id="login-password"
                type="password"
                className="auth-input"
                placeholder="Mật khẩu"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
              />
            </div>
          </div>

          <button type="submit" className="auth-primary-btn" disabled={loading}>
            {loading ? "Đang xác thực..." : "Đăng nhập"}
          </button>
        </form>

        <div className="auth-card-footer">
          Chưa có tài khoản?
          <button type="button" onClick={() => onNavigate("register")}>
            Đăng ký
          </button>
        </div>
      </div>
    </div>
  );
}
