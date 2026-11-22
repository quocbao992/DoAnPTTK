import React, { useState, useEffect } from "react";
import { packageApi } from "../api/packageApi.js";
import { useProducts } from "../context/ProductContext.jsx";
import PackageCard from "../components/PackageCard.jsx";
import ProductCard from "../components/ProductCard.jsx";
import { IconPackage, IconProduct, IconShield, IconClock } from "../components/common/Icons.jsx";

export default function HomePage({ onNavigate }) {
  const [featuredPackages, setFeaturedPackages] = useState([]);
  const { products, refreshProducts } = useProducts();

  useEffect(() => {
    packageApi.getAllActive().then((data) => setFeaturedPackages(data.slice(0, 3))).catch(() => {});
    refreshProducts();
  }, [refreshProducts]);

  const featuredProducts = products.slice(0, 4);

  return (
    <div className="page home-page">
      <div className="container">
        <div className="hero">
          <h1>NÂNG TẦM THỂ CHẤT CÙNG WEBGYM</h1>
          <p>
            Phòng tập hiện đại, gói tập linh hoạt và dinh dưỡng chính hãng.
          </p>
          <div className="hero-actions">
            <button className="btn-primary" onClick={() => onNavigate("packages")}>
              Xem Gói Tập
            </button>
            <button className="btn-outline" onClick={() => onNavigate("products")}>
              Cửa Hàng
            </button>
          </div>
        </div>

        <div style={{ display: "grid", gridTemplateColumns: "repeat(auto-fit, minmax(240px, 1fr))", gap: "20px", marginBottom: "48px" }}>
          <div className="admin-stat-card">
            <div className="stat-icon-box">
              <IconPackage size={24} />
            </div>
            <div>
              <div style={{ fontWeight: 600, color: "var(--color-text-main)" }}>Máy Móc Cao Cấp</div>
              <div style={{ fontSize: "13px", color: "var(--color-text-secondary)" }}>Thiết bị chuẩn Olympic</div>
            </div>
          </div>

          <div className="admin-stat-card">
            <div className="stat-icon-box green">
              <IconClock size={24} />
            </div>
            <div>
              <div style={{ fontWeight: 600, color: "var(--color-text-main)" }}>Giờ Tập Linh Hoạt</div>
              <div style={{ fontSize: "13px", color: "var(--color-text-secondary)" }}>Mở cửa 05:30 - 22:00</div>
            </div>
          </div>

          <div className="admin-stat-card">
            <div className="stat-icon-box purple">
              <IconProduct size={24} />
            </div>
            <div>
              <div style={{ fontWeight: 600, color: "var(--color-text-main)" }}>Dinh Dưỡng Chính Hãng</div>
              <div style={{ fontSize: "13px", color: "var(--color-text-secondary)" }}>Whey, BCAA, Creatine</div>
            </div>
          </div>

          <div className="admin-stat-card">
            <div className="stat-icon-box amber">
              <IconShield size={24} />
            </div>
            <div>
              <div style={{ fontWeight: 600, color: "var(--color-text-main)" }}>Huấn Luyện Viên 1-1</div>
              <div style={{ fontSize: "13px", color: "var(--color-text-secondary)" }}>PT chứng chỉ quốc tế</div>
            </div>
          </div>
        </div>

        <div style={{ marginBottom: "50px" }}>
          <div className="section-title-wrap">
            <h2>Gói Tập Nổi Bật</h2>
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

        <div style={{ marginBottom: "50px" }}>
          <div className="section-title-wrap">
            <h2>Sản Phẩm Nổi Bật</h2>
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
              Xem Cửa Hàng →
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}
