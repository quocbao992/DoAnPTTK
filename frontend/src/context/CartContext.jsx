import React, { createContext, useContext, useState, useEffect, useCallback } from "react";
import { promotionApi } from "../api/promotionApi.js";
import { cartApi } from "../api/cartApi.js";
import { useAuth } from "./AuthContext.jsx";

const CartContext = createContext(null);

const mapServerCartItems = (serverItems) => {
  if (!Array.isArray(serverItems)) return [];
  return serverItems.map((item) => {
    const isPackage = Boolean(item.isPackage ?? item.package ?? item.pkg);
    const product = item.product || null;
    const pkg = item.pkg || null;
    return {
      id: item.id,
      name: item.name || product?.name || pkg?.name || "",
      price: Number(item.price ?? product?.price ?? pkg?.price) || 0,
      imageUrl: product?.imageUrl || "",
      description: product?.description || pkg?.description || "",
      durationInDays: pkg?.durationInDays || null,
      stockQuantity: !isPackage && product?.stockQuantity !== undefined && product?.stockQuantity !== null
        ? Number(product.stockQuantity)
        : null,
      isPackage,
      quantity: isPackage ? 1 : Math.max(1, Number(item.quantity) || 1)
    };
  });
};

export const CartProvider = ({ children }) => {
  const { user, isAuthenticated } = useAuth();
  const userId = isAuthenticated && user?.userId ? user.userId : null;

  const [items, setItems] = useState([]);
  const [appliedPromotion, setAppliedPromotion] = useState(null);
  const [voucherError, setVoucherError] = useState("");
  const [stockError, setStockError] = useState("");

  const refreshCart = useCallback(async () => {
    if (!userId) {
      setItems([]);
      return [];
    }
    try {
      const serverCart = await cartApi.getCart(userId);
      const mapped = mapServerCartItems(serverCart?.items);
      setItems(mapped);
      return mapped;
    } catch {
      return [];
    }
  }, [userId]);

  useEffect(() => {
    try {
      localStorage.removeItem("webgym_cart_items");
      if (userId) {
        localStorage.removeItem(`webgym_cart_items_${userId}`);
      }
    } catch {}

    setAppliedPromotion(null);
    setVoucherError("");
    setStockError("");

    if (!userId) {
      setItems([]);
      return;
    }

    refreshCart();
  }, [userId, refreshCart]);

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

  const addToCart = async (productOrPackage, isPackage = false, quantity = 1) => {
    setStockError("");

    if (!isAuthenticated || !userId) {
      return { success: false, requiresAuth: true, error: "Bạn cần đăng nhập để tiếp tục." };
    }

    const existing = items.find(
      (item) => item.id === productOrPackage.id && item.isPackage === isPackage
    );
    const addQty = isPackage ? 1 : Math.max(1, Number(quantity) || 1);

    if (!isPackage) {
      const rawStock =
        productOrPackage.stockQuantity !== undefined && productOrPackage.stockQuantity !== null
          ? Number(productOrPackage.stockQuantity)
          : existing?.stockQuantity !== undefined && existing?.stockQuantity !== null
          ? Number(existing.stockQuantity)
          : null;

      const currentQty = existing ? Number(existing.quantity) || 0 : 0;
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

    try {
      const serverCart = await cartApi.addItem(userId, {
        id: productOrPackage.id,
        quantity: addQty,
        isPackage
      });
      setItems(mapServerCartItems(serverCart?.items));
      return { success: true };
    } catch (err) {
      const msg = err.data?.message || err.data?.error || err.message || "Không thể thêm vào giỏ hàng.";
      setStockError(msg);
      return {
        success: false,
        error: msg,
        availableStock: err.data?.availableStock
      };
    }
  };

  const updateQuantity = async (itemId, isPackage, newQty, maxStockOverride = null) => {
    setStockError("");

    if (!isAuthenticated || !userId) {
      return { success: false, requiresAuth: true, error: "Bạn cần đăng nhập để tiếp tục." };
    }

    if (newQty <= 0) {
      return await removeFromCart(itemId, isPackage);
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

    try {
      const serverCart = await cartApi.updateQuantity(userId, {
        id: itemId,
        quantity: newQty,
        isPackage
      });
      setItems(mapServerCartItems(serverCart?.items));
      return { success: true };
    } catch (err) {
      const msg = err.data?.message || err.data?.error || err.message || "Không thể cập nhật số lượng.";
      setStockError(msg);
      return {
        success: false,
        error: msg,
        availableStock: err.data?.availableStock
      };
    }
  };

  const removeFromCart = async (itemId, isPackage) => {
    setStockError("");
    if (!isAuthenticated || !userId) {
      return { success: false, requiresAuth: true, error: "Bạn cần đăng nhập để tiếp tục." };
    }
    try {
      const serverCart = await cartApi.removeItem(userId, itemId, isPackage);
      setItems(mapServerCartItems(serverCart?.items));
      return { success: true };
    } catch (err) {
      const msg = err.data?.message || err.message || "Không thể xóa sản phẩm khỏi giỏ hàng.";
      return { success: false, error: msg };
    }
  };

  const clearCart = async () => {
    setStockError("");
    setAppliedPromotion(null);
    setVoucherError("");
    if (isAuthenticated && userId) {
      try {
        await cartApi.clearCart(userId);
      } catch {}
    }
    setItems([]);
  };

  const safeItems = isAuthenticated ? items : [];

  const subtotal = safeItems.reduce((sum, item) => sum + item.price * item.quantity, 0);
  const totalItemsCount = safeItems.reduce((sum, item) => sum + item.quantity, 0);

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
    refreshCart,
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
