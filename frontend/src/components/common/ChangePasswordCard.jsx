import React, { useState } from "react";
import { authApi } from "../../api/authApi.js";
import { useNotification } from "../../context/NotificationContext.jsx";
import { IconAccounts } from "./Icons.jsx";

export default function ChangePasswordCard({ userId }) {
  const { showError, showSuccess } = useNotification();
  const [form, setForm] = useState({
    currentPassword: "",
    newPassword: "",
    confirmPassword: ""
  });
  const [saving, setSaving] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!userId) {
      showError("Không xác định được tài khoản.");
      return;
    }
    if (!form.currentPassword) {
      showError("Vui lòng nhập mật khẩu hiện tại.");
      return;
    }
    if (!form.newPassword || form.newPassword.length < 6) {
      showError("Mật khẩu mới phải từ 6 ký tự trở lên.");
      return;
    }
    if (form.newPassword === form.currentPassword) {
      showError("Mật khẩu mới phải khác mật khẩu hiện tại.");
      return;
    }
    if (form.newPassword !== form.confirmPassword) {
      showError("Xác nhận mật khẩu mới không khớp.");
      return;
    }

    setSaving(true);
    try {
      const res = await authApi.changePassword({
        userId,
        currentPassword: form.currentPassword,
        newPassword: form.newPassword,
        confirmPassword: form.confirmPassword
      });
      showSuccess(res?.message || "Đổi mật khẩu thành công!");
      setForm({ currentPassword: "", newPassword: "", confirmPassword: "" });
    } catch (err) {
      showError(err.data?.message || err.message || "Đổi mật khẩu thất bại!");
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="change-password-card">
      <div className="change-password-header">
        <h3>
          <IconAccounts size={18} color="var(--color-primary)" />
          Đổi mật khẩu
        </h3>
      </div>

      <form onSubmit={handleSubmit}>
        <div className="change-password-grid">
          <div className="form-group">
            <label>Mật khẩu hiện tại</label>
            <input
              type="password"
              required
              className="form-control"
              placeholder="Nhập mật khẩu cũ"
              value={form.currentPassword}
              onChange={(e) => setForm({ ...form, currentPassword: e.target.value })}
            />
          </div>

          <div className="form-group">
            <label>Mật khẩu mới</label>
            <input
              type="password"
              required
              className="form-control"
              placeholder="Ít nhất 6 ký tự"
              value={form.newPassword}
              onChange={(e) => setForm({ ...form, newPassword: e.target.value })}
            />
          </div>

          <div className="form-group">
            <label>Xác nhận mật khẩu mới</label>
            <input
              type="password"
              required
              className="form-control"
              placeholder="Nhập lại mật khẩu mới"
              value={form.confirmPassword}
              onChange={(e) => setForm({ ...form, confirmPassword: e.target.value })}
            />
          </div>
        </div>

        <div className="change-password-actions">
          <button type="submit" className="btn-admin-action" disabled={saving}>
            {saving ? "Đang cập nhật..." : "Đổi mật khẩu"}
          </button>
        </div>
      </form>
    </div>
  );
}
