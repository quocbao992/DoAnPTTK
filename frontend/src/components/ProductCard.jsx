import React from 'react';
import { useCart } from '../context/CartContext.jsx';
import { IconCart } from './common/Icons.jsx';

const DEFAULT_GYM_IMG = "https://images.unsplash.com/photo-1584308666744-24d5c474f2ae?auto=format&fit=crop&w=500";

export default function ProductCard({ product, onAddToCart }) {
  const { addToCart } = useCart();
  const isOutOfStock = Number(product.stockQuantity) <= 0;

  const formatPrice = (val) => {
    return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val || 0);
  };

  const handleAdd = () => {
    if (isOutOfStock) return;
    addToCart(product, false, 1);
    if (onAddToCart) {
      onAddToCart(product);
    }
  };

  return (
    <div className="product-card">
      <img
        src={product.imageUrl || DEFAULT_GYM_IMG}
        alt={product.name}
        className="product-thumb"
        onError={(e) => {
          e.target.onerror = null;
          e.target.src = DEFAULT_GYM_IMG;
        }}
      />

      <div className="product-body">
        <h4 className="product-title">{product.name}</h4>
        <p className="product-desc">{product.description || 'Sản phẩm bổ sung dinh dưỡng và phụ kiện tập gym chính hãng.'}</p>

        <div className="product-meta">
          <span className="product-price">{formatPrice(product.price)}</span>
          <span className="product-stock">
            {isOutOfStock ? (
              <span className="badge badge-danger">Hết hàng</span>
            ) : (
              <span className="badge badge-success">Còn {product.stockQuantity}</span>
            )}
          </span>
        </div>

        <button
          type="button"
          className="btn-card-action"
          disabled={isOutOfStock}
          style={isOutOfStock ? { background: '#cbd5e1', cursor: 'not-allowed' } : {}}
          onClick={handleAdd}
        >
          {isOutOfStock ? 'Tạm Hết Hàng' : 'Thêm Vào Giỏ Hàng'}
        </button>
      </div>
    </div>
  );
}
