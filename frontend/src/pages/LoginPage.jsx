import React, { useState } from "react";
import { useAuth } from "../context/AuthContext.jsx";

export default function LoginPage({ onNavigate }) {
  const { login, loading } = useAuth();
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    const res = await login(username, password);
    if (res.success) {
      const userRole = res.data?.role || "";
      if (userRole.toUpperCase().includes("ADMIN")) {
        onNavigate("admin");
      } else {
        onNavigate("home");
      }
    } else {
      setError(res.error || "Tên đăng nhập hoặc mật khẩu không chính xác!");
    }
  };

  return (
    <div className="page login-page">
      <div className="container">
        <div className="auth-wrapper">
          <div className="auth-header">
            <h2>Đăng Nhập WebGym</h2>
            <p>Hệ thống quản lý phòng tập & dịch vụ hội viên thể hình</p>
          </div>

          {error && <div className="status-box error-box" style={{ marginBottom: "16px" }}>{error}</div>}

          <form onSubmit={handleSubmit}>
            <div className="form-group">
              <label>Tên đăng nhập (*)</label>
              <input
                type="text"
                required
                className="form-control"
                placeholder="Nhập tên đăng nhập..."
                value={username}
                onChange={(e) => setUsername(e.target.value)}
              />
            </div>

            <div className="form-group">
              <label>Mật khẩu (*)</label>
              <input
                type="password"
                required
                className="form-control"
                placeholder="Nhập mật khẩu..."
                value={password}
                onChange={(e) => setPassword(e.target.value)}
              />
            </div>

            <button type="submit" className="auth-submit-btn" disabled={loading}>
              {loading ? "Đang xác thực..." : "Đăng Nhập Ngay"}
            </button>
          </form>

          <div className="auth-switch">
            Chưa có tài khoản hội viên?
            <button type="button" onClick={() => onNavigate("register")}>
              Đăng ký ngay
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}
