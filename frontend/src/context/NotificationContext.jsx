import React, { createContext, useContext, useState, useRef, useCallback } from "react";
import PopupModal from "../components/common/PopupModal.jsx";

const NotificationContext = createContext(null);

export const NotificationProvider = ({ children, onNavigate }) => {
  const [modal, setModal] = useState(null);
  const resolverRef = useRef(null);

  const settle = useCallback((value) => {
    const resolver = resolverRef.current;
    resolverRef.current = null;
    setModal(null);
    if (resolver) {
      resolver(value);
    }
  }, []);

  const openModal = useCallback((config) => {
    if (resolverRef.current) {
      resolverRef.current(config.defaultCancelValue ?? null);
      resolverRef.current = null;
    }
    return new Promise((resolve) => {
      resolverRef.current = resolve;
      setModal(config);
    });
  }, []);

  const showError = useCallback(
    (message, title = "Có lỗi xảy ra") =>
      openModal({
        type: "error",
        title,
        message: message || "Đã xảy ra lỗi.",
        defaultCancelValue: undefined
      }),
    [openModal]
  );

  const showSuccess = useCallback(
    (message, title = "Thành công") =>
      openModal({
        type: "success",
        title,
        message: message || "Thao tác thành công.",
        defaultCancelValue: undefined
      }),
    [openModal]
  );

  const showInfo = useCallback(
    (message, title = "Thông báo") =>
      openModal({
        type: "info",
        title,
        message: message || "",
        defaultCancelValue: undefined
      }),
    [openModal]
  );

  const showConfirm = useCallback(
    (optionsOrMessage, maybeTitle) => {
      const opts =
        typeof optionsOrMessage === "string"
          ? { title: maybeTitle || "Xác nhận", message: optionsOrMessage }
          : optionsOrMessage || {};
      return openModal({
        type: "confirm",
        title: opts.title || "Xác nhận",
        message: opts.message || "",
        confirmText: opts.confirmText || "Xác nhận",
        cancelText: opts.cancelText || "Hủy",
        danger: Boolean(opts.danger),
        defaultCancelValue: false
      });
    },
    [openModal]
  );

  const showPrompt = useCallback(
    (options = {}) =>
      openModal({
        type: "prompt",
        title: options.title || "Nhập thông tin",
        message: options.message || "",
        defaultValue: options.defaultValue || "",
        placeholder: options.placeholder || "",
        confirmText: options.confirmText || "Xác nhận",
        cancelText: options.cancelText || "Hủy",
        defaultCancelValue: null
      }),
    [openModal]
  );

  const showLoginRequired = useCallback(
    (message = "Bạn cần đăng nhập để tiếp tục.") =>
      openModal({
        type: "login",
        title: "Yêu cầu đăng nhập",
        message,
        cancelText: "Đóng",
        defaultCancelValue: false
      }),
    [openModal]
  );

  const handleClose = useCallback(() => {
    settle(undefined);
  }, [settle]);

  const handleCancel = useCallback(() => {
    if (!modal) return;
    settle(modal.defaultCancelValue);
  }, [modal, settle]);

  const handleConfirm = useCallback(
    (val) => {
      settle(val);
    },
    [settle]
  );

  const handleLogin = useCallback(() => {
    settle(true);
    if (onNavigate) {
      onNavigate("login");
    }
  }, [onNavigate, settle]);

  const value = {
    showError,
    showSuccess,
    showInfo,
    showConfirm,
    showPrompt,
    showLoginRequired
  };

  return (
    <NotificationContext.Provider value={value}>
      {children}
      <PopupModal
        modal={modal}
        onClose={handleClose}
        onConfirm={handleConfirm}
        onCancel={handleCancel}
        onLogin={handleLogin}
      />
    </NotificationContext.Provider>
  );
};

export const useNotification = () => {
  const context = useContext(NotificationContext);
  if (!context) {
    throw new Error("useNotification must be used within a NotificationProvider");
  }
  return context;
};
