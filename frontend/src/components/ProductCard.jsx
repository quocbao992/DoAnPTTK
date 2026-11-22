import React from "react";
import { useCart } from "../context/CartContext.jsx";
import { useAuth } from "../context/AuthContext.jsx";
import { useNotification } from "../context/NotificationContext.jsx";

const DEFAULT_GYM_IMG = "https://images.unsplash.com/photo-1584308666744-24d5c474f2ae?auto=format&fit=crop&w=500";

export default function ProductCard({ product, onAddToCart, onStockLimit }) {
  const { addToCart, items } = useCart();
  const { user, isAuthenticated } = useAuth();
  const { showError, showSuccess, showLoginRequired } = useNotification();
  const stockQty = Number(product.stockQuantity) || 0;
  const isOutOfStock = stockQty <= 0;

  const cartItem = items.find((it) => it.id === product.id && !it.isPackage);
  const inCartQty = cartItem ? Number(cartItem.quantity) || 0 : 0;

  const formatPrice = (val) => {
    return new Intl.NumberFormat("vi-VN", { style: "currency", currency: "VND" }).format(val || 0);
  };

  const handleAdd = () => {
    if (!isAuthenticated || !user) {
      showLoginRequired("Bạn cần đăng nhập để tiếp tục.");
      return;
    }

    if (isOutOfStock) {
      const msg = `Sản phẩm "${product.name}" đã hết hàng (tối đa còn 0 sản phẩm).`;
      showError(msg, "Hết hàng");
      if (onStockLimit) onStockLimit(msg);
      return;
    }

    const res = addToCart(product, false, 1);
    if (!res.success) {
      if (res.requiresAuth) {
        showLoginRequired("Bạn cần đăng nhập để tiếp tục.");
        return;
      }
      showError(res.error, "Giới hạn tồn kho");
      if (onStockLimit) onStockLimit(res.error);
      return;
    }

    showSuccess(`Đã thêm "${product.name}" vào giỏ (${inCartQty + 1}/${stockQty}).`);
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
        <p className="product-desc">{product.description || "Sản phẩm chính hãng WebGym."}</p>

        <div className="product-meta">
          <span className="product-price">{formatPrice(product.price)}</span>
          <span className="product-stock">
            {isOutOfStock ? (
              <span className="badge badge-danger">Hết hàng</span>
            ) : (
              <span className="badge badge-success">Còn {stockQty}</span>
            )}
          </span>
        </div>

        <button
          type="button"
          className="btn-card-action"
          disabled={isOutOfStock}
          style={isOutOfStock ? { background: "#cbd5e1", cursor: "not-allowed" } : {}}
          onClick={handleAdd}
        >
          {isOutOfStock ? "Hết hàng" : "Thêm vào giỏ"}
        </button>
      </div>
    </div>
  );
}
