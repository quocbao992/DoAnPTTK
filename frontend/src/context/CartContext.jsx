import React, { createContext, useContext, useState, useEffect, useCallback } from "react";
import { promotionApi } from "../api/promotionApi.js";
import { useAuth } from "./AuthContext.jsx";

const CartContext = createContext(null);
const CART_STORAGE_KEY = "webgym_cart_items";

const readStoredCart = (key) => {
  if (!key) return [];
  try {
    const saved = localStorage.getItem(key);
    const parsed = saved ? JSON.parse(saved) : [];
    return Array.isArray(parsed) ? parsed : [];
  } catch {
    return [];
  }
};

export const CartProvider = ({ children }) => {
  const { user, isAuthenticated } = useAuth();
  const storageKey = isAuthenticated && user?.userId ? `${CART_STORAGE_KEY}_${user.userId}` : null;

  const [items, setItems] = useState(() => readStoredCart(storageKey));
  const [cartOwnerKey, setCartOwnerKey] = useState(storageKey);

  const [appliedPromotion, setAppliedPromotion] = useState(null);
  const [voucherError, setVoucherError] = useState("");
  const [stockError, setStockError] = useState("");

  useEffect(() => {
    if (!storageKey) {
      try {
        localStorage.removeItem(CART_STORAGE_KEY);
      } catch {}
      setItems([]);
      setAppliedPromotion(null);
      setVoucherError("");
      setStockError("");
      setCartOwnerKey(null);
      return;
    }

    setItems(readStoredCart(storageKey));
    setAppliedPromotion(null);
    setVoucherError("");
    setStockError("");
    setCartOwnerKey(storageKey);
  }, [storageKey]);

  useEffect(() => {
    if (!storageKey || cartOwnerKey !== storageKey) return;
    try {
      localStorage.setItem(storageKey, JSON.stringify(items));
    } catch (err) {
      console.error("Lỗi lưu giỏ hàng:", err);
    }
  }, [items, storageKey, cartOwnerKey]);

  const syncProductStocks = useCallback((latestProducts) => {
    if (!Array.isArray(latestProducts) || latestProducts.length === 0) return;
    setItems((prevItems) => {
      let changed = false;
      const next = prevItems.map((item) => {
        if (item.isPackage) return item;
        const matched = latestProducts.find((p) => p && p.id === item.id);
        if (matched && matched.stockQuantity !== undefined && matched.stockQuantity !== null) {
          const latestStock = Number(matched.stockQuantity);
          if (item.stockQuantity !== latestStock || item.price !== Number(matched.price)) {
            changed = true;
            return {
              ...item,
              stockQuantity: latestStock,
              price: Number(matched.price) || item.price
            };
          }
        }
        return item;
      });
      return changed ? next : prevItems;
    });
  }, []);

  const addToCart = (productOrPackage, isPackage = false, quantity = 1) => {
    setStockError("");

    if (!isAuthenticated || !user) {
      return { success: false, requiresAuth: true, error: "Bạn cần đăng nhập để tiếp tục." };
    }

    const existing = items.find(
      (item) => item.id === productOrPackage.id && item.isPackage === isPackage
    );

    if (!isPackage) {
      const rawStock =
        productOrPackage.stockQuantity !== undefined && productOrPackage.stockQuantity !== null
          ? Number(productOrPackage.stockQuantity)
          : existing?.stockQuantity !== undefined && existing?.stockQuantity !== null
          ? Number(existing.stockQuantity)
          : null;

      const currentQty = existing ? Number(existing.quantity) || 0 : 0;
      const addQty = Math.max(1, Number(quantity) || 1);
      const nextQty = currentQty + addQty;

      if (rawStock !== null && !Number.isNaN(rawStock)) {
        if (rawStock <= 0) {
          const msg = `Sản phẩm "${productOrPackage.name}" đã hết hàng (tối đa còn 0 sản phẩm).`;
          setStockError(msg);
          return { success: false, error: msg, availableStock: 0 };
        }
        if (nextQty > rawStock) {
          const msg = `Không thể thêm vượt quá tồn kho! "${productOrPackage.name}" tối đa còn ${rawStock} sản phẩm.`;
          setStockError(msg);
          return { success: false, error: msg, availableStock: rawStock };
        }
      }
    }

    setItems((prevItems) => {
      const existingIndex = prevItems.findIndex(
        (item) => item.id === productOrPackage.id && item.isPackage === isPackage
      );

      if (existingIndex > -1) {
        if (isPackage) {
          return prevItems;
        }
        const updated = [...prevItems];
        const prevItem = updated[existingIndex];
        const stockLimit =
          productOrPackage.stockQuantity !== undefined && productOrPackage.stockQuantity !== null
            ? Number(productOrPackage.stockQuantity)
            : prevItem.stockQuantity;
        updated[existingIndex] = {
          ...prevItem,
          stockQuantity: stockLimit,
          quantity: prevItem.quantity + Math.max(1, Number(quantity) || 1)
        };
        return updated;
      }

      const newItem = {
        id: productOrPackage.id,
        name: productOrPackage.name,
        price: Number(productOrPackage.price) || 0,
        imageUrl: productOrPackage.imageUrl || "",
        description: productOrPackage.description || "",
        durationInDays: productOrPackage.durationInDays || null,
        stockQuantity:
          !isPackage && productOrPackage.stockQuantity !== undefined && productOrPackage.stockQuantity !== null
            ? Number(productOrPackage.stockQuantity)
            : null,
        isPackage,
        quantity: isPackage ? 1 : Math.max(1, Number(quantity) || 1)
      };

      return [...prevItems, newItem];
    });

    return { success: true };
  };

  const updateQuantity = (itemId, isPackage, newQty, maxStockOverride = null) => {
    setStockError("");

    if (!isAuthenticated || !user) {
      return { success: false, requiresAuth: true, error: "Bạn cần đăng nhập để tiếp tục." };
    }

    if (newQty <= 0) {
      removeFromCart(itemId, isPackage);
      return { success: true };
    }

    if (!isPackage) {
      const targetItem = items.find((item) => item.id === itemId && !item.isPackage);
      const rawLimit =
        maxStockOverride !== null && maxStockOverride !== undefined
          ? Number(maxStockOverride)
          : targetItem?.stockQuantity !== null && targetItem?.stockQuantity !== undefined
          ? Number(targetItem.stockQuantity)
          : null;

      if (rawLimit !== null && !Number.isNaN(rawLimit) && newQty > rawLimit) {
        const msg = `Không thể tăng số lượng! "${targetItem?.name || "Sản phẩm"}" tối đa còn ${rawLimit} sản phẩm.`;
        setStockError(msg);
        return { success: false, error: msg, availableStock: rawLimit };
      }
    }

    setItems((prev) =>
      prev.map((item) => {
        if (item.id === itemId && item.isPackage === isPackage) {
          return { ...item, quantity: isPackage ? 1 : newQty };
        }
        return item;
      })
    );

    return { success: true };
  };

  const removeFromCart = (itemId, isPackage) => {
    setStockError("");
    setItems((prev) => prev.filter((item) => !(item.id === itemId && item.isPackage === isPackage)));
  };

  const clearCart = () => {
    setItems([]);
    setAppliedPromotion(null);
    setVoucherError("");
    setStockError("");
  };

  const safeItems = isAuthenticated ? items : [];

  // Tính tiền
  const subtotal = safeItems.reduce((sum, item) => sum + item.price * item.quantity, 0);
  const totalItemsCount = safeItems.reduce((sum, item) => sum + item.quantity, 0);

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
    items: safeItems,
    addToCart,
    updateQuantity,
    removeFromCart,
    clearCart,
    syncProductStocks,
    stockError,
    setStockError,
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
