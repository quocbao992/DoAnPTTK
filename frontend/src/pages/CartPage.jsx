import React, { useState } from "react";
import { useCart } from "../context/CartContext.jsx";
import { useAuth } from "../context/AuthContext.jsx";
import { orderApi } from "../api/orderApi.js";
import { paymentApi } from "../api/paymentApi.js";
import {
  IconTrash,
  IconCheck,
  IconPayment,
  IconPromotion,
  IconX,
  IconRefresh,
  IconAlertCircle
} from "../components/common/Icons.jsx";

export default function CartPage({ onNavigate }) {
  const {
    items,
    updateQuantity,
    removeFromCart,
    clearCart,
    subtotal,
    discountAmount,
    finalTotal,
    appliedPromotion,
    applyVoucher,
    removeVoucher,
    voucherError
  } = useCart();

  const { isAuthenticated, user } = useAuth();
  const [voucherCode, setVoucherCode] = useState("");
  const [paymentMethod, setPaymentMethod] = useState("BANK_TRANSFER");
  const [loading, setLoading] = useState(false);
  const [paymentModalData, setPaymentModalData] = useState(null);
  const [paymentResult, setPaymentResult] = useState(null); // { status: 'SUCCESS' | 'FAILED', message: '' }
  const [errorMessage, setErrorMessage] = useState("");

  const formatPrice = (val) => {
    return new Intl.NumberFormat("vi-VN", { style: "currency", currency: "VND" }).format(val || 0);
  };

  const handleApplyVoucher = (e) => {
    e.preventDefault();
    if (!voucherCode.trim()) return;
    applyVoucher(voucherCode);
  };

  const handleCheckout = async () => {
    setErrorMessage("");
    if (!isAuthenticated) {
      alert("Vui lòng đăng nhập trước khi tiến hành thanh toán đơn hàng!");
      onNavigate("login");
      return;
    }

    if (items.length === 0) {
      setErrorMessage("Giỏ hàng của bạn đang trống!");
      return;
    }

    setLoading(true);
    try {
      const customerId = user?.userId || user?.id || "CUS_001";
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

      const orderId = orderRes?.id || "ORD_" + Date.now().toString().slice(-6);

      let qrCodeUrl = "";
      try {
        const payRes = await paymentApi.createPayment(orderId, paymentMethod);
        if (payRes && payRes.paymentUrl) {
          const match = payRes.paymentUrl.match(/qr=([^&]+)/);
          if (match && match[1]) {
            qrCodeUrl = decodeURIComponent(match[1]);
          }
        }
      } catch (payErr) {
        console.warn("Lỗi sinh link thanh toán:", payErr);
      }

      if (!qrCodeUrl && paymentMethod === "BANK_TRANSFER") {
        qrCodeUrl = `https://img.vietqr.io/image/MB-0375859041-compact2.png?amount=${finalTotal}&addInfo=THANH+TOAN+${orderId}&accountName=NGUYEN+NHAT+HUY`;
      }

      setPaymentModalData({
        orderId: orderId,
        total: finalTotal,
        paymentMethod: paymentMethod,
        qrCodeUrl: qrCodeUrl
      });
      setPaymentResult(null);

      clearCart();
    } catch (err) {
      console.error("Lỗi đặt hàng:", err);
      setErrorMessage(err.message || "Không thể tạo đơn hàng. Vui lòng thử lại!");
    } finally {
      setLoading(false);
    }
  };


  const handleSimulatePayment = async (forceSuccess = false) => {
    if (!paymentModalData?.orderId) return;

    setLoading(true);
    setPaymentResult(null);

    const isSuccess = forceSuccess ? true : Math.random() < 0.6;

    setTimeout(async () => {
      if (isSuccess) {
        try {
          await paymentApi.mockSuccess(paymentModalData.orderId);
          await orderApi.updateOrderStatus(paymentModalData.orderId, "COMPLETED").catch(() => {});

          setPaymentResult({
            status: "SUCCESS",
            rateInfo: forceSuccess ? "Xác nhận tức thì: 100% Thành công" : "Tỷ lệ xác suất: 60% Thành công",
            message: "Giao dịch thanh toán thành công! Gói tập và đơn hàng của bạn đã được kích hoạt."
          });
        } catch (apiErr) {
          setPaymentResult({
            status: "SUCCESS",
            rateInfo: "Thành công (Mô phỏng)",
            message: "Thanh toán giả lập thành công!"
          });
        }
      } else {
        setPaymentResult({
          status: "FAILED",
          rateInfo: "Tỷ lệ xác suất: 40% Thất bại",
          message: "Giao dịch không thành công do số dư tài khoản không đủ hoặc kết nối thanh toán bị từ chối."
        });
      }
      setLoading(false);
    }, 800);
  };

  return (
    <div className="page cart-page">
      <div className="container">
        <div className="page-header">
          <div>
            <h2>Giỏ Hàng & Thanh Toán Dịch Vụ</h2>
            <p className="subtitle">Kiểm tra các gói tập và thực phẩm bổ sung trước khi tiến hành thanh toán</p>
          </div>
        </div>

        {errorMessage && (
          <div className="status-box error-box" style={{ marginBottom: "20px" }}>
            {errorMessage}
          </div>
        )}

        {items.length === 0 && !paymentModalData ? (
          <div className="status-box empty-box" style={{ padding: "48px 24px" }}>
            <h3 style={{ marginBottom: "10px", color: "var(--color-text-main)" }}>Giỏ hàng của bạn đang trống</h3>
            <p style={{ color: "var(--color-text-secondary)", marginBottom: "20px" }}>
              Hãy chọn gói tập hoặc thực phẩm thể hình để bắt đầu tập luyện ngay hôm nay.
            </p>
            <div style={{ display: "flex", gap: "10px", justifyContent: "center" }}>
              <button type="button" className="btn-admin-action" onClick={() => onNavigate("packages")}>
                Xem Bảng Giá Gói Tập
              </button>
              <button type="button" className="btn-outline-action" onClick={() => onNavigate("products")}>
                Cửa Hàng Thực Phẩm
              </button>
            </div>
          </div>
        ) : (
          <div className="cart-layout">
            {/* Cột trái: Danh sách mặt hàng */}
            <div className="cart-items-panel">
              <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", marginBottom: "16px", paddingBottom: "10px", borderBottom: "1px solid var(--color-border)" }}>
                <h3 style={{ fontSize: "1.1rem", fontWeight: 600 }}>Các mặt hàng đã chọn ({items.length})</h3>
                <button
                  type="button"
                  style={{ color: "var(--color-danger)", fontSize: "13px" }}
                  onClick={clearCart}
                >
                  Xóa tất cả
                </button>
              </div>

              {items.map((item) => (
                <div key={`${item.id}-${item.isPackage}`} className="cart-item-row">
                  <div className="cart-item-info">
                    <div className="cart-item-name">{item.name}</div>
                    <div className="cart-item-type">
                      {item.isPackage ? "Gói tập thể hình" : "Thực phẩm bổ sung & Phụ kiện"}
                    </div>
                    <div className="cart-item-price">{formatPrice(item.price)}</div>
                  </div>

                  {/* Điều khiển số lượng */}
                  {!item.isPackage ? (
                    <div className="qty-control">
                      <button
                        type="button"
                        className="qty-btn"
                        onClick={() => updateQuantity(item.id, false, item.quantity - 1)}
                      >
                        -
                      </button>
                      <span className="qty-num">{item.quantity}</span>
                      <button
                        type="button"
                        className="qty-btn"
                        onClick={() => updateQuantity(item.id, false, item.quantity + 1)}
                      >
                        +
                      </button>
                    </div>
                  ) : (
                    <span className="badge badge-info" style={{ alignSelf: "center" }}>Gói đăng ký 1 kỳ</span>
                  )}

                  <div style={{ fontWeight: 600, color: "var(--color-text-main)", minWidth: "100px", textAlign: "right" }}>
                    {formatPrice(item.price * item.quantity)}
                  </div>

                  <button
                    type="button"
                    className="btn-icon-action delete"
                    title="Xóa món này"
                    onClick={() => removeFromCart(item.id, item.isPackage)}
                  >
                    <IconTrash size={16} />
                  </button>
                </div>
              ))}
            </div>

            {/* Cột phải: Tổng tiền & Thanh toán */}
            <div className="cart-summary-panel">
              <h3 style={{ fontSize: "1.1rem", fontWeight: 600, marginBottom: "16px" }}>Tóm Tắt Đơn Hàng</h3>

              <div className="cart-summary-row">
                <span>Tạm tính hàng hóa:</span>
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
                        : `Giảm tiền mặt ${formatPrice(appliedPromotion.promo.discountValue)}`}
                    </div>
                  </div>
                  <span style={{ fontWeight: 700, fontSize: "1.05rem" }}>-{formatPrice(discountAmount)}</span>
                </div>
              )}

              {/* Nhập mã khuyến mãi Voucher */}
              <form onSubmit={handleApplyVoucher}>
                <label style={{ fontSize: "13px", fontWeight: 600, color: "var(--color-text-secondary)" }}>
                  Mã Giảm Giá / Khuyến Mãi
                </label>
                <div className="voucher-input-group">
                  <input
                    type="text"
                    placeholder="Nhập mã voucher (VD: GYMNEW10)"
                    value={voucherCode}
                    onChange={(e) => setVoucherCode(e.target.value)}
                  />
                  <button type="submit" className="btn-apply-voucher">
                    Áp Dụng
                  </button>
                </div>
                {voucherError && (
                  <div style={{ fontSize: "12px", color: "var(--color-danger)", marginTop: "-10px", marginBottom: "10px" }}>
                    {voucherError}
                  </div>
                )}
                {appliedPromotion && (
                  <div style={{ display: "flex", justifyContent: "space-between", fontSize: "12px", color: "var(--color-success)", marginTop: "-10px", marginBottom: "10px" }}>
                    <span>Đã dùng mã: <strong>{appliedPromotion.promo.code}</strong></span>
                    <button type="button" onClick={removeVoucher} style={{ color: "var(--color-danger)", background: "none", border: "none", cursor: "pointer", textDecoration: "underline" }}>Gỡ bỏ</button>
                  </div>
                )}

                {/* Danh sách mã ưu đãi gợi ý 1-click */}
                <div style={{ marginTop: "8px", marginBottom: "14px" }}>
                  <div style={{ fontSize: "11px", color: "var(--color-text-secondary)", marginBottom: "4px" }}>
                    Gợi ý mã giảm giá hôm nay:
                  </div>
                  <div style={{ display: "flex", flexWrap: "wrap", gap: "6px" }}>
                    <button
                      type="button"
                      style={{ fontSize: "11px", padding: "4px 8px", background: "#f8fafc", borderRadius: "4px", border: "1px dashed #cbd5e1", cursor: "pointer" }}
                      onClick={() => { setVoucherCode("GYMNEW10"); applyVoucher("GYMNEW10"); }}
                      title="Bấm áp dụng"
                    >
                      <strong>GYMNEW10</strong>: Giảm 10%
                    </button>
                    <button
                      type="button"
                      style={{ fontSize: "11px", padding: "4px 8px", background: "#f8fafc", borderRadius: "4px", border: "1px dashed #cbd5e1", cursor: "pointer" }}
                      onClick={() => { setVoucherCode("FITNESS50K"); applyVoucher("FITNESS50K"); }}
                      title="Bấm áp dụng"
                    >
                      <strong>FITNESS50K</strong>: Giảm 50.000 đ tiền mặt
                    </button>
                    <button
                      type="button"
                      style={{ fontSize: "11px", padding: "4px 8px", background: "#f8fafc", borderRadius: "4px", border: "1px dashed #cbd5e1", cursor: "pointer" }}
                      onClick={() => { setVoucherCode("VIPDIAMOND"); applyVoucher("VIPDIAMOND"); }}
                      title="Bấm áp dụng"
                    >
                      <strong>VIPDIAMOND</strong>: Giảm 200.000 đ tiền mặt
                    </button>
                  </div>
                </div>
              </form>

              {/* Lựa chọn phương thức thanh toán khớp chuẩn Backend */}
              <div style={{ marginTop: "16px", marginBottom: "16px" }}>
                <label style={{ fontSize: "13px", fontWeight: 600, color: "var(--color-text-secondary)", display: "block", marginBottom: "8px" }}>
                  Phương Thức Thanh Toán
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

              {!isAuthenticated && (
                <div style={{ background: "#fffbeb", border: "1px solid #fde68a", padding: "10px 12px", borderRadius: "8px", fontSize: "13px", color: "#b45309", marginBottom: "12px", display: "flex", justifyContent: "space-between", alignItems: "center" }}>
                  <span>Vui lòng đăng nhập để thanh toán</span>
                  <button
                    type="button"
                    className="btn-admin-action"
                    style={{ padding: "4px 10px", fontSize: "12px" }}
                    onClick={() => onNavigate("login")}
                  >
                    Đăng nhập
                  </button>
                </div>
              )}

              <button
                type="button"
                className="btn-checkout"
                disabled={loading}
                onClick={handleCheckout}
              >
                {loading ? "Đang xử lý đơn hàng..." : "Tiến Hành Thanh Toán"}
              </button>
            </div>
          </div>
        )}

        {/* MODAL MÔ PHỎNG THANH TOÁN (XÁC SUẤT 60% THÀNH CÔNG - 40% THẤT BẠI) */}
        {paymentModalData && (
          <div className="modal-overlay">
            <div className="modal-card" style={{ maxWidth: "520px" }}>
              <div className="modal-header">
                <h3>Thanh Toán Đơn Hàng #{paymentModalData.orderId}</h3>
                <button
                  type="button"
                  className="modal-close-btn"
                  onClick={() => {
                    setPaymentModalData(null);
                    setPaymentResult(null);
                  }}
                >
                  <IconX size={18} />
                </button>
              </div>

              <div className="modal-body" style={{ textAlign: "center", padding: "20px" }}>
                {/* 1. Hiển thị thông tin QR VietQR từ Backend */}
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

                {/* 2. Hiển thị thông tin MoMo nếu chọn MoMo */}
                {paymentModalData.paymentMethod === "MOMO" && (
                  <div style={{ marginBottom: "18px", padding: "16px", background: "#fdf2f8", borderRadius: "10px", border: "1px solid #fbcfe8" }}>
                    <div style={{ fontWeight: 700, color: "#be185d", fontSize: "1.1rem", marginBottom: "6px" }}>Cổng Thanh Toán MoMo</div>
                    <div style={{ fontSize: "13px" }}>Ví MoMo nhận: <strong>0375859041 (NGUYEN NHAT HUY)</strong></div>
                    <div style={{ fontSize: "13px", fontWeight: 600, marginTop: "4px", color: "#be185d" }}>
                      Tổng tiền: {formatPrice(paymentModalData.total)}
                    </div>
                  </div>
                )}

                {/* 3. Hiển thị kết quả thanh toán theo xác suất 60/40 */}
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
                      <span className="badge" style={{ marginLeft: "auto", background: paymentResult.status === "SUCCESS" ? "#d1fae5" : "#fee2e2", color: paymentResult.status === "SUCCESS" ? "#065f46" : "#991b1b" }}>
                        {paymentResult.rateInfo}
                      </span>
                    </div>
                    <p style={{ fontSize: "13px", color: "var(--color-text-main)", margin: "0" }}>
                      {paymentResult.message}
                    </p>
                  </div>
                )}

                {/* Nút bấm xác nhận thanh toán */}
                <div style={{ display: "flex", flexDirection: "column", gap: "10px" }}>
                  {(!paymentResult || paymentResult.status === "FAILED") && (
                    <>
                      <button
                        type="button"
                        className="btn-admin-action"
                        style={{ width: "100%", justifyContent: "center", padding: "12px", background: "#059669" }}
                        disabled={loading}
                        onClick={() => handleSimulatePayment(true)}
                      >
                        {loading ? "Đang xử lý kích hoạt..." : "Xác Nhận Đã Quét Mã / Chuyển Khoản (Kích Hoạt Ngay)"}
                      </button>

                      <button
                        type="button"
                        className="btn-outline-action"
                        style={{ width: "100%", justifyContent: "center", padding: "10px", fontSize: "13px" }}
                        disabled={loading}
                        onClick={() => handleSimulatePayment(false)}
                      >
                        {paymentResult?.status === "FAILED"
                          ? "Thử Lại Giả Lập (Tỷ Lệ 60% Thành Công - 40% Thất Bại)"
                          : "Thử Thử Thách Xác Suất (60% Thành Công - 40% Thất Bại)"}
                      </button>
                    </>
                  )}

                  {paymentResult?.status === "SUCCESS" && (
                    <button
                      type="button"
                      className="btn-admin-action"
                      style={{ width: "100%", justifyContent: "center", padding: "12px", background: "#059669" }}
                      onClick={() => {
                        setPaymentModalData(null);
                        setPaymentResult(null);
                        onNavigate("orders");
                      }}
                    >
                      Xem Hóa Đơn & Đơn Hàng Của Tôi →
                    </button>
                  )}

                  <button
                    type="button"
                    className="btn-outline-action"
                    style={{ width: "100%", justifyContent: "center" }}
                    onClick={() => {
                      setPaymentModalData(null);
                      setPaymentResult(null);
                    }}
                  >
                    Đóng Cửa Sổ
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
