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

export const CustomerBottomDock = ({ currentTab, onNavigate }) => {
  const { isAuthenticated, isAdmin, user } = useAuth();
  const { totalItemsCount } = useCart();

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
        aria-label="Gói tập Gym"
        title="Gói tập Gym"
      >
        <IconPackage size={20} />
        <span className="dock-tooltip dock-tooltip-top">Gói tập Gym</span>
      </button>

      {/* 3. Cửa hàng sản phẩm */}
      <button
        type="button"
        className={`tool-square-btn ${currentTab === "products" ? "active" : ""}`}
        onClick={() => onNavigate("products")}
        aria-label="Cửa hàng phụ kiện & Whey"
        title="Cửa hàng"
      >
        <IconProduct size={20} />
        <span className="dock-tooltip dock-tooltip-top">Cửa hàng</span>
      </button>

      {/* 4. Giỏ hàng */}
      <button
        type="button"
        className={`tool-square-btn ${currentTab === "cart" ? "active" : ""}`}
        onClick={() => onNavigate("cart")}
        aria-label="Giỏ hàng"
        title={`Giỏ hàng ${totalItemsCount > 0 ? `(${totalItemsCount})` : ""}`}
      >
        <IconCart size={20} />
        {totalItemsCount > 0 && (
          <span className="tool-badge">{totalItemsCount > 99 ? "99+" : totalItemsCount}</span>
        )}
        <span className="dock-tooltip dock-tooltip-top">
          Giỏ hàng {totalItemsCount > 0 ? `(${totalItemsCount})` : ""}
        </span>
      </button>

      {/* 5. Đơn hàng của tôi */}
      <button
        type="button"
        className={`tool-square-btn ${currentTab === "orders" ? "active" : ""}`}
        onClick={() => onNavigate(isAuthenticated ? "orders" : "login")}
        aria-label="Lịch sử đơn hàng"
        title={isAuthenticated ? "Đơn hàng của tôi" : "Đăng nhập xem đơn"}
      >
        <IconOrders size={20} />
        <span className="dock-tooltip dock-tooltip-top">
          {isAuthenticated ? "Đơn hàng của tôi" : "Đăng nhập xem đơn"}
        </span>
      </button>

      {/* 6. Hồ sơ cá nhân */}
      <button
        type="button"
        className={`tool-square-btn ${currentTab === "profile" ? "active" : ""}`}
        onClick={() => onNavigate(isAuthenticated ? "profile" : "login")}
        aria-label="Tài khoản"
        title={isAuthenticated ? (user?.fullName || user?.username || "Hồ sơ") : "Đăng nhập"}
      >
        <IconUser size={20} />
        <span className="dock-tooltip dock-tooltip-top">
          {isAuthenticated ? (user?.fullName || user?.username || "Hồ sơ") : "Đăng nhập"}
        </span>
      </button>

      {/* 7. Nút Admin chuyển nhanh */}
      {isAdmin && (
        <button
          type="button"
          className={`tool-square-btn ${currentTab === "admin" ? "active" : ""}`}
          onClick={() => onNavigate("admin")}
          aria-label="Bảng Quản trị Admin"
          title="Bảng Quản trị Admin"
        >
          <IconShield size={20} color="#1d4ed8" />
          <span className="dock-tooltip dock-tooltip-top">Bảng Quản trị Admin</span>
        </button>
      )}
    </div>
  );
};

export default CustomerBottomDock;

