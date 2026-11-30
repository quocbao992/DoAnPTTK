import React, { useEffect, useState } from "react";

const ICON_CONFIG = {
  error: {
    bg: "#fef2f2",
    border: "#fecaca",
    color: "#dc2626",
    path: (
      <>
        <circle cx="12" cy="12" r="10" />
        <line x1="12" y1="8" x2="12" y2="12" />
        <line x1="12" y1="16" x2="12.01" y2="16" />
      </>
    )
  },
  success: {
    bg: "#ecfdf5",
    border: "#a7f3d0",
    color: "#059669",
    path: (
      <>
        <circle cx="12" cy="12" r="10" />
        <polyline points="9 12 11.5 14.5 16 9.5" />
      </>
    )
  },
  info: {
    bg: "#eff6ff",
    border: "#bfdbfe",
    color: "#1d4ed8",
    path: (
      <>
        <circle cx="12" cy="12" r="10" />
        <line x1="12" y1="16" x2="12" y2="12" />
        <line x1="12" y1="8" x2="12.01" y2="8" />
      </>
    )
  },
  confirm: {
    bg: "#fffbeb",
    border: "#fde68a",
    color: "#d97706",
    path: (
      <>
        <path d="M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z" />
        <line x1="12" y1="9" x2="12" y2="13" />
        <line x1="12" y1="17" x2="12.01" y2="17" />
      </>
    )
  },
  prompt: {
    bg: "#eff6ff",
    border: "#bfdbfe",
    color: "#1d4ed8",
    path: (
      <>
        <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7" />
        <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z" />
      </>
    )
  },
  login: {
    bg: "#eff6ff",
    border: "#bfdbfe",
    color: "#1d4ed8",
    path: (
      <>
        <rect x="3" y="11" width="18" height="11" rx="2" ry="2" />
        <path d="M7 11V7a5 5 0 0 1 10 0v4" />
      </>
    )
  }
};

export default function PopupModal({ modal, onClose, onConfirm, onCancel, onLogin }) {
  const [inputValue, setInputValue] = useState("");

  useEffect(() => {
    if (modal?.type === "prompt") {
      setInputValue(modal.defaultValue || "");
    }
  }, [modal]);

  useEffect(() => {
    if (!modal) return undefined;
    const handleKeyDown = (e) => {
      if (e.key === "Escape") {
        onCancel();
      }
    };
    window.addEventListener("keydown", handleKeyDown);
    return () => window.removeEventListener("keydown", handleKeyDown);
  }, [modal, onCancel]);

  if (!modal) return null;

  const isDangerConfirm = modal.type === "confirm" && modal.danger;
  const iconStyle = isDangerConfirm
    ? ICON_CONFIG.error
    : ICON_CONFIG[modal.type] || ICON_CONFIG.info;

  const handleSubmit = (e) => {
    e.preventDefault();
    if (modal.type === "prompt") {
      onConfirm(inputValue);
    } else if (modal.type === "confirm") {
      onConfirm(true);
    } else if (modal.type === "login") {
      onLogin();
    } else {
      onClose();
    }
  };

  return (
    <div
      className="popup-overlay"
      role="dialog"
      aria-modal="true"
      onMouseDown={(e) => {
        if (e.target === e.currentTarget) {
          onCancel();
        }
      }}
    >
      <div className="popup-card">
        <button
          type="button"
          className="popup-close-x"
          aria-label="Đóng"
          onClick={onCancel}
        >
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
            <line x1="18" y1="6" x2="6" y2="18" />
            <line x1="6" y1="6" x2="18" y2="18" />
          </svg>
        </button>

        <div
          className="popup-icon-badge"
          style={{
            backgroundColor: iconStyle.bg,
            borderColor: iconStyle.border,
            color: iconStyle.color
          }}
        >
          <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
            {iconStyle.path}
          </svg>
        </div>

        <h3 className="popup-title">{modal.title}</h3>
        {modal.message && <p className="popup-message">{modal.message}</p>}

        <form onSubmit={handleSubmit}>
          {modal.type === "prompt" && (
            <div className="popup-input-wrap">
              <input
                type="text"
                autoFocus
                className="popup-input"
                placeholder={modal.placeholder || ""}
                value={inputValue}
                onChange={(e) => setInputValue(e.target.value)}
              />
            </div>
          )}

          <div className="popup-actions">
            {(modal.type === "confirm" || modal.type === "prompt" || modal.type === "login") && (
              <button
                type="button"
                className="popup-btn popup-btn-secondary"
                onClick={onCancel}
              >
                {modal.cancelText || "Đóng"}
              </button>
            )}

            {modal.type === "login" && (
              <button type="submit" className="popup-btn popup-btn-primary">
                Đăng nhập
              </button>
            )}

            {(modal.type === "confirm" || modal.type === "prompt") && (
              <button
                type="submit"
                className={`popup-btn ${isDangerConfirm ? "popup-btn-danger" : "popup-btn-primary"}`}
              >
                {modal.confirmText || "Xác nhận"}
              </button>
            )}

            {(modal.type === "error" || modal.type === "success" || modal.type === "info") && (
              <button
                type="submit"
                className="popup-btn popup-btn-primary"
                style={{ width: "100%" }}
              >
                Đóng
              </button>
            )}
          </div>
        </form>
      </div>
    </div>
  );
}
