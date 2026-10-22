import React, { useState, useEffect } from 'react';
import { productApi } from '../api/productApi.js';
import ProductCard from '../components/ProductCard.jsx';

export default function ProductsPage({ onNavigate }) {
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [searchQuery, setSearchQuery] = useState('');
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

  const handleAddToCart = (product) => {
    alert(`Đã thêm "${product.name}" vào giỏ hàng!`);
  };

  const displayedProducts = products.filter(item => {
    if (onlyInStock && item.isOutOfStock()) {
      return false;
    }
    return true;
  });

  return (
    <div className="page products-page">
      <div className="page-header">
        <div>
          <h2>Thực Phẩm Bổ Sung & Phụ Kiện Gym</h2>
          <p className="subtitle">Sản phẩm chính hãng hỗ trợ dinh dưỡng và tối ưu hiệu suất tập luyện</p>
        </div>

        <form className="search-form" onSubmit={handleSearchSubmit}>
          <input
            type="text"
            className="search-input"
            placeholder="Tìm theo tên sản phẩm..."
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
          />
          <button type="submit" className="btn-search">Tìm kiếm</button>
        </form>
      </div>

      <div className="toolbar-row">
        <label className="checkbox-label">
          <input
            type="checkbox"
            checked={onlyInStock}
            onChange={(e) => setOnlyInStock(e.target.checked)}
          />
          <span>Chỉ hiện sản phẩm còn hàng</span>
        </label>
        <span className="count-label">Tìm thấy: {displayedProducts.length} sản phẩm</span>
      </div>

      {loading && (
        <div className="status-box loading-box">Đang tải sản phẩm từ máy chủ...</div>
      )}

      {error && (
        <div className="status-box error-box">
          <p>{error}</p>
          <button type="button" className="btn-retry" onClick={loadProducts}>Tải lại</button>
        </div>
      )}

      {!loading && !error && displayedProducts.length === 0 && (
        <div className="status-box empty-box">Không tìm thấy sản phẩm nào phù hợp.</div>
      )}

      {!loading && !error && (
        <div className="product-grid">
          {displayedProducts.map(product => (
            <ProductCard 
              key={product.id} 
              product={product} 
              onAddToCart={handleAddToCart} 
            />
          ))}
        </div>
      )}
    </div>
  );
}
