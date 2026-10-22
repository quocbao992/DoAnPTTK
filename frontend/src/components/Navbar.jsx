import React from 'react';

export default function Navbar({ currentPage, onNavigate }) {
  return (
    <header className="navbar">
      <div className="logo" onClick={() => onNavigate('home')}>WEBGYM</div>
      <nav className="nav-links">
        <button className={currentPage === 'home' ? 'active' : ''} onClick={() => onNavigate('home')}>Trang Chủ</button>
        <button className={currentPage === 'packages' ? 'active' : ''} onClick={() => onNavigate('packages')}>Gói Tập</button>
        <button className={currentPage === 'products' ? 'active' : ''} onClick={() => onNavigate('products')}>Sản Phẩm</button>
        <button className={currentPage === 'cart' ? 'active' : ''} onClick={() => onNavigate('cart')}>Giỏ Hàng</button>
        <button className={currentPage === 'admin' ? 'active' : ''} onClick={() => onNavigate('admin')}>Quản Trị</button>
      </nav>
      <div className="auth-buttons">
        <button className="btn-outline" onClick={() => onNavigate('login')}>Đăng Nhập</button>
        <button className="btn-primary" onClick={() => onNavigate('register')}>Đăng Ký</button>
      </div>
    </header>
  );
}
