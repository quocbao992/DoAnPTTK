import React, { useState } from "react";
import { useAuth } from "../context/AuthContext.jsx";
import { useNotification } from "../context/NotificationContext.jsx";
import { authApi } from "../api/authApi.js";
import { validateFullName, validatePhone } from "../utils/validators.js";

const STEPS = [
  { id: 1, label: "Tài khoản" },
  { id: 2, label: "Cá nhân" },
  { id: 3, label: "Bổ sung" }
];

export default function RegisterPage({ onNavigate }) {
  const { register, loading } = useAuth();
  const { showError, showSuccess } = useNotification();
  const [step, setStep] = useState(1);
  const [checking, setChecking] = useState(false);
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

  const validateStepOne = () => {
    const uname = formData.username.trim();
    if (!uname) {
      return "Vui lòng nhập tên đăng nhập";
    }
    if (uname.length < 3 || /\s/.test(uname)) {
      return "Tên đăng nhập tối thiểu 3 ký tự và không chứa khoảng trắng";
    }
    if (!formData.password || formData.password.length < 6) {
      return "Mật khẩu phải có từ 6 ký tự trở lên";
    }
    if (formData.password !== confirmPassword) {
      return "Mật khẩu xác nhận không trùng khớp";
    }
    return "";
  };

  const validateStepTwo = () => {
    const nameError = validateFullName(formData.name);
    if (nameError) return nameError;

    const phoneError = validatePhone(formData.phone, { required: true });
    if (phoneError) return phoneError;

    if (formData.email.trim() && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(formData.email.trim())) {
      return "Email không đúng định dạng";
    }
    return "";
  };

  const handleNext = async () => {
    if (checking) return;

    if (step === 1) {
      const err = validateStepOne();
      if (err) {
        showError(err, "Thông tin chưa hợp lệ");
        return;
      }

      setChecking(true);
      try {
        const res = await authApi.checkAvailability({ username: formData.username });
        if (res && res.available === false) {
          showError(res.message || "Tên đăng nhập đã tồn tại", "Thông tin chưa hợp lệ");
          return;
        }
        setStep(2);
      } catch (apiErr) {
        showError(apiErr.data?.message || apiErr.message || "Không thể kiểm tra tên đăng nhập");
      } finally {
        setChecking(false);
      }
    } else if (step === 2) {
      const err = validateStepTwo();
      if (err) {
        showError(err, "Thông tin chưa hợp lệ");
        return;
      }

      setChecking(true);
      try {
        const res = await authApi.checkAvailability({
          email: formData.email,
          phone: formData.phone
        });
        if (res && res.available === false) {
          showError(res.message || "Email hoặc số điện thoại đã được sử dụng", "Thông tin chưa hợp lệ");
          return;
        }
        setStep(3);
      } catch (apiErr) {
        showError(apiErr.data?.message || apiErr.message || "Không thể kiểm tra thông tin");
      } finally {
        setChecking(false);
      }
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    if (step < 3) {
      await handleNext();
      return;
    }

    const step1Err = validateStepOne();
    if (step1Err) {
      setStep(1);
      showError(step1Err, "Thông tin chưa hợp lệ");
      return;
    }

    const step2Err = validateStepTwo();
    if (step2Err) {
      setStep(2);
      showError(step2Err, "Thông tin chưa hợp lệ");
      return;
    }

    const res = await register({
      ...formData,
      name: formData.name.trim(),
      phone: formData.phone.trim(),
      username: formData.username.trim(),
      email: formData.email.trim()
    });

    if (res.success) {
      await showSuccess("Đăng ký tài khoản thành công.", "Hoàn tất");
      onNavigate("login");
    } else {
      showError(res.error || "Đăng ký không thành công", "Đăng ký thất bại");
    }
  };

  return (
    <div className="auth-screen">
      <div className="auth-card auth-card-register">
        <div className="auth-logo-badge" aria-hidden="true">
          <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
            <path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2" />
            <circle cx="9" cy="7" r="4" />
            <line x1="19" y1="8" x2="19" y2="14" />
            <line x1="22" y1="11" x2="16" y2="11" />
          </svg>
        </div>

        <div className="auth-card-header">
          <h2>Tạo tài khoản</h2>
          <p>Hoàn tất 3 bước để đăng ký</p>
        </div>

        <div className="register-stepper" aria-label="Tiến trình đăng ký">
          {STEPS.map((item) => {
            const isActive = step === item.id;
            const isDone = step > item.id;
            return (
              <div
                key={item.id}
                className={`stepper-item ${isActive ? "active" : ""} ${isDone ? "done" : ""}`}
              >
                <span className="stepper-dot">{isDone ? "✓" : item.id}</span>
                <span className="stepper-label">{item.label}</span>
              </div>
            );
          })}
        </div>

        <form onSubmit={handleSubmit} noValidate>
          {step === 1 && (
            <>
              <div className="auth-field">
                <label htmlFor="reg-username">Tên đăng nhập</label>
                <div className="auth-input-wrap">
                  <span className="auth-input-icon" aria-hidden="true">
                    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
                      <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2" />
                      <circle cx="12" cy="7" r="4" />
                    </svg>
                  </span>
                  <input
                    id="reg-username"
                    type="text"
                    className="auth-input"
                    placeholder="nguyenvana"
                    value={formData.username}
                    onChange={(e) => setFormData({ ...formData, username: e.target.value })}
                  />
                </div>
              </div>

              <div className="auth-field">
                <label htmlFor="reg-password">Mật khẩu</label>
                <div className="auth-input-wrap">
                  <span className="auth-input-icon" aria-hidden="true">
                    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
                      <rect x="3" y="11" width="18" height="11" rx="2" ry="2" />
                      <path d="M7 11V7a5 5 0 0 1 10 0v4" />
                    </svg>
                  </span>
                  <input
                    id="reg-password"
                    type="password"
                    className="auth-input"
                    placeholder="Tối thiểu 6 ký tự"
                    value={formData.password}
                    onChange={(e) => setFormData({ ...formData, password: e.target.value })}
                  />
                </div>
              </div>

              <div className="auth-field">
                <label htmlFor="reg-confirm-password">Xác nhận mật khẩu</label>
                <div className="auth-input-wrap">
                  <span className="auth-input-icon" aria-hidden="true">
                    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
                      <rect x="3" y="11" width="18" height="11" rx="2" ry="2" />
                      <path d="M7 11V7a5 5 0 0 1 10 0v4" />
                    </svg>
                  </span>
                  <input
                    id="reg-confirm-password"
                    type="password"
                    className="auth-input"
                    placeholder="Nhập lại mật khẩu"
                    value={confirmPassword}
                    onChange={(e) => setConfirmPassword(e.target.value)}
                  />
                </div>
              </div>

              <button type="button" className="auth-primary-btn" disabled={checking} onClick={handleNext}>
                {checking ? "Đang kiểm tra..." : "Tiếp tục"}
              </button>
            </>
          )}

          {step === 2 && (
            <>
              <div className="auth-field">
                <label htmlFor="reg-name">Họ và tên</label>
                <div className="auth-input-wrap">
                  <span className="auth-input-icon" aria-hidden="true">
                    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
                      <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2" />
                      <circle cx="12" cy="7" r="4" />
                    </svg>
                  </span>
                  <input
                    id="reg-name"
                    type="text"
                    className="auth-input"
                    placeholder="Nguyễn Văn A"
                    value={formData.name}
                    onChange={(e) => setFormData({ ...formData, name: e.target.value })}
                  />
                </div>
              </div>

              <div className="auth-field">
                <label htmlFor="reg-phone">Số điện thoại</label>
                <div className="auth-input-wrap">
                  <span className="auth-input-icon" aria-hidden="true">
                    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
                      <path d="M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07 19.5 19.5 0 0 1-6-6 19.79 19.79 0 0 1-3.07-8.67A2 2 0 0 1 4.11 2h3a2 2 0 0 1 2 1.72 12.84 12.84 0 0 0 .7 2.81 2 2 0 0 1-.45 2.11L8.09 9.91a16 16 0 0 0 6 6l1.27-1.27a2 2 0 0 1 2.11-.45 12.84 12.84 0 0 0 2.81.7A2 2 0 0 1 22 16.92z" />
                    </svg>
                  </span>
                  <input
                    id="reg-phone"
                    type="text"
                    className="auth-input"
                    placeholder="0901234567"
                    value={formData.phone}
                    onChange={(e) => setFormData({ ...formData, phone: e.target.value })}
                  />
                </div>
              </div>

              <div className="auth-field">
                <label htmlFor="reg-email">Email</label>
                <div className="auth-input-wrap">
                  <span className="auth-input-icon" aria-hidden="true">
                    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
                      <rect x="2" y="4" width="20" height="16" rx="2" />
                      <path d="m22 7-8.97 5.7a1.94 1.94 0 0 1-2.06 0L2 7" />
                    </svg>
                  </span>
                  <input
                    id="reg-email"
                    type="email"
                    className="auth-input"
                    placeholder="name@mail.com"
                    value={formData.email}
                    onChange={(e) => setFormData({ ...formData, email: e.target.value })}
                  />
                </div>
              </div>

              <div className="auth-step-actions">
                <button type="button" className="auth-secondary-btn" disabled={checking} onClick={() => setStep(1)}>
                  Quay lại
                </button>
                <button type="button" className="auth-primary-btn" disabled={checking} onClick={handleNext}>
                  {checking ? "Đang kiểm tra..." : "Tiếp tục"}
                </button>
              </div>
            </>
          )}

          {step === 3 && (
            <>
              <div className="auth-row-2">
                <div className="auth-field">
                  <label htmlFor="reg-dob">Ngày sinh</label>
                  <input
                    id="reg-dob"
                    type="date"
                    className="auth-input auth-input-plain"
                    value={formData.dateOfBirth}
                    onChange={(e) => setFormData({ ...formData, dateOfBirth: e.target.value })}
                  />
                </div>

                <div className="auth-field">
                  <label>Giới tính</label>
                  <div className="auth-gender-group">
                    <button
                      type="button"
                      className={`auth-gender-btn ${formData.gender === true ? "active" : ""}`}
                      onClick={() => setFormData({ ...formData, gender: true })}
                    >
                      Nam
                    </button>
                    <button
                      type="button"
                      className={`auth-gender-btn ${formData.gender === false ? "active" : ""}`}
                      onClick={() => setFormData({ ...formData, gender: false })}
                    >
                      Nữ
                    </button>
                  </div>
                </div>
              </div>

              <div className="auth-field">
                <label htmlFor="reg-address">Địa chỉ</label>
                <div className="auth-input-wrap">
                  <span className="auth-input-icon" aria-hidden="true">
                    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
                      <path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z" />
                      <circle cx="12" cy="10" r="3" />
                    </svg>
                  </span>
                  <input
                    id="reg-address"
                    type="text"
                    className="auth-input"
                    placeholder="Số nhà, đường, quận/huyện"
                    value={formData.address}
                    onChange={(e) => setFormData({ ...formData, address: e.target.value })}
                  />
                </div>
              </div>

              <div className="register-summary">
                <div><span>Tài khoản:</span><strong>{formData.username}</strong></div>
                <div><span>Họ tên:</span><strong>{formData.name}</strong></div>
                <div><span>Số điện thoại:</span><strong>{formData.phone}</strong></div>
                {formData.email && <div><span>Email:</span><strong>{formData.email}</strong></div>}
              </div>

              <div className="auth-step-actions">
                <button type="button" className="auth-secondary-btn" onClick={() => setStep(2)}>
                  Quay lại
                </button>
                <button type="submit" className="auth-primary-btn" disabled={loading}>
                  {loading ? "Đang đăng ký..." : "Đăng ký"}
                </button>
              </div>
            </>
          )}
        </form>

        <div className="auth-card-footer">
          Đã có tài khoản?
          <button type="button" onClick={() => onNavigate("login")}>
            Đăng nhập
          </button>
        </div>
      </div>
    </div>
  );
}
