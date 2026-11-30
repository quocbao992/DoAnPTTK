import React, { useState, useEffect } from "react";
import { useCart } from "../context/CartContext.jsx";
import { useAuth } from "../context/AuthContext.jsx";
import { useProducts } from "../context/ProductContext.jsx";
import { useNotification } from "../context/NotificationContext.jsx";
import { orderApi } from "../api/orderApi.js";
import { paymentApi } from "../api/paymentApi.js";
import {
  IconTrash,
  IconCheck,
  IconX,
  IconAlertCircle
} from "../components/common/Icons.jsx";
import OrderCountdown, { resolveDeadlineMs } from "../components/common/OrderCountdown.jsx";

export default function CartPage({ onNavigate }) {
  const {
    items,
    updateQuantity,
    removeFromCart,
    clearCart,
    syncProductStocks,
    subtotal,
    discountAmount,
    finalTotal,
    appliedPromotion,
    applyVoucher,
    removeVoucher
  } = useCart();

  const { isAuthenticated, user } = useAuth();
  const { refreshProducts } = useProducts();
  const { showError, showSuccess, showLoginRequired } = useNotification();
  const [voucherCode, setVoucherCode] = useState("");
  const [paymentMethod, setPaymentMethod] = useState("BANK_TRANSFER");
  const [loading, setLoading] = useState(false);
  const [paymentModalData, setPaymentModalData] = useState(null);
  const [paymentResult, setPaymentResult] = useState(null);
  const [paymentExpired, setPaymentExpired] = useState(false);

  useEffect(() => {
    if (!isAuthenticated || !user) {
      showLoginRequired("Bạn cần đăng nhập để tiếp tục.");
      onNavigate("home");
      return;
    }

    refreshProducts().then((latest) => {
      if (Array.isArray(latest) && latest.length > 0) {
        syncProductStocks(latest);
      }
    });
  }, [isAuthenticated, user, refreshProducts, syncProductStocks]);

  const formatPrice = (val) => {
    return new Intl.NumberFormat("vi-VN", { style: "currency", currency: "VND" }).format(val || 0);
  };

  const handleApplyVoucher = (e) => {
    e.preventDefault();
    if (!isAuthenticated || !user) {
      showLoginRequired("Bạn cần đăng nhập để tiếp tục.");
      return;
    }
    if (!voucherCode.trim()) return;
    const res = applyVoucher(voucherCode);
    if (res?.success) {
      showSuccess(res.message || "Áp dụng mã giảm giá thành công.");
    } else if (res?.message) {
      showError(res.message, "Mã giảm giá");
    }
  };

  const handleQuantityChange = async (item, delta) => {
    if (!isAuthenticated || !user) {
      showLoginRequired("Bạn cần đăng nhập để tiếp tục.");
      return;
    }
    const nextQty = item.quantity + delta;
    const res = await updateQuantity(item.id, item.isPackage, nextQty);
    if (!res.success) {
      if (res.requiresAuth) {
        showLoginRequired("Bạn cần đăng nhập để tiếp tục.");
        return;
      }
      showError(res.error, "Giới hạn tồn kho");
    }
  };

  const handleCheckout = async () => {
    if (!isAuthenticated || !user) {
      showLoginRequired("Bạn cần đăng nhập để tiếp tục.");
      return;
    }

    if (items.length === 0) {
      showError("Giỏ hàng của bạn đang trống.", "Giỏ hàng trống");
      return;
    }

    setLoading(true);
    try {
      const latestProducts = await refreshProducts();
      if (Array.isArray(latestProducts) && latestProducts.length > 0) {
        syncProductStocks(latestProducts);
      }

      const customerId = user?.userId || user?.id;
      const orderItemsPayload = items.map((item) => ({
        packageId: item.isPackage ? item.id : null,
        productId: !item.isPackage ? item.id : null,
        quantity: item.quantity,
        price: item.price
      }));

      const orderRes = await orderApi.checkout({
        customerId: customerId,
        items: orderItemsPayload
      });

      const orderId = orderRes?.id;
      if (!orderId) {
        throw new Error("Không nhận được mã đơn hàng từ máy chủ!");
      }

      const orderTotal = orderRes?.totalAmount !== undefined ? Number(orderRes.totalAmount) : finalTotal;
      let qrCodeUrl = "";
      const payRes = await paymentApi.createPayment(orderId, paymentMethod);
      if (payRes?.qrCodeUrl) {
        qrCodeUrl = payRes.qrCodeUrl;
      } else if (payRes?.paymentUrl) {
        const match = payRes.paymentUrl.match(/qr=([^&]+)/);
        if (match && match[1]) {
          qrCodeUrl = decodeURIComponent(match[1]);
        }
      }

      if (!qrCodeUrl && paymentMethod === "BANK_TRANSFER") {
        qrCodeUrl = `https://img.vietqr.io/image/MB-0375859041-compact2.png?amount=${orderTotal}&addInfo=THANH+TOAN+${orderId}&accountName=NGUYEN+NHAT+HUY`;
      }

      const deadlineMs =
        resolveDeadlineMs(payRes) ||
        resolveDeadlineMs(orderRes) ||
        Date.now() + 5 * 60 * 1000;

      setPaymentExpired(false);
      setPaymentModalData({
        orderId: orderId,
        total: orderTotal,
        paymentMethod: paymentMethod,
        qrCodeUrl: qrCodeUrl,
        deadlineMs
      });
      setPaymentResult(null);
      await clearCart();
    } catch (err) {
      console.error("Lỗi đặt hàng:", err);
      const errMsg = err.data?.message || err.data?.error || err.message || "Không thể tạo đơn hàng. Vui lòng thử lại!";
      showError(errMsg, "Lỗi đặt hàng");
    } finally {
      setLoading(false);
    }
  };

  const handleClosePaymentModal = () => {
    setPaymentModalData(null);
    setPaymentResult(null);
    setPaymentExpired(false);
  };

  const handlePaymentExpired = () => {
    setPaymentExpired(true);
    setPaymentResult({
      status: "FAILED",
      message: "Đơn hàng đã quá 5 phút và tự động bị hủy."
    });
    showError("Đơn hàng đã quá 5 phút và tự động bị hủy.", "Hết hạn thanh toán");
  };

  const handleConfirmPayment = async () => {
    if (!paymentModalData?.orderId || paymentExpired) return;

    setLoading(true);
    setPaymentResult(null);

    try {
      const res = await paymentApi.confirmPayment(paymentModalData.orderId);
      await refreshProducts();
      const successMsg = res?.message || "Thanh toán thành công!";
      setPaymentResult({
        status: "SUCCESS",
        message: successMsg
      });
      showSuccess(successMsg);
    } catch (apiErr) {
      const msg = apiErr.data?.message || apiErr.data?.error || apiErr.message || "Thanh toán thất bại. Vui lòng thử lại.";
      if (msg.toLowerCase().includes("quá hạn") || msg.toLowerCase().includes("hủy")) {
        setPaymentExpired(true);
      }
      setPaymentResult({
        status: "FAILED",
        message: msg
      });
      showError(msg, "Thanh toán thất bại");
      await refreshProducts();
    } finally {
      setLoading(false);
    }
  };

  if (!isAuthenticated || !user) {
    return null;
  }

  return (
    <div className="page cart-page">
      <div className="container">
        <div className="page-header">
          <div>
            <h2>Giỏ Hàng</h2>
            <p className="subtitle">Kiểm tra đơn hàng trước khi thanh toán</p>
          </div>
        </div>

        {items.length === 0 ? (
          <div className="status-box empty-box" style={{ padding: "48px 24px" }}>
            <h3 style={{ marginBottom: "10px", color: "var(--color-text-main)" }}>Giỏ hàng đang trống</h3>
            <p style={{ color: "var(--color-text-secondary)", marginBottom: "20px" }}>
              Chọn gói tập hoặc sản phẩm để bắt đầu.
            </p>
            <div style={{ display: "flex", gap: "10px", justifyContent: "center" }}>
              <button type="button" className="btn-admin-action" onClick={() => onNavigate("packages")}>
                Xem Gói Tập
              </button>
              <button type="button" className="btn-outline-action" onClick={() => onNavigate("products")}>
                Cửa Hàng
              </button>
            </div>
          </div>
        ) : (
          <div className="cart-layout">
            <div className="cart-items-panel">
              <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", marginBottom: "16px", paddingBottom: "10px", borderBottom: "1px solid var(--color-border)" }}>
                <h3 style={{ fontSize: "1.1rem", fontWeight: 600 }}>Sản phẩm & Gói tập ({items.length})</h3>
                <button
                  type="button"
                  style={{ color: "var(--color-danger)", fontSize: "13px" }}
                  onClick={clearCart}
                >
                  Xóa tất cả
                </button>
              </div>

              {items.map((item) => {
                const key = `${item.id}-${item.isPackage}`;
                return (
                  <div key={key} style={{ borderBottom: "1px solid var(--color-border)" }}>
                    <div className="cart-item-row" style={{ borderBottom: "none" }}>
                      <div className="cart-item-info">
                        <div className="cart-item-name">{item.name}</div>
                        <div className="cart-item-type">
                          {item.isPackage ? "Gói tập" : "Sản phẩm"}
                          {!item.isPackage && item.stockQuantity !== null && item.stockQuantity !== undefined && (
                            <span style={{ color: "var(--color-text-muted)", marginLeft: "8px" }}>
                              (Kho còn: {item.stockQuantity})
                            </span>
                          )}
                        </div>
                        <div className="cart-item-price">{formatPrice(item.price)}</div>
                      </div>

                      {!item.isPackage ? (
                        <div className="qty-control">
                          <button
                            type="button"
                            className="qty-btn"
                            aria-label="Giảm số lượng"
                            onClick={() => handleQuantityChange(item, -1)}
                          >
                            -
                          </button>
                          <span className="qty-num">{item.quantity}</span>
                          <button
                            type="button"
                            className="qty-btn"
                            aria-label="Tăng số lượng"
                            onClick={() => handleQuantityChange(item, 1)}
                          >
                            +
                          </button>
                        </div>
                      ) : (
                        <span className="badge badge-info" style={{ alignSelf: "center" }}>1 kỳ</span>
                      )}

                      <div style={{ fontWeight: 600, color: "var(--color-text-main)", minWidth: "100px", textAlign: "right" }}>
                        {formatPrice(item.price * item.quantity)}
                      </div>

                      <button
                        type="button"
                        className="btn-icon-action delete"
                        title="Xóa"
                        onClick={() => removeFromCart(item.id, item.isPackage)}
                      >
                        <IconTrash size={16} />
                      </button>
                    </div>
                  </div>
                );
              })}
            </div>

            <div className="cart-summary-panel">
              <h3 style={{ fontSize: "1.1rem", fontWeight: 600, marginBottom: "16px" }}>Tóm Tắt Đơn Hàng</h3>

              <div className="cart-summary-row">
                <span>Tạm tính:</span>
                <span style={{ fontWeight: 600 }}>{formatPrice(subtotal)}</span>
              </div>

              {discountAmount > 0 && appliedPromotion?.promo && (
                <div className="cart-summary-row" style={{ color: "var(--color-success)", background: "#ecfdf5", padding: "8px 10px", borderRadius: "6px", display: "flex", justifyContent: "space-between", alignItems: "center" }}>
                  <div>
                    <span style={{ fontWeight: 700 }}>
                      Khuyến mãi ({appliedPromotion.promo.code}):
                    </span>
                    <div style={{ fontSize: "11px", color: "#065f46", marginTop: "2px" }}>
                      {appliedPromotion.promo.discountType === "PERCENT"
                        ? `Giảm ${appliedPromotion.promo.discountValue}% (${appliedPromotion.promo.maxDiscount ? `Tối đa ${formatPrice(appliedPromotion.promo.maxDiscount)}` : "Toàn đơn"})`
                        : `Giảm ${formatPrice(appliedPromotion.promo.discountValue)}`}
                    </div>
                  </div>
                  <span style={{ fontWeight: 700, fontSize: "1.05rem" }}>-{formatPrice(discountAmount)}</span>
                </div>
              )}

              <form onSubmit={handleApplyVoucher}>
                <label style={{ fontSize: "13px", fontWeight: 600, color: "var(--color-text-secondary)" }}>
                  Mã giảm giá
                </label>
                <div className="voucher-input-group">
                  <input
                    type="text"
                    placeholder="Nhập mã giảm giá"
                    value={voucherCode}
                    onChange={(e) => setVoucherCode(e.target.value)}
                  />
                  <button type="submit" className="btn-apply-voucher">
                    Áp dụng
                  </button>
                </div>
                {appliedPromotion && (
                  <div style={{ display: "flex", justifyContent: "space-between", fontSize: "12px", color: "var(--color-success)", marginTop: "-10px", marginBottom: "10px" }}>
                    <span>Đã dùng: <strong>{appliedPromotion.promo.code}</strong></span>
                    <button type="button" onClick={removeVoucher} style={{ color: "var(--color-danger)", background: "none", border: "none", cursor: "pointer", textDecoration: "underline" }}>Gỡ bỏ</button>
                  </div>
                )}

                <div style={{ marginTop: "8px", marginBottom: "14px" }}>
                  <div style={{ fontSize: "11px", color: "var(--color-text-secondary)", marginBottom: "4px" }}>
                    Mã ưu đãi:
                  </div>
                  <div style={{ display: "flex", flexWrap: "wrap", gap: "6px" }}>
                    <button
                      type="button"
                      style={{ fontSize: "11px", padding: "4px 8px", background: "#f8fafc", borderRadius: "4px", border: "1px dashed #cbd5e1", cursor: "pointer" }}
                      onClick={() => {
                        setVoucherCode("GYMNEW10");
                        const res = applyVoucher("GYMNEW10");
                        if (res?.success) showSuccess(res.message);
                        else if (res?.message) showError(res.message, "Mã giảm giá");
                      }}
                    >
                      <strong>GYMNEW10</strong>: -10%
                    </button>
                    <button
                      type="button"
                      style={{ fontSize: "11px", padding: "4px 8px", background: "#f8fafc", borderRadius: "4px", border: "1px dashed #cbd5e1", cursor: "pointer" }}
                      onClick={() => {
                        setVoucherCode("FITNESS50K");
                        const res = applyVoucher("FITNESS50K");
                        if (res?.success) showSuccess(res.message);
                        else if (res?.message) showError(res.message, "Mã giảm giá");
                      }}
                    >
                      <strong>FITNESS50K</strong>: -50.000 đ
                    </button>
                    <button
                      type="button"
                      style={{ fontSize: "11px", padding: "4px 8px", background: "#f8fafc", borderRadius: "4px", border: "1px dashed #cbd5e1", cursor: "pointer" }}
                      onClick={() => {
                        setVoucherCode("VIPDIAMOND");
                        const res = applyVoucher("VIPDIAMOND");
                        if (res?.success) showSuccess(res.message);
                        else if (res?.message) showError(res.message, "Mã giảm giá");
                      }}
                    >
                      <strong>VIPDIAMOND</strong>: -200.000 đ
                    </button>
                  </div>
                </div>
              </form>

              <div style={{ marginTop: "16px", marginBottom: "16px" }}>
                <label style={{ fontSize: "13px", fontWeight: 600, color: "var(--color-text-secondary)", display: "block", marginBottom: "8px" }}>
                  Phương thức thanh toán
                </label>
                <div style={{ display: "flex", flexDirection: "column", gap: "10px" }}>
                  <label style={{ display: "flex", alignItems: "center", gap: "8px", fontSize: "14px", cursor: "pointer", background: paymentMethod === "BANK_TRANSFER" ? "#eff6ff" : "#ffffff", padding: "8px 12px", borderRadius: "8px", border: "1px solid " + (paymentMethod === "BANK_TRANSFER" ? "var(--color-primary)" : "var(--color-border)") }}>
                    <input
                      type="radio"
                      name="paymentMethod"
                      value="BANK_TRANSFER"
                      checked={paymentMethod === "BANK_TRANSFER"}
                      onChange={(e) => setPaymentMethod(e.target.value)}
                    />
                    <span><strong>Chuyển khoản VietQR (MBBank)</strong></span>
                  </label>

                  <label style={{ display: "flex", alignItems: "center", gap: "8px", fontSize: "14px", cursor: "pointer", background: paymentMethod === "MOMO" ? "#eff6ff" : "#ffffff", padding: "8px 12px", borderRadius: "8px", border: "1px solid " + (paymentMethod === "MOMO" ? "var(--color-primary)" : "var(--color-border)") }}>
                    <input
                      type="radio"
                      name="paymentMethod"
                      value="MOMO"
                      checked={paymentMethod === "MOMO"}
                      onChange={(e) => setPaymentMethod(e.target.value)}
                    />
                    <span><strong>Ví điện tử MoMo</strong></span>
                  </label>
                </div>
              </div>

              <div className="cart-summary-total">
                <span>Tổng cộng:</span>
                <span style={{ color: "var(--color-primary)", fontSize: "1.3rem" }}>{formatPrice(finalTotal)}</span>
              </div>

              <button
                type="button"
                className="btn-checkout"
                disabled={loading || items.length === 0}
                onClick={handleCheckout}
              >
                {loading ? "Đang xử lý..." : "Thanh toán"}
              </button>
            </div>
          </div>
        )}

        {paymentModalData && (
          <div className="modal-overlay">
            <div className="modal-card" style={{ maxWidth: "520px" }}>
              <div className="modal-header">
                <h3>Thanh Toán Đơn Hàng #{paymentModalData.orderId}</h3>
                <button
                  type="button"
                  className="modal-close-btn"
                  aria-label="Đóng cửa sổ thanh toán"
                  onClick={handleClosePaymentModal}
                >
                  <IconX size={18} />
                </button>
              </div>

              <div className="modal-body" style={{ textAlign: "center", padding: "20px" }}>
                {paymentResult?.status !== "SUCCESS" && paymentModalData.deadlineMs && (
                  <OrderCountdown
                    deadlineMs={paymentModalData.deadlineMs}
                    variant="banner"
                    onExpire={handlePaymentExpired}
                  />
                )}

                {paymentModalData.paymentMethod === "BANK_TRANSFER" && paymentModalData.qrCodeUrl && (
                  <div style={{ marginBottom: "18px" }}>
                    <img
                      src={paymentModalData.qrCodeUrl}
                      alt="VietQR MBBank"
                      style={{
                        width: "220px",
                        height: "220px",
                        borderRadius: "10px",
                        border: "1px solid var(--color-border)",
                        boxShadow: "0 2px 8px rgba(0,0,0,0.06)",
                        margin: "0 auto 12px"
                      }}
                    />
                    <div style={{ fontSize: "13px", color: "var(--color-text-secondary)" }}>
                      Ngân hàng: <strong>MBBank</strong> • STK: <strong>0375859041</strong>
                    </div>
                    <div style={{ fontSize: "13px", color: "var(--color-text-secondary)" }}>
                      Chủ TK: <strong>NGUYEN NHAT HUY</strong>
                    </div>
                    <div style={{ fontSize: "13px", color: "var(--color-primary)", fontWeight: 600, marginTop: "4px" }}>
                      Số tiền: {formatPrice(paymentModalData.total)}
                    </div>
                  </div>
                )}

                {paymentModalData.paymentMethod === "MOMO" && (
                  <div style={{ marginBottom: "18px", padding: "16px", background: "#fdf2f8", borderRadius: "10px", border: "1px solid #fbcfe8" }}>
                    <div style={{ fontWeight: 700, color: "#be185d", fontSize: "1.1rem", marginBottom: "6px" }}>Cổng Thanh Toán MoMo</div>
                    <div style={{ fontSize: "13px" }}>Ví MoMo nhận: <strong>0375859041 (NGUYEN NHAT HUY)</strong></div>
                    <div style={{ fontSize: "13px", fontWeight: 600, marginTop: "4px", color: "#be185d" }}>
                      Tổng tiền: {formatPrice(paymentModalData.total)}
                    </div>
                  </div>
                )}

                {paymentResult && (
                  <div
                    style={{
                      padding: "16px",
                      borderRadius: "8px",
                      marginBottom: "16px",
                      background: paymentResult.status === "SUCCESS" ? "#ecfdf5" : "#fef2f2",
                      border: "1px solid " + (paymentResult.status === "SUCCESS" ? "#a7f3d0" : "#fecaca"),
                      textAlign: "left"
                    }}
                  >
                    <div style={{ display: "flex", alignItems: "center", gap: "8px", fontWeight: 700, color: paymentResult.status === "SUCCESS" ? "#059669" : "#dc2626", marginBottom: "4px" }}>
                      {paymentResult.status === "SUCCESS" ? <IconCheck size={20} /> : <IconAlertCircle size={20} />}
                      <span>{paymentResult.status === "SUCCESS" ? "Thanh Toán Thành Công" : "Thanh Toán Thất Bại"}</span>
                    </div>
                    <p style={{ fontSize: "13px", color: "var(--color-text-main)", margin: "0" }}>
                      {paymentResult.message}
                    </p>
                  </div>
                )}

                <div style={{ display: "flex", flexDirection: "column", gap: "10px" }}>
                  {paymentResult?.status !== "SUCCESS" && !paymentExpired && (
                    <button
                      type="button"
                      className="btn-admin-action"
                      style={{ width: "100%", justifyContent: "center", padding: "12px", background: "#059669" }}
                      disabled={loading}
                      onClick={handleConfirmPayment}
                    >
                      {loading ? "Đang xử lý..." : "Xác nhận đã thanh toán"}
                    </button>
                  )}

                  {paymentResult?.status === "SUCCESS" && (
                    <button
                      type="button"
                      className="btn-admin-action"
                      style={{ width: "100%", justifyContent: "center", padding: "12px", background: "#059669" }}
                      onClick={() => {
                        handleClosePaymentModal();
                        onNavigate("orders");
                      }}
                    >
                      Xem đơn hàng của tôi →
                    </button>
                  )}

                  <button
                    type="button"
                    className="btn-outline-action"
                    style={{ width: "100%", justifyContent: "center" }}
                    onClick={handleClosePaymentModal}
                  >
                    Đóng
                  </button>
                </div>
              </div>
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
