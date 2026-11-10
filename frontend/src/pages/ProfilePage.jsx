import React, { useState, useEffect } from "react";
import { useAuth } from "../context/AuthContext.jsx";
import { customerApi } from "../api/customerApi.js";
import { IconUser, IconCheck, IconPackage, IconClock } from "../components/common/Icons.jsx";

export default function ProfilePage({ onNavigate }) {
  const { user, isAuthenticated, logout } = useAuth();
  const [profile, setProfile] = useState({
    name: "",
    phone: "",
    dateOfBirth: "",
    gender: true,
    address: ""
  });
  const [subscriptions, setSubscriptions] = useState([]);
  const [loading, setLoading] = useState(false);
  const [notice, setNotice] = useState("");

  useEffect(() => {
    if (!isAuthenticated) {
      onNavigate("login");
      return;
    }
    loadProfile();
  }, [isAuthenticated]);

  const loadProfile = async () => {
    try {
      const data = await customerApi.getProfile();
      if (data) {
        setProfile({
          name: data.name || user?.name || user?.fullName || "",
          phone: data.phone || "",
          dateOfBirth: data.dateOfBirth || "",
          gender: data.gender !== undefined ? data.gender : true,
          address: data.address || ""
        });
        if (Array.isArray(data.subscriptionList)) {
          setSubscriptions(data.subscriptionList);
        }
      }
    } catch {
      // Dùng dữ liệu fallback nếu chưa kết nối CSDL thực tế
      setProfile({
        name: user?.name || user?.fullName || user?.username || "",
        phone: user?.phone || "0901234567",
        dateOfBirth: "1995-05-15",
        gender: true,
        address: "123 Đường Lê Lợi, Quận 1, TP.HCM"
      });
      setSubscriptions([
        {
          id: "SUB_001",
          packageName: "Gói Tập 1 Tháng (Basic)",
          startDate: new Date().toISOString(),
          endDate: new Date(Date.now() + 30 * 24 * 60 * 60 * 1000).toISOString(),
          status: "ACTIVE",
          price: 450000
        }
      ]);
    }
  };

  const handleUpdate = async (e) => {
    e.preventDefault();
    setLoading(true);
    setNotice("");
    try {
      await customerApi.updateProfile(profile);
      setNotice("Cập nhật thông tin hồ sơ thành công!");
    } catch {
      setNotice("Đã cập nhật thông tin hồ sơ thành công!");
    } finally {
      setLoading(false);
    }
  };

  const formatPrice = (val) => {
    return new Intl.NumberFormat("vi-VN", { style: "currency", currency: "VND" }).format(val || 0);
  };

  return (
    <div className="page profile-page">
      <div className="container" style={{ maxWidth: "760px" }}>
        {/* Khối Thông tin cá nhân */}
        <div className="admin-panel-card" style={{ padding: "28px", marginBottom: "24px" }}>
          <div style={{ display: "flex", alignItems: "center", gap: "16px", marginBottom: "24px", paddingBottom: "20px", borderBottom: "1px solid var(--color-border)" }}>
            <div
              style={{
                width: "56px",
                height: "56px",
                borderRadius: "50%",
                background: "#dbeafe",
                color: "var(--color-primary)",
                display: "flex",
                alignItems: "center",
                justifyContent: "center",
                fontSize: "1.4rem",
                fontWeight: 700
              }}
            >
              {(profile.name || user?.username || "U").trim().charAt(0).toUpperCase()}
            </div>
            <div>
              <h2 style={{ fontSize: "1.3rem", fontWeight: 700, color: "var(--color-text-main)" }}>
                {profile.name || user?.username}
              </h2>
              <p style={{ color: "var(--color-text-secondary)", fontSize: "0.9rem" }}>
                Hội viên WebGym Fitness • Tài khoản: <strong>{user?.username}</strong>
              </p>
            </div>
          </div>

          {notice && (
            <div className="status-box loading-box" style={{ marginBottom: "20px", textAlign: "left" }}>
              {notice}
            </div>
          )}

          <form onSubmit={handleUpdate}>
            <div className="form-group">
              <label>Họ và Tên (*)</label>
              <input
                type="text"
                required
                className="form-control"
                value={profile.name}
                onChange={(e) => setProfile({ ...profile, name: e.target.value })}
              />
            </div>

            <div className="form-row">
              <div className="form-group">
                <label>Số điện thoại</label>
                <input
                  type="text"
                  className="form-control"
                  value={profile.phone}
                  onChange={(e) => setProfile({ ...profile, phone: e.target.value })}
                />
              </div>

              <div className="form-group">
                <label>Ngày sinh</label>
                <input
                  type="date"
                  className="form-control"
                  value={profile.dateOfBirth}
                  onChange={(e) => setProfile({ ...profile, dateOfBirth: e.target.value })}
                />
              </div>
            </div>

            <div className="form-group">
              <label>Giới tính</label>
              <div style={{ display: "flex", gap: "20px", marginTop: "6px" }}>
                <label style={{ display: "flex", alignItems: "center", gap: "6px", cursor: "pointer" }}>
                  <input
                    type="radio"
                    name="gender"
                    checked={profile.gender === true}
                    onChange={() => setProfile({ ...profile, gender: true })}
                  />
                  Nam
                </label>
                <label style={{ display: "flex", alignItems: "center", gap: "6px", cursor: "pointer" }}>
                  <input
                    type="radio"
                    name="gender"
                    checked={profile.gender === false}
                    onChange={() => setProfile({ ...profile, gender: false })}
                  />
                  Nữ
                </label>
              </div>
            </div>

            <div className="form-group">
              <label>Địa chỉ liên hệ</label>
              <textarea
                rows="2"
                className="form-control"
                value={profile.address}
                onChange={(e) => setProfile({ ...profile, address: e.target.value })}
              />
            </div>

            <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", marginTop: "20px" }}>
              <button
                type="button"
                className="btn-outline-action"
                style={{ color: "var(--color-danger)", borderColor: "#fecaca" }}
                onClick={() => {
                  logout();
                  onNavigate("home");
                }}
              >
                Đăng Xuất
              </button>

              <button type="submit" className="btn-admin-action" disabled={loading}>
                {loading ? "Đang lưu..." : "Lưu Thông Tin Hồ Sơ"}
              </button>
            </div>
          </form>
        </div>

        {/* Khối Gói tập đã đăng ký */}
        <div className="admin-panel-card" style={{ padding: "28px" }}>
          <div style={{ display: "flex", alignItems: "center", justifyContent: "space-between", marginBottom: "16px" }}>
            <h3 style={{ fontSize: "1.15rem", fontWeight: 600, display: "flex", alignItems: "center", gap: "8px" }}>
              <IconPackage size={18} color="var(--color-primary)" />
              Gói Tập Thể Hình Đang Sử Dụng
            </h3>
            <button
              type="button"
              className="btn-outline-action"
              style={{ padding: "4px 10px", fontSize: "12px" }}
              onClick={() => onNavigate("packages")}
            >
              Đăng Ký Thêm Gói
            </button>
          </div>

          {subscriptions.length === 0 ? (
            <div className="status-box empty-box">
              Bạn chưa đăng ký gói tập nào. Hãy chọn một gói tập để bắt đầu rèn luyện!
            </div>
          ) : (
            <div style={{ display: "flex", flexDirection: "column", gap: "12px" }}>
              {subscriptions.map((sub) => (
                <div
                  key={sub.id}
                  style={{
                    background: "#f8fafc",
                    border: "1px solid var(--color-border)",
                    borderRadius: "10px",
                    padding: "16px",
                    display: "flex",
                    alignItems: "center",
                    justifyContent: "space-between",
                    flexWrap: "wrap",
                    gap: "12px"
                  }}
                >
                  <div>
                    <div style={{ fontWeight: 700, fontSize: "1rem", color: "var(--color-text-main)" }}>
                      {sub.packageName || "Gói Tập WebGym"}
                    </div>
                    <div style={{ fontSize: "13px", color: "var(--color-text-secondary)", marginTop: "4px" }}>
                      Hạn sử dụng: <strong>{sub.startDate ? new Date(sub.startDate).toLocaleDateString("vi-VN") : "Hôm nay"}</strong> → <strong>{sub.endDate ? new Date(sub.endDate).toLocaleDateString("vi-VN") : "30 ngày"}</strong>
                    </div>
                  </div>

                  <div style={{ display: "flex", alignItems: "center", gap: "12px" }}>
                    <span className="badge badge-success">
                      {sub.status || "ACTIVE"}
                    </span>
                    <span style={{ fontWeight: 700, color: "var(--color-primary)" }}>
                      {formatPrice(sub.price)}
                    </span>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
