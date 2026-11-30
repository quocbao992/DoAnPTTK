import React, { useState, useEffect } from "react";
import { useAuth } from "../context/AuthContext.jsx";
import { useNotification } from "../context/NotificationContext.jsx";
import { customerApi } from "../api/customerApi.js";
import { validateFullName, validatePhone } from "../utils/validators.js";
import { IconPackage } from "../components/common/Icons.jsx";
import ChangePasswordCard from "../components/common/ChangePasswordCard.jsx";

export default function ProfilePage({ onNavigate }) {
  const { user, isAuthenticated, logout } = useAuth();
  const { showError, showSuccess, showLoginRequired } = useNotification();
  const [profile, setProfile] = useState({
    name: "",
    phone: "",
    dateOfBirth: "",
    gender: true,
    address: ""
  });
  const [subscriptions, setSubscriptions] = useState([]);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (!isAuthenticated || !user) {
      showLoginRequired("Bạn cần đăng nhập để tiếp tục.");
      onNavigate("home");
      return;
    }
    loadProfile();
  }, [isAuthenticated, user]);

  const loadProfile = async () => {
    const uid = user?.userId || user?.id;
    let resolvedSubs = [];
    try {
      const data = await customerApi.getProfile(uid);
      if (data) {
        setProfile({
          name: data.name || user?.name || user?.fullName || "",
          phone: data.phone || "",
          dateOfBirth: data.dateOfBirth || "",
          gender: data.gender !== undefined ? data.gender : true,
          address: data.address || ""
        });
        if (Array.isArray(data.subscriptions)) {
          resolvedSubs = data.subscriptions;
        } else if (Array.isArray(data.subscriptionList)) {
          resolvedSubs = data.subscriptionList;
        }
      }
    } catch {
      setProfile({
        name: user?.name || user?.fullName || user?.username || "",
        phone: user?.phone || "",
        dateOfBirth: "",
        gender: true,
        address: ""
      });
    }

    if (resolvedSubs.length === 0 && uid) {
      try {
        const subData = await customerApi.getSubscriptions(uid);
        if (Array.isArray(subData)) {
          resolvedSubs = subData;
        }
      } catch {
      }
    }

    setSubscriptions(resolvedSubs);
  };

  const handleUpdate = async (e) => {
    e.preventDefault();
    if (!isAuthenticated || !user) {
      showLoginRequired("Bạn cần đăng nhập để tiếp tục.");
      return;
    }

    const nameError = validateFullName(profile.name);
    if (nameError) {
      showError(nameError, "Thông tin không hợp lệ");
      return;
    }

    const phoneError = validatePhone(profile.phone, { required: false });
    if (phoneError) {
      showError(phoneError, "Thông tin không hợp lệ");
      return;
    }

    setLoading(true);
    try {
      const payload = {
        ...profile,
        name: profile.name.trim(),
        phone: profile.phone ? profile.phone.trim() : "",
        dateOfBirth: profile.dateOfBirth || null
      };
      const res = await customerApi.updateProfile(payload);
      if (res?.data) {
        setProfile({
          name: res.data.name || payload.name,
          phone: res.data.phone || payload.phone,
          dateOfBirth: res.data.dateOfBirth || payload.dateOfBirth || "",
          gender: res.data.gender !== undefined ? res.data.gender : payload.gender,
          address: res.data.address || payload.address
        });
      }
      showSuccess(res?.message || "Cập nhật hồ sơ thành công!");
    } catch (err) {
      showError(err.data?.message || err.message || "Cập nhật hồ sơ thất bại!");
    } finally {
      setLoading(false);
    }
  };

  if (!isAuthenticated || !user) {
    return null;
  }

  const formatPrice = (val) => {
    return new Intl.NumberFormat("vi-VN", { style: "currency", currency: "VND" }).format(val || 0);
  };

  return (
    <div className="page profile-page">
      <div className="container" style={{ maxWidth: "760px" }}>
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
                Tài khoản: <strong>{user?.username}</strong>
              </p>
            </div>
          </div>

          <form onSubmit={handleUpdate}>
            <div className="form-group">
              <label>Họ và tên</label>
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
                  placeholder="0901234567"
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
                {loading ? "Đang lưu..." : "Lưu hồ sơ"}
              </button>
            </div>
          </form>
        </div>

        <div className="admin-panel-card" style={{ padding: "28px" }}>
          <div style={{ display: "flex", alignItems: "center", justifyContent: "space-between", marginBottom: "16px" }}>
            <h3 style={{ fontSize: "1.15rem", fontWeight: 600, display: "flex", alignItems: "center", gap: "8px" }}>
              <IconPackage size={18} color="var(--color-primary)" />
              Gói Tập Đang Sử Dụng
            </h3>
            <button
              type="button"
              className="btn-outline-action"
              style={{ padding: "4px 10px", fontSize: "12px" }}
              onClick={() => onNavigate("packages")}
            >
              Đăng ký thêm
            </button>
          </div>

          {subscriptions.length === 0 ? (
            <div className="status-box empty-box">
              Bạn chưa đăng ký gói tập nào.
            </div>
          ) : (
            <div style={{ display: "flex", flexDirection: "column", gap: "12px" }}>
              {subscriptions.map((sub) => {
                const statusUpper = (sub.status || "ACTIVE").toUpperCase();
                const statusMap = {
                  ACTIVE: { text: "ĐANG HOẠT ĐỘNG", className: "badge-success", dateLabel: "Hạn sử dụng:" },
                  QUEUED: { text: "CHỜ KÍCH HOẠT", className: "badge-warning", dateLabel: "Dự kiến hiệu lực:" },
                  EXPIRED: { text: "HẾT HẠN", className: "badge-danger", dateLabel: "Hạn sử dụng:" },
                  CANCELLED: { text: "ĐÃ HỦY", className: "badge-danger", dateLabel: "Hạn sử dụng:" }
                };
                const statusInfo = statusMap[statusUpper] || {
                  text: "ĐANG HOẠT ĐỘNG",
                  className: "badge-success",
                  dateLabel: "Hạn sử dụng:"
                };

                return (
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
                        {statusInfo.dateLabel}{" "}
                        <strong>{sub.startDate ? new Date(sub.startDate).toLocaleDateString("vi-VN") : "Hôm nay"}</strong> →{" "}
                        <strong>{sub.endDate ? new Date(sub.endDate).toLocaleDateString("vi-VN") : "30 ngày"}</strong>
                      </div>
                    </div>

                    <div style={{ display: "flex", alignItems: "center", gap: "12px" }}>
                      <span className={`badge ${statusInfo.className}`}>
                        {statusInfo.text}
                      </span>
                      <span style={{ fontWeight: 700, color: "var(--color-primary)" }}>
                        {formatPrice(sub.price)}
                      </span>
                    </div>
                  </div>
                );
              })}
            </div>
          )}
        </div>

        <ChangePasswordCard userId={user?.userId || user?.id} />
      </div>
    </div>
  );
}
