import React, { useState } from "react";
import { AuthProvider, useAuth } from "./context/AuthContext.jsx";
import { CartProvider } from "./context/CartContext.jsx";
import Navbar from "./components/common/Navbar.jsx";
import Footer from "./components/common/Footer.jsx";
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

const MainContent = () => {
  const [currentPage, setCurrentPage] = useState("home");
  const { isAdmin, isAuthenticated } = useAuth();

  const handleNavigate = (page) => {
    // Nếu chuyển sang admin mà chưa phải admin, điều hướng đăng nhập
    if (page === "admin" && !isAdmin) {
      alert("Bạn cần đăng nhập tài khoản Quản trị viên (Admin) để truy cập!");
      setCurrentPage("login");
      window.scrollTo({ top: 0, behavior: "smooth" });
      return;
    }

    // Nếu vào các trang yêu cầu đăng nhập
    if ((page === "profile" || page === "orders") && !isAuthenticated) {
      setCurrentPage("login");
      window.scrollTo({ top: 0, behavior: "smooth" });
      return;
    }

    setCurrentPage(page);
    window.scrollTo({ top: 0, behavior: "smooth" });
  };

  // Nếu ở chế độ Quản trị Admin: Render màn hình Admin chuyên dụng với Left Sidebar như DoAnCNPM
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
      <main className="content" style={{ paddingBottom: "70px" }}>
        {renderPage()}
      </main>

      {/* 3. Customer Bottom Dock bo tròn nổi phía dưới */}
      <CustomerBottomDock currentTab={currentPage} onNavigate={handleNavigate} />

      {/* 4. Footer chân trang */}
      <Footer />
    </div>
  );
};

export default function App() {
  return (
    <AuthProvider>
      <CartProvider>
        <MainContent />
      </CartProvider>
    </AuthProvider>
  );
}
