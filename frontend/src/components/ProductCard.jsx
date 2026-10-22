import React from 'react';

export default function ProductCard({ product, onAddToCart }) {
  const stockInfo = product.getStockBadge();
  const outOfStock = product.isOutOfStock();

  return (
    <div className="product-card">
      <div className="product-image-wrap">
        <img src={product.imageUrl} alt={product.name} className="product-image" />
        <span className={`product-badge ${stockInfo.className}`}>
          {stockInfo.text}
        </span>
      </div>

      <div className="product-body">
        <h4 className="product-title">{product.name}</h4>
        <p className="product-desc">{product.description}</p>
        
        <div className="product-bottom">
          <div className="product-price">{product.formatPrice()}</div>
          <button
            type="button"
            className="btn-add-cart"
            disabled={outOfStock}
            onClick={() => onAddToCart && onAddToCart(product)}
          >
            {outOfStock ? 'Hết hàng' : 'Thêm giỏ'}
          </button>
        </div>
      </div>
    </div>
  );
}
