import React, { useState, useCallback } from "react";
import { AuthProvider, useAuth } from "./context/AuthContext.jsx";
import { authApi } from "./api/authApi.js";
import { NotificationProvider, useNotification } from "./context/NotificationContext.jsx";
import { CartProvider } from "./context/CartContext.jsx";
import { ProductProvider } from "./context/ProductContext.jsx";
import Navbar from "./components/common/Navbar.jsx";
import CustomerBottomDock from "./components/common/CustomerBottomDock.jsx";
import HomePage from "./pages/HomePage.jsx";
import PackagesPage from "./pages/PackagesPage.jsx";
import ProductsPage from "./pages/ProductsPage.jsx";
import CartPage from "./pages/CartPage.jsx";
import OrderHistoryPage from "./pages/OrderHistoryPage.jsx";
import ProfilePage from "./pages/ProfilePage.jsx";
import LoginPage from "./pages/LoginPage.jsx";
import RegisterPage from "./pages/RegisterPage.jsx";
import AdminPage from "./pages/AdminPage.jsx";

const MainContent = ({ currentPage, navigateDirect }) => {
  const { isAuthenticated, user } = useAuth();
  const { showError, showLoginRequired } = useNotification();

  const handleNavigate = useCallback(
    (page) => {
      const current = authApi.getCurrentUser();
      const authed = Boolean(current?.userId);
      const canAdmin = Boolean(current?.role?.toUpperCase().includes("ADMIN"));

      if (page === "admin" && !canAdmin) {
        showError("Bạn cần tài khoản Quản trị viên (Admin) để truy cập.", "Không có quyền truy cập");
        navigateDirect("login");
        return;
      }

      if ((page === "cart" || page === "profile" || page === "orders") && !authed) {
        showLoginRequired("Bạn cần đăng nhập để tiếp tục.");
        return;
      }

      navigateDirect(page);
    },
    [navigateDirect, showError, showLoginRequired]
  );

  if (currentPage === "admin") {
    return <AdminPage onNavigate={handleNavigate} />;
  }

  const renderPage = () => {
    switch (currentPage) {
      case "packages":
        return <PackagesPage onNavigate={handleNavigate} />;
      case "products":
        return <ProductsPage onNavigate={handleNavigate} />;
      case "cart":
        return <CartPage onNavigate={handleNavigate} />;
      case "orders":
        return <OrderHistoryPage onNavigate={handleNavigate} />;
      case "profile":
        return <ProfilePage onNavigate={handleNavigate} />;
      case "login":
        return <LoginPage onNavigate={handleNavigate} />;
      case "register":
        return <RegisterPage onNavigate={handleNavigate} />;
      default:
        return <HomePage onNavigate={handleNavigate} />;
    }
  };

  return (
    <div className="app-container">
      {/* 1. Header Navbar cố định */}
      <Navbar currentTab={currentPage} onNavigate={handleNavigate} />

      {/* 2. Nội dung các trang */}
      <main
        className="content"
        style={
          currentPage === "login" || currentPage === "register"
            ? undefined
            : { paddingBottom: isAuthenticated && user ? "76px" : "24px" }
        }
      >
        {renderPage()}
      </main>

      {/* 3. Customer Bottom Dock bo tròn nổi phía dưới */}
      <CustomerBottomDock currentTab={currentPage} onNavigate={handleNavigate} />
    </div>
  );
};

const AppShell = () => {
  const [currentPage, setCurrentPage] = useState("home");

  const navigateDirect = useCallback((page) => {
    setCurrentPage(page);
    window.scrollTo({ top: 0, behavior: "smooth" });
  }, []);

  return (
    <NotificationProvider onNavigate={navigateDirect}>
      <ProductProvider>
        <CartProvider>
          <MainContent currentPage={currentPage} navigateDirect={navigateDirect} />
        </CartProvider>
      </ProductProvider>
    </NotificationProvider>
  );
};

export default function App() {
  return (
    <AuthProvider>
      <AppShell />
    </AuthProvider>
  );
}
