import React from "react";
import {
  IconDashboard,
  IconProduct,
  IconPackage,
  IconPayment,
  IconPromotion,
  IconCustomers,
  IconAccounts,
  IconHome,
  IconLogout
} from "./Icons.jsx";
import { useAuth } from "../../context/AuthContext.jsx";

export const AdminLeftSidebar = ({ adminTab, onSelectTab, onNavigateToCustomer }) => {
  const { logout } = useAuth();

  return (
    <aside className="admin-left-sidebar" aria-label="Thanh quản trị hệ thống">
      <div
        className="admin-sidebar-logo"
        onClick={() => onSelectTab("dashboard")}
        title="WebGym Admin Control Center"
      >
        WG
      </div>

      <nav className="admin-sidebar-nav">
        {/* 1. Tổng quan Dashboard */}
        <button
          type="button"
          className={`tool-square-btn ${adminTab === "dashboard" ? "active" : ""}`}
          onClick={() => onSelectTab("dashboard")}
          aria-label="Tổng quan hệ thống"
          title="Tổng quan (Dashboard)"
        >
          <IconDashboard size={20} />
          <span className="dock-tooltip dock-tooltip-right">Tổng quan (Dashboard)</span>
        </button>

        {/* 2. Quản lý Sản phẩm */}
        <button
          type="button"
          className={`tool-square-btn ${adminTab === "products" ? "active" : ""}`}
          onClick={() => onSelectTab("products")}
          aria-label="Quản lý sản phẩm"
          title="Quản lý Sản phẩm"
        >
          <IconProduct size={20} />
          <span className="dock-tooltip dock-tooltip-right">Quản lý Sản phẩm</span>
        </button>

        {/* 3. Quản lý Gói tập */}
        <button
          type="button"
          className={`tool-square-btn ${adminTab === "packages" ? "active" : ""}`}
          onClick={() => onSelectTab("packages")}
          aria-label="Quản lý gói tập"
          title="Quản lý Gói tập"
        >
          <IconPackage size={20} />
          <span className="dock-tooltip dock-tooltip-right">Quản lý Gói tập</span>
        </button>

        {/* 4. Quản lý Thanh toán & Đơn hàng */}
        <button
          type="button"
          className={`tool-square-btn ${adminTab === "payments" ? "active" : ""}`}
          onClick={() => onSelectTab("payments")}
          aria-label="Quản lý thanh toán"
          title="Quản lý Thanh toán & Đơn hàng"
        >
          <IconPayment size={20} />
          <span className="dock-tooltip dock-tooltip-right">Quản lý Thanh toán & Đơn hàng</span>
        </button>

        {/* 5. Quản lý Khuyến mãi (Promotion) */}
        <button
          type="button"
          className={`tool-square-btn ${adminTab === "promotions" ? "active" : ""}`}
          onClick={() => onSelectTab("promotions")}
          aria-label="Quản lý khuyến mãi"
          title="Quản lý Khuyến mãi (Promotion)"
        >
          <IconPromotion size={20} />
          <span className="dock-tooltip dock-tooltip-right">Quản lý Khuyến mãi (Promotion)</span>
        </button>

        {/* 6. Quản lý Khách hàng */}
        <button
          type="button"
          className={`tool-square-btn ${adminTab === "customers" ? "active" : ""}`}
          onClick={() => onSelectTab("customers")}
          aria-label="Quản lý khách hàng"
          title="Quản lý Khách hàng (Hội viên)"
        >
          <IconCustomers size={20} />
          <span className="dock-tooltip dock-tooltip-right">Quản lý Khách hàng (Hội viên)</span>
        </button>

        {/* 7. Quản lý Tài khoản */}
        <button
          type="button"
          className={`tool-square-btn ${adminTab === "accounts" ? "active" : ""}`}
          onClick={() => onSelectTab("accounts")}
          aria-label="Quản lý tài khoản"
          title="Quản lý Tài khoản & Phân quyền"
        >
          <IconAccounts size={20} />
          <span className="dock-tooltip dock-tooltip-right">Quản lý Tài khoản & Phân quyền</span>
        </button>
      </nav>

      <div className="admin-sidebar-bottom">
        {/* Quay lại giao diện khách hàng */}
        <button
          type="button"
          className="tool-square-btn"
          onClick={onNavigateToCustomer}
          aria-label="Về trang người dùng"
          title="Về Trang Khách hàng"
        >
          <IconHome size={20} />
          <span className="dock-tooltip dock-tooltip-right">Về Trang Khách hàng</span>
        </button>

        {/* Đăng xuất */}
        <button
          type="button"
          className="tool-square-btn"
          onClick={() => {
            logout();
            onNavigateToCustomer();
          }}
          aria-label="Đăng xuất"
          title="Đăng xuất Quản trị"
        >
          <IconLogout size={20} color="#dc2626" />
          <span className="dock-tooltip dock-tooltip-right">Đăng xuất Quản trị</span>
        </button>
      </div>
    </aside>
  );
};

export default AdminLeftSidebar;

