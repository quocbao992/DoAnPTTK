import React from "react";
import { useAuth } from "../../context/AuthContext.jsx";
import { useCart } from "../../context/CartContext.jsx";
import { IconShield, IconCart, IconUser } from "./Icons.jsx";

export const Navbar = ({ currentTab, onNavigate }) => {
  const { user, isAuthenticated, isAdmin, logout } = useAuth();
  const { totalItemsCount } = useCart();

  return (
    <nav className="navbar">
      <div className="container nav-inner">
        {/* Logo */}
        <div className="logo" onClick={() => onNavigate("home")}>
          WEBGYM
          <span className="logo-badge">FITNESS</span>
        </div>

        {/* Links */}
        <div className="nav-links">
          <button
            type="button"
            className={`nav-item ${currentTab === "home" ? "active" : ""}`}
            onClick={() => onNavigate("home")}
          >
            Trang chủ
          </button>
          <button
            type="button"
            className={`nav-item ${currentTab === "packages" ? "active" : ""}`}
            onClick={() => onNavigate("packages")}
          >
            Gói tập
          </button>
          <button
            type="button"
            className={`nav-item ${currentTab === "products" ? "active" : ""}`}
            onClick={() => onNavigate("products")}
          >
            Cửa hàng
          </button>
          {isAuthenticated && (
            <button
              type="button"
              className={`nav-item ${currentTab === "orders" ? "active" : ""}`}
              onClick={() => onNavigate("orders")}
            >
              Đơn hàng
            </button>
          )}
        </div>

        {/* Actions */}
        <div className="nav-actions">
          {/* Nút Admin nếu là quản trị viên */}
          {isAdmin && (
            <button
              type="button"
              className={`btn-admin-pill ${currentTab === "admin" ? "active" : ""}`}
              onClick={() => onNavigate("admin")}
              title="Vào Trang Quản Trị Hệ Thống"
            >
              <IconShield size={16} />
              <span>Quản trị Admin</span>
            </button>
          )}

          {/* Giỏ hàng */}
          <button
            type="button"
            className="cart-icon-btn"
            onClick={() => onNavigate("cart")}
            title="Xem giỏ hàng"
          >
            <IconCart size={18} />
            {totalItemsCount > 0 && <span className="cart-badge">{totalItemsCount}</span>}
          </button>

          {/* User / Login */}
          {isAuthenticated ? (
            <div style={{ display: "flex", alignItems: "center", gap: "8px" }}>
              <button
                type="button"
                className="user-badge-btn"
                onClick={() => onNavigate("profile")}
                title="Hồ sơ cá nhân"
              >
                <div className="user-avatar">
                  {(user?.name || user?.fullName || user?.username || "U").trim().charAt(0).toUpperCase()}
                </div>
                <span>{user?.name || user?.fullName || user?.username}</span>
              </button>

              <button
                type="button"
                className="btn-outline-action"
                style={{ padding: "6px 10px", fontSize: "13px" }}
                onClick={() => {
                  logout();
                  onNavigate("home");
                }}
                title="Đăng xuất"
              >
                Thoát
              </button>
            </div>
          ) : (
            <button
              type="button"
              className="btn-login"
              onClick={() => onNavigate("login")}
            >
              Đăng nhập
            </button>
          )}
        </div>
      </div>
    </nav>
  );
};

export default Navbar;

