import React, { useState } from "react";
import { useAuth } from "../context/AuthContext.jsx";

export default function RegisterPage({ onNavigate }) {
  const { register, loading } = useAuth();
  const [formData, setFormData] = useState({
    username: "",
    password: "",
    name: "",
    email: "",
    phone: "",
    gender: true,
    dateOfBirth: "",
    address: ""
  });
  const [confirmPassword, setConfirmPassword] = useState("");
  const [error, setError] = useState("");
  const [success, setSuccess] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");

    if (formData.password !== confirmPassword) {
      setError("Mật khẩu xác nhận không trùng khớp! Vui lòng kiểm tra lại.");
      return;
    }

    if (formData.password.length < 6) {
      setError("Mật khẩu phải có độ dài từ 6 ký tự trở lên để đảm bảo an toàn!");
      return;
    }

    const res = await register(formData);
    if (res.success) {
      setSuccess(true);
      setTimeout(() => onNavigate("login"), 2000);
    } else {
      setError(res.error || "Đăng ký không thành công. Vui lòng kiểm tra lại thông tin!");
    }
  };

  return (
    <div className="page register-page">
      <div className="container">
        <div className="auth-wrapper" style={{ maxWidth: "500px" }}>
          <div className="auth-header">
            <h2>Đăng Ký Hội Viên Mới</h2>
            <p>Gia nhập WebGym Fitness để nhận nhiều ưu đãi tập luyện</p>
          </div>

          {error && <div className="status-box error-box" style={{ marginBottom: "16px" }}>{error}</div>}
          {success && (
            <div className="status-box loading-box" style={{ marginBottom: "16px" }}>
              Đăng ký thành công! Đang chuyển hướng sang trang đăng nhập...
            </div>
          )}

          <form onSubmit={handleSubmit}>
            <div className="form-row">
              <div className="form-group">
                <label>Họ và tên (*)</label>
                <input
                  type="text"
                  required
                  className="form-control"
                  placeholder="Nguyễn Văn A"
                  value={formData.name}
                  onChange={(e) => setFormData({ ...formData, name: e.target.value })}
                />
              </div>

              <div className="form-group">
                <label>Tên đăng nhập (*)</label>
                <input
                  type="text"
                  required
                  className="form-control"
                  placeholder="nguyenvana"
                  value={formData.username}
                  onChange={(e) => setFormData({ ...formData, username: e.target.value })}
                />
              </div>
            </div>

            <div className="form-row">
              <div className="form-group">
                <label>Mật khẩu (*)</label>
                <input
                  type="password"
                  required
                  className="form-control"
                  placeholder="Mật khẩu bảo mật..."
                  value={formData.password}
                  onChange={(e) => setFormData({ ...formData, password: e.target.value })}
                />
              </div>

              <div className="form-group">
                <label>Xác nhận mật khẩu (*)</label>
                <input
                  type="password"
                  required
                  className="form-control"
                  placeholder="Nhập lại mật khẩu..."
                  value={confirmPassword}
                  onChange={(e) => setConfirmPassword(e.target.value)}
                />
              </div>
            </div>

            <div className="form-row">
              <div className="form-group">
                <label>Số điện thoại (*)</label>
                <input
                  type="text"
                  required
                  className="form-control"
                  placeholder="0901234567"
                  value={formData.phone}
                  onChange={(e) => setFormData({ ...formData, phone: e.target.value })}
                />
              </div>

              <div className="form-group">
                <label>Email liên hệ</label>
                <input
                  type="email"
                  className="form-control"
                  placeholder="email@example.com"
                  value={formData.email}
                  onChange={(e) => setFormData({ ...formData, email: e.target.value })}
                />
              </div>
            </div>

            <div className="form-row">
              <div className="form-group">
                <label>Ngày sinh</label>
                <input
                  type="date"
                  className="form-control"
                  value={formData.dateOfBirth}
                  onChange={(e) => setFormData({ ...formData, dateOfBirth: e.target.value })}
                />
              </div>

              <div className="form-group">
                <label>Giới tính</label>
                <div style={{ display: "flex", gap: "20px", marginTop: "10px" }}>
                  <label style={{ display: "flex", alignItems: "center", gap: "6px", cursor: "pointer" }}>
                    <input
                      type="radio"
                      name="reg_gender"
                      checked={formData.gender === true}
                      onChange={() => setFormData({ ...formData, gender: true })}
                    />
                    Nam
                  </label>
                  <label style={{ display: "flex", alignItems: "center", gap: "6px", cursor: "pointer" }}>
                    <input
                      type="radio"
                      name="reg_gender"
                      checked={formData.gender === false}
                      onChange={() => setFormData({ ...formData, gender: false })}
                    />
                    Nữ
                  </label>
                </div>
              </div>
            </div>

            <div className="form-group">
              <label>Địa chỉ liên hệ</label>
              <input
                type="text"
                className="form-control"
                placeholder="Số nhà, tên đường, phường/xã, quận/huyện..."
                value={formData.address}
                onChange={(e) => setFormData({ ...formData, address: e.target.value })}
              />
            </div>

            <button type="submit" className="auth-submit-btn" disabled={loading}>
              {loading ? "Đang xử lý..." : "Đăng Ký Tài Khoản"}
            </button>
          </form>

          <div className="auth-switch">
            Đã có tài khoản hội viên?
            <button type="button" onClick={() => onNavigate("login")}>
              Đăng nhập ngay
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}
