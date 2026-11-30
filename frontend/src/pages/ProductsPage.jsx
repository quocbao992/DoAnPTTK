import React, { useState, useEffect, useRef } from "react";
import { useProducts } from "../context/ProductContext.jsx";
import { normalizeVietnamese } from "../utils/textNormalize.js";
import ProductCard from "../components/ProductCard.jsx";
import { IconSearch, IconRefresh, IconX } from "../components/common/Icons.jsx";

export default function ProductsPage({ onNavigate }) {
  const { products, loading, error, refreshProducts } = useProducts();
  const [searchQuery, setSearchQuery] = useState("");
  const [onlyInStock, setOnlyInStock] = useState(false);
  const [showSuggestions, setShowSuggestions] = useState(false);
  const searchBoxRef = useRef(null);

  useEffect(() => {
    refreshProducts();
  }, [refreshProducts]);

  useEffect(() => {
    const handleClickOutside = (e) => {
      if (searchBoxRef.current && !searchBoxRef.current.contains(e.target)) {
        setShowSuggestions(false);
      }
    };
    document.addEventListener("mousedown", handleClickOutside);
    return () => document.removeEventListener("mousedown", handleClickOutside);
  }, []);

  const normalizedQuery = normalizeVietnamese(searchQuery);

  const matchingSuggestions = normalizedQuery
    ? products
        .filter((item) => normalizeVietnamese(item.name).includes(normalizedQuery))
        .slice(0, 6)
    : [];

  const displayedProducts = products.filter((item) => {
    if (onlyInStock && Number(item.stockQuantity) <= 0) {
      return false;
    }
    if (normalizedQuery) {
      return normalizeVietnamese(item.name).includes(normalizedQuery);
    }
    return true;
  });

  const handleSearchChange = (e) => {
    const val = e.target.value;
    setSearchQuery(val);
    setShowSuggestions(val.trim().length > 0);
  };

  const handleSelectSuggestion = (prod) => {
    setSearchQuery(prod.name);
    setShowSuggestions(false);
  };

  const handleSearchSubmit = (e) => {
    e.preventDefault();
    setShowSuggestions(false);
  };

  const formatPrice = (val) => {
    return new Intl.NumberFormat("vi-VN", { style: "currency", currency: "VND" }).format(val || 0);
  };

  return (
    <div className="page products-page">
      <div className="container">
        <div className="page-header">
          <div>
            <h2>Cửa Hàng Sản Phẩm</h2>
            <p className="subtitle">Thực phẩm bổ sung & phụ kiện tập luyện</p>
          </div>

          <form onSubmit={handleSearchSubmit} style={{ display: "flex", gap: "8px", alignItems: "flex-start" }}>
            <div className="search-autocomplete-wrap" ref={searchBoxRef}>
              <div className="search-input-box">
                <span className="search-icon-pos">
                  <IconSearch size={16} />
                </span>
                <input
                  type="text"
                  placeholder="Tìm sản phẩm..."
                  value={searchQuery}
                  onFocus={() => {
                    if (searchQuery.trim().length > 0) setShowSuggestions(true);
                  }}
                  onChange={handleSearchChange}
                  style={{ paddingRight: searchQuery ? "30px" : "12px", width: "280px" }}
                />
                {searchQuery && (
                  <button
                    type="button"
                    aria-label="Xóa từ khóa tìm kiếm"
                    className="search-clear-btn"
                    onClick={() => {
                      setSearchQuery("");
                      setShowSuggestions(false);
                    }}
                  >
                    <IconX size={14} />
                  </button>
                )}
              </div>

              {showSuggestions && searchQuery.trim().length > 0 && (
                <div className="search-suggestions-dropdown" role="listbox">
                  {matchingSuggestions.length > 0 ? (
                    matchingSuggestions.map((item) => (
                      <button
                        key={item.id}
                        type="button"
                        className="search-suggestion-item"
                        onClick={() => handleSelectSuggestion(item)}
                      >
                        <span className="suggestion-name">{item.name}</span>
                        <span className="suggestion-meta">
                          <span>{formatPrice(item.price)}</span>
                          <span className={Number(item.stockQuantity) > 0 ? "suggestion-stock-ok" : "suggestion-stock-out"}>
                            {Number(item.stockQuantity) > 0 ? `Còn ${item.stockQuantity}` : "Hết hàng"}
                          </span>
                        </span>
                      </button>
                    ))
                  ) : (
                    <div className="search-suggestion-empty">
                      Không có gợi ý cho "{searchQuery}"
                    </div>
                  )}
                </div>
              )}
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
            <span>Chỉ hiện còn hàng</span>
          </label>
          <span style={{ fontSize: "13px", color: "var(--color-text-muted)" }}>
            {displayedProducts.length} sản phẩm
          </span>
        </div>

        {loading && products.length === 0 && (
          <div className="status-box loading-box">Đang tải sản phẩm...</div>
        )}

        {error && (
          <div className="status-box error-box">
            <p>{error}</p>
            <button type="button" className="btn-outline-action" style={{ marginTop: "10px" }} onClick={refreshProducts}>
              <IconRefresh size={16} /> Tải lại
            </button>
          </div>
        )}

        {!loading && !error && displayedProducts.length === 0 && (
          <div className="status-box empty-box">Không tìm thấy sản phẩm phù hợp.</div>
        )}

        {!error && displayedProducts.length > 0 && (
          <div className="product-grid">
            {displayedProducts.map((prod) => (
              <ProductCard
                key={prod.id}
                product={prod}
              />
            ))}
          </div>
        )}
      </div>
    </div>
  );
}
