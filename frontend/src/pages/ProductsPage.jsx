import React, { useState, useEffect } from "react";
import { productApi } from "../api/productApi.js";
import ProductCard from "../components/ProductCard.jsx";
import { IconSearch, IconRefresh } from "../components/common/Icons.jsx";

export default function ProductsPage({ onNavigate }) {
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [searchQuery, setSearchQuery] = useState("");
  const [onlyInStock, setOnlyInStock] = useState(false);

  useEffect(() => {
    loadProducts();
  }, []);

  const loadProducts = async () => {
    try {
      setLoading(true);
      setError(null);
      const data = await productApi.getAllActive();
      setProducts(data);
    } catch (err) {
      setError(err.message || "Không thể tải danh sách sản phẩm");
    } finally {
      setLoading(false);
    }
  };

  const handleSearchSubmit = async (e) => {
    e.preventDefault();
    try {
      setLoading(true);
      setError(null);
      const data = await productApi.searchByName(searchQuery);
      setProducts(data);
    } catch (err) {
      setError(err.message || "Lỗi khi tìm kiếm sản phẩm");
    } finally {
      setLoading(false);
    }
  };

  const displayedProducts = products.filter((item) => {
    if (onlyInStock && Number(item.stockQuantity) <= 0) {
      return false;
    }
    return true;
  });

  return (
    <div className="page products-page">
      <div className="container">
        <div className="page-header">
          <div>
            <h2>Thực Phẩm Bổ Sung & Phụ Kiện Thể Hình</h2>
            <p className="subtitle">Sản phẩm chính hãng hỗ trợ dinh dưỡng tối ưu và tăng cường hiệu suất tập luyện</p>
          </div>

          <form onSubmit={handleSearchSubmit} style={{ display: "flex", gap: "8px" }}>
            <div className="search-input-box">
              <span className="search-icon-pos">
                <IconSearch size={16} />
              </span>
              <input
                type="text"
                placeholder="Tìm sản phẩm theo tên..."
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
              />
            </div>
            <button type="submit" className="btn-admin-action" style={{ padding: "8px 14px" }}>
              Tìm kiếm
            </button>
          </form>
        </div>

        <div style={{ display: "flex", alignItems: "center", justifyContent: "space-between", marginBottom: "20px" }}>
          <label style={{ display: "flex", alignItems: "center", gap: "8px", cursor: "pointer", fontSize: "14px", color: "var(--color-text-secondary)" }}>
            <input
              type="checkbox"
              checked={onlyInStock}
              onChange={(e) => setOnlyInStock(e.target.checked)}
            />
            <span>Chỉ hiển thị sản phẩm còn hàng trong kho</span>
          </label>
          <span style={{ fontSize: "13px", color: "var(--color-text-muted)" }}>
            Tìm thấy: {displayedProducts.length} sản phẩm
          </span>
        </div>

        {loading && (
          <div className="status-box loading-box">Đang tải sản phẩm từ máy chủ...</div>
        )}

        {error && (
          <div className="status-box error-box">
            <p>{error}</p>
            <button type="button" className="btn-outline-action" style={{ marginTop: "10px" }} onClick={loadProducts}>
              <IconRefresh size={16} /> Tải lại
            </button>
          </div>
        )}

        {!loading && !error && displayedProducts.length === 0 && (
          <div className="status-box empty-box">Không tìm thấy sản phẩm nào phù hợp.</div>
        )}

        {!loading && !error && (
          <div className="product-grid">
            {displayedProducts.map((prod) => (
              <ProductCard
                key={prod.id}
                product={prod}
                onAddToCart={() => {}}
              />
            ))}
          </div>
        )}
      </div>
    </div>
  );
}
