import React from "react";
import {
  IconHome,
  IconPackage,
  IconProduct,
  IconCart,
  IconOrders,
  IconUser,
  IconShield
} from "./Icons.jsx";
import { useAuth } from "../../context/AuthContext.jsx";
import { useCart } from "../../context/CartContext.jsx";
import { useNotification } from "../../context/NotificationContext.jsx";

export const CustomerBottomDock = ({ currentTab, onNavigate }) => {
  const { isAuthenticated, isAdmin, user } = useAuth();
  const { totalItemsCount } = useCart();
  const { showLoginRequired } = useNotification();

  if (!isAuthenticated || !user) {
    return null;
  }

  const handleProtectedNav = (target) => {
    if (!isAuthenticated || !user) {
      showLoginRequired("Bạn cần đăng nhập để tiếp tục.");
      return;
    }
    onNavigate(target);
  };

  return (
    <div className="customer-bottom-dock" role="navigation" aria-label="Thanh điều hướng người dùng">
      {/* 1. Trang chủ */}
      <button
        type="button"
        className={`tool-square-btn ${currentTab === "home" ? "active" : ""}`}
        onClick={() => onNavigate("home")}
        aria-label="Trang chủ"
        title="Trang chủ"
      >
        <IconHome size={20} />
        <span className="dock-tooltip dock-tooltip-top">Trang chủ</span>
      </button>

      {/* 2. Gói tập Gym */}
      <button
        type="button"
        className={`tool-square-btn ${currentTab === "packages" ? "active" : ""}`}
        onClick={() => onNavigate("packages")}
        aria-label="Gói tập"
        title="Gói tập"
      >
        <IconPackage size={20} />
        <span className="dock-tooltip dock-tooltip-top">Gói tập</span>
      </button>

      {/* 3. Cửa hàng sản phẩm */}
      <button
        type="button"
        className={`tool-square-btn ${currentTab === "products" ? "active" : ""}`}
        onClick={() => onNavigate("products")}
        aria-label="Cửa hàng"
        title="Cửa hàng"
      >
        <IconProduct size={20} />
        <span className="dock-tooltip dock-tooltip-top">Cửa hàng</span>
      </button>

      {/* 4. Giỏ hàng */}
      <button
        type="button"
        className={`tool-square-btn ${currentTab === "cart" ? "active" : ""}`}
        onClick={() => handleProtectedNav("cart")}
        aria-label="Giỏ hàng"
        title={`Giỏ hàng ${isAuthenticated && totalItemsCount > 0 ? `(${totalItemsCount})` : ""}`}
      >
        <IconCart size={20} />
        {isAuthenticated && totalItemsCount > 0 && (
          <span className="tool-badge">{totalItemsCount > 99 ? "99+" : totalItemsCount}</span>
        )}
        <span className="dock-tooltip dock-tooltip-top">
          Giỏ hàng {isAuthenticated && totalItemsCount > 0 ? `(${totalItemsCount})` : ""}
        </span>
      </button>

      {/* 5. Đơn hàng của tôi */}
      <button
        type="button"
        className={`tool-square-btn ${currentTab === "orders" ? "active" : ""}`}
        onClick={() => handleProtectedNav("orders")}
        aria-label="Đơn hàng"
        title="Đơn hàng"
      >
        <IconOrders size={20} />
        <span className="dock-tooltip dock-tooltip-top">Đơn hàng</span>
      </button>

      {/* 6. Hồ sơ cá nhân */}
      <button
        type="button"
        className={`tool-square-btn ${currentTab === "profile" ? "active" : ""}`}
        onClick={() => handleProtectedNav("profile")}
        aria-label="Tài khoản"
        title={isAuthenticated ? (user?.fullName || user?.username || "Hồ sơ") : "Tài khoản"}
      >
        <IconUser size={20} />
        <span className="dock-tooltip dock-tooltip-top">
          {isAuthenticated ? (user?.fullName || user?.username || "Hồ sơ") : "Tài khoản"}
        </span>
      </button>

      {/* 7. Nút Admin chuyển nhanh */}
      {isAdmin && (
        <button
          type="button"
          className={`tool-square-btn ${currentTab === "admin" ? "active" : ""}`}
          onClick={() => onNavigate("admin")}
          aria-label="Quản trị"
          title="Quản trị"
        >
          <IconShield size={20} color="#1d4ed8" />
          <span className="dock-tooltip dock-tooltip-top">Quản trị</span>
        </button>
      )}
    </div>
  );
};

export default CustomerBottomDock;

