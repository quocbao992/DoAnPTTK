import React, { useState, useEffect } from "react";
import { packageApi } from "../api/packageApi.js";
import { productApi } from "../api/productApi.js";
import PackageCard from "../components/PackageCard.jsx";
import ProductCard from "../components/ProductCard.jsx";
import { IconPackage, IconProduct, IconShield, IconClock } from "../components/common/Icons.jsx";

export default function HomePage({ onNavigate }) {
  const [featuredPackages, setFeaturedPackages] = useState([]);
  const [featuredProducts, setFeaturedProducts] = useState([]);

  useEffect(() => {
    packageApi.getAllActive().then((data) => setFeaturedPackages(data.slice(0, 3))).catch(() => {});
    productApi.getAllActive().then((data) => setFeaturedProducts(data.slice(0, 4))).catch(() => {});
  }, []);

  return (
    <div className="page home-page">
      <div className="container">
        {/* Hero Banner */}
        <div className="hero">
          <h1>NÂNG TẦM THỂ CHẤT CÙNG WEBGYM</h1>
          <p>
            Hệ thống phòng tập hiện đại chuẩn quốc tế, không gian thoáng đãng, gói tập linh hoạt và thực phẩm bổ sung dinh dưỡng chính hãng 100%.
          </p>
          <div className="hero-actions">
            <button className="btn-primary" onClick={() => onNavigate("packages")}>
              Khám Phá Gói Tập
            </button>
            <button className="btn-outline" onClick={() => onNavigate("products")}>
              Cửa Hàng Thực Phẩm & Phụ Kiện
            </button>
          </div>
        </div>

        {/* Feature Icons */}
        <div style={{ display: "grid", gridTemplateColumns: "repeat(auto-fit, minmax(240px, 1fr))", gap: "20px", marginBottom: "48px" }}>
          <div className="admin-stat-card">
            <div className="stat-icon-box">
              <IconPackage size={24} />
            </div>
            <div>
              <div style={{ fontWeight: 600, color: "var(--color-text-main)" }}>Máy Móc Cao Cấp</div>
              <div style={{ fontSize: "13px", color: "var(--color-text-secondary)" }}>Trang thiết bị nhập khẩu chuẩn Olympic</div>
            </div>
          </div>

          <div className="admin-stat-card">
            <div className="stat-icon-box green">
              <IconClock size={24} />
            </div>
            <div>
              <div style={{ fontWeight: 600, color: "var(--color-text-main)" }}>Không Giới Hạn Giờ Tập</div>
              <div style={{ fontSize: "13px", color: "var(--color-text-secondary)" }}>Mở cửa từ 05:30 sáng đến 22:00 tối mỗi ngày</div>
            </div>
          </div>

          <div className="admin-stat-card">
            <div className="stat-icon-box purple">
              <IconProduct size={24} />
            </div>
            <div>
              <div style={{ fontWeight: 600, color: "var(--color-text-main)" }}>Dinh Dưỡng Chính Hãng</div>
              <div style={{ fontSize: "13px", color: "var(--color-text-secondary)" }}>Whey Protein, BCAA, Creatine nhập khẩu</div>
            </div>
          </div>

          <div className="admin-stat-card">
            <div className="stat-icon-box amber">
              <IconShield size={24} />
            </div>
            <div>
              <div style={{ fontWeight: 600, color: "var(--color-text-main)" }}>Huấn Luyện Viên 1-1</div>
              <div style={{ fontSize: "13px", color: "var(--color-text-secondary)" }}>Đội ngũ PT có chứng chỉ quốc tế kèm sát</div>
            </div>
          </div>
        </div>

        {/* Gói tập nổi bật */}
        <div style={{ marginBottom: "50px" }}>
          <div className="section-title-wrap">
            <h2>Gói Tập Thể Dục Thể Hình Nổi Bật</h2>
            <p>Lựa chọn gói tập phù hợp với mục tiêu tăng cơ, giảm mỡ hoặc rèn luyện sức bền</p>
          </div>

          <div className="package-grid">
            {featuredPackages.map((pkg) => (
              <PackageCard
                key={pkg.id}
                pkg={pkg}
                onSelect={() => onNavigate("cart")}
              />
            ))}
          </div>

          <div style={{ textAlign: "center", marginTop: "24px" }}>
            <button
              type="button"
              className="btn-outline-action"
              style={{ padding: "10px 24px", fontSize: "14px" }}
              onClick={() => onNavigate("packages")}
            >
              Xem Tất Cả Gói Tập →
            </button>
          </div>
        </div>

        {/* Sản phẩm bán chạy */}
        <div style={{ marginBottom: "50px" }}>
          <div className="section-title-wrap">
            <h2>Thực Phẩm Bổ Sung & Phụ Kiện Tập</h2>
            <p>Tối ưu hiệu suất tập luyện và phục hồi cơ bắp cùng các sản phẩm dinh dưỡng cao cấp</p>
          </div>

          <div className="product-grid">
            {featuredProducts.map((prod) => (
              <ProductCard
                key={prod.id}
                product={prod}
                onAddToCart={() => {}}
              />
            ))}
          </div>

          <div style={{ textAlign: "center", marginTop: "24px" }}>
            <button
              type="button"
              className="btn-outline-action"
              style={{ padding: "10px 24px", fontSize: "14px" }}
              onClick={() => onNavigate("products")}
            >
              Xem Cửa Hàng Đầy Đủ →
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}
