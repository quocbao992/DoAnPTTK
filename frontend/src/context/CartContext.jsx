import React, { createContext, useContext, useState, useEffect } from "react";
import { promotionApi } from "../api/promotionApi.js";
import { cartApi } from "../api/cartApi.js";

const CartContext = createContext(null);
const CART_STORAGE_KEY = "webgym_cart_items";

export const CartProvider = ({ children }) => {
  const [items, setItems] = useState(() => {
    try {
      const saved = localStorage.getItem(CART_STORAGE_KEY);
      return saved ? JSON.parse(saved) : [];
    } catch {
      return [];
    }
  });

  const [appliedPromotion, setAppliedPromotion] = useState(null);
  const [voucherError, setVoucherError] = useState("");

  useEffect(() => {
    try {
      localStorage.setItem(CART_STORAGE_KEY, JSON.stringify(items));
    } catch (err) {
      console.error("Lỗi lưu giỏ hàng:", err);
    }
  }, [items]);

  const addToCart = (productOrPackage, isPackage = false, quantity = 1) => {
    setItems(prevItems => {
      const existingIndex = prevItems.findIndex(
        item => item.id === productOrPackage.id && item.isPackage === isPackage
      );

      if (existingIndex > -1) {
        // Gói tập thường chỉ mua 1 lần mỗi đơn, hoặc nếu sản phẩm thì tăng số lượng
        if (isPackage) {
          return prevItems;
        }
        const updated = [...prevItems];
        updated[existingIndex].quantity += quantity;
        return updated;
      }

      const newItem = {
        id: productOrPackage.id,
        name: productOrPackage.name,
        price: Number(productOrPackage.price) || 0,
        imageUrl: productOrPackage.imageUrl || "",
        description: productOrPackage.description || "",
        durationInDays: productOrPackage.durationInDays || null,
        isPackage,
        quantity: isPackage ? 1 : quantity
      };

      return [...prevItems, newItem];
    });

    // Thử gọi backend sync nếu có
    try {
      cartApi.addItem({
        id: productOrPackage.id,
        quantity: isPackage ? 1 : quantity,
        isPackage
      }).catch(() => {});
    } catch {}
  };

  const updateQuantity = (itemId, isPackage, newQty) => {
    if (newQty <= 0) {
      removeFromCart(itemId, isPackage);
      return;
    }
    setItems(prev =>
      prev.map(item => {
        if (item.id === itemId && item.isPackage === isPackage) {
          return { ...item, quantity: isPackage ? 1 : newQty };
        }
        return item;
      })
    );
  };

  const removeFromCart = (itemId, isPackage) => {
    setItems(prev => prev.filter(item => !(item.id === itemId && item.isPackage === isPackage)));
    try {
      cartApi.removeItem(itemId, isPackage).catch(() => {});
    } catch {}
  };

  const clearCart = () => {
    setItems([]);
    setAppliedPromotion(null);
    setVoucherError("");
    try {
      cartApi.clear().catch(() => {});
    } catch {}
  };

  // Tính tiền
  const subtotal = items.reduce((sum, item) => sum + item.price * item.quantity, 0);
  const totalItemsCount = items.reduce((sum, item) => sum + item.quantity, 0);

  // Tính giảm giá theo voucher đã áp dụng
  let discountAmount = 0;
  if (appliedPromotion && appliedPromotion.valid) {
    const res = promotionApi.validateCode(appliedPromotion.promo.code, subtotal);
    if (res.valid) {
      discountAmount = res.discountAmount;
    } else {
      setAppliedPromotion(null);
      setVoucherError(res.message);
    }
  }

  const finalTotal = Math.max(0, subtotal - discountAmount);

  const applyVoucher = (code) => {
    setVoucherError("");
    const res = promotionApi.validateCode(code, subtotal);
    if (res.valid) {
      setAppliedPromotion(res);
      return { success: true, message: res.message };
    } else {
      setVoucherError(res.message);
      return { success: false, message: res.message };
    }
  };

  const removeVoucher = () => {
    setAppliedPromotion(null);
    setVoucherError("");
  };

  const value = {
    items,
    addToCart,
    updateQuantity,
    removeFromCart,
    clearCart,
    subtotal,
    discountAmount,
    finalTotal,
    totalItemsCount,
    appliedPromotion,
    applyVoucher,
    removeVoucher,
    voucherError
  };

  return <CartContext.Provider value={value}>{children}</CartContext.Provider>;
};

export const useCart = () => {
  const context = useContext(CartContext);
  if (!context) {
    throw new Error("useCart must be used within a CartProvider");
  }
  return context;
};

