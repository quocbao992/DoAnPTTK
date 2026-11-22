import React, { useState, useEffect, useCallback } from "react";
import { orderApi } from "../api/orderApi.js";
import { invoiceApi } from "../api/invoiceApi.js";
import { paymentApi } from "../api/paymentApi.js";
import { packageApi } from "../api/packageApi.js";
import { useAuth } from "../context/AuthContext.jsx";
import { useProducts } from "../context/ProductContext.jsx";
import { useNotification } from "../context/NotificationContext.jsx";
import {
  IconEye,
  IconRefresh,
  IconX,
  IconPackage,
  IconProduct,
  IconPayment,
  IconCheck,
  IconAlertCircle
} from "../components/common/Icons.jsx";
import OrderCountdown, { resolveDeadlineMs } from "../components/common/OrderCountdown.jsx";

export default function OrderHistoryPage({ onNavigate }) {
  const { user, isAuthenticated } = useAuth();
  const { products, refreshProducts } = useProducts();
  const { showError, showSuccess, showLoginRequired } = useNotification();
  const [orders, setOrders] = useState([]);
  const [packages, setPackages] = useState([]);
  const [loading, setLoading] = useState(true);
  const [selectedInvoice, setSelectedInvoice] = useState(null);
  const [showInvoiceModal, setShowInvoiceModal] = useState(false);

  const [retryModalData, setRetryModalData] = useState(null);
  const [retryMethod, setRetryMethod] = useState("BANK_TRANSFER");
  const [retryLoading, setRetryLoading] = useState(false);
  const [retryResult, setRetryResult] = useState(null);
  const [retryExpired, setRetryExpired] = useState(false);

  const loadOrders = useCallback(async () => {
    const customerId = user?.userId || user?.id;
    if (!customerId) {
      setOrders([]);
      setLoading(false);
      return;
    }

    setLoading(true);
    try {
      let data = await orderApi.getOrdersByCustomer(customerId).catch(async () => {
        const all = await orderApi.getAllOrdersForAdmin().catch(() => []);
        return all.filter((o) => o.customerId === customerId || o.customerId === user?.userId);
      });

      if ((!data || data.length === 0) && user?.userId && user.userId !== customerId) {
        data = await orderApi.getOrdersByCustomer(user.userId).catch(() => []);
      }

      setOrders(Array.isArray(data) ? data : []);
    } catch (err) {
      console.error("Lỗi tải đơn:", err);
      showError(err.message || "Không thể tải danh sách đơn hàng.");
      setOrders([]);
    } finally {
      setLoading(false);
    }
  }, [user?.userId, user?.id, showError]);

  useEffect(() => {
    if (!isAuthenticated || !user) {
      showLoginRequired("Bạn cần đăng nhập để tiếp tục.");
      onNavigate("home");
      return;
    }

    refreshProducts();
    if (typeof packageApi.getAllActive === "function") {
      packageApi.getAllActive().then((data) => setPackages(Array.isArray(data) ? data : [])).catch(() => {});
    }

    loadOrders();
  }, [isAuthenticated, user, refreshProducts, loadOrders]);

  const isOrderPaid = (ord) => {
    if (!ord) return false;
    if (typeof ord.paid === "boolean") return ord.paid;
    return ord.status === "COMPLETED" || ord.status === "SUCCESS";
  };

  const getItemName = (item) => {
    if (!item) return "Mặt hàng";
    if (item.productId) {
      const p = Array.isArray(products) ? products.find((x) => x && x.id === item.productId) : null;
      return p ? p.name : item.productId;
    }
    if (item.packageId) {
      const pk = Array.isArray(packages) ? packages.find((x) => x && x.id === item.packageId) : null;
      return pk ? pk.name : item.packageId;
    }
    return "Mặt hàng";
  };

  const handleViewInvoice = async (orderId) => {
    try {
      let ord = orders.find((o) => o.id === orderId);
      try {
        const fresh = await orderApi.getOrderDetails(orderId);
        if (fresh) ord = fresh;
      } catch {}

      const paid = isOrderPaid(ord);
      let inv = null;
      if (paid) {
        try {
          inv = await invoiceApi.getByOrderId(orderId);
        } catch {}
      }

      setSelectedInvoice({
        invoiceNumber: inv?.invoiceNumber || ord?.invoiceNumber || (paid ? `HD-${orderId}` : "Chưa xuất hóa đơn"),
        orderId: orderId,
        status: ord?.status || "PENDING",
        paid: paid,
        paymentStatus: ord?.paymentStatus || (paid ? "SUCCESS" : "PENDING"),
        customerName: user?.name || user?.username || "Hội viên WebGym",
        totalAmount: ord?.totalAmount || 0,
        totalPaid: paid ? (inv?.totalPaid ?? ord?.totalPaid ?? ord?.totalAmount ?? 0) : (inv?.totalPaid ?? ord?.totalPaid ?? 0),
        issuedDate: inv?.issuedDate || ord?.createdAt || new Date().toISOString(),
        items: ord?.items || []
      });
      setShowInvoiceModal(true);
    } catch (err) {
      showError(err.message || "Không thể mở hóa đơn.");
    }
  };

  const buildRetryPaymentSession = async (ord, method) => {
    setRetryLoading(true);
    setRetryResult(null);
    setRetryMethod(method);

    try {
      let payRes = null;
      try {
        payRes = await paymentApi.retryPayment(ord.id, method);
      } catch (retryErr) {
        if (retryErr.status === 404 || retryErr.status === 405) {
          payRes = await paymentApi.createPayment(ord.id, method);
        } else {
          throw retryErr;
        }
      }

      let qrCodeUrl = payRes?.qrCodeUrl || "";
      if (!qrCodeUrl && payRes?.paymentUrl) {
        const match = payRes.paymentUrl.match(/qr=([^&]+)/);
        if (match && match[1]) {
          qrCodeUrl = decodeURIComponent(match[1]);
        }
      }
      const total = payRes?.totalAmount !== undefined ? Number(payRes.totalAmount) : Number(ord.totalAmount) || 0;
      if (!qrCodeUrl && method === "BANK_TRANSFER") {
        qrCodeUrl = `https://img.vietqr.io/image/MB-0375859041-compact2.png?amount=${total}&addInfo=THANH+TOAN+${ord.id}&accountName=NGUYEN+NHAT+HUY`;
      }

      const deadlineMs =
        resolveDeadlineMs(payRes) ||
        resolveDeadlineMs(ord) ||
        Date.now() + 5 * 60 * 1000;

      setRetryExpired(false);
      setRetryModalData({
        order: ord,
        orderId: ord.id,
        total,
        paymentMethod: method,
        qrCodeUrl,
        deadlineMs
      });
    } catch (err) {
      const msg = err.data?.message || err.data?.error || err.message || "Không thể khởi tạo thanh toán lại!";
      showError(msg, "Lỗi thanh toán lại");
      if (msg.toLowerCase().includes("quá hạn") || msg.toLowerCase().includes("hủy")) {
        await loadOrders();
      }
      if (retryModalData) {
        setRetryResult({ status: "FAILED", message: msg });
      }
    } finally {
      setRetryLoading(false);
    }
  };

  const handleRetryExpired = useCallback(() => {
    setRetryExpired(true);
    setRetryResult({
      status: "FAILED",
      message: "Đơn hàng đã quá 5 phút và tự động bị hủy."
    });
    showError("Đơn hàng đã quá 5 phút và tự động bị hủy.", "Hết hạn thanh toán");
    loadOrders();
  }, [showError, loadOrders]);

  const handleConfirmRetryPayment = async () => {
    if (!retryModalData?.orderId || retryExpired) return;
    setRetryLoading(true);
    setRetryResult(null);

    try {
      const res = await paymentApi.confirmPayment(retryModalData.orderId);
      const successMsg = res?.message || "Thanh toán thành công!";
      setRetryResult({
        status: "SUCCESS",
        message: successMsg
      });
      showSuccess(successMsg);
      await loadOrders();
      await refreshProducts();
    } catch (err) {
      const msg = err.data?.message || err.data?.error || err.message || "Thanh toán lại thất bại!";
      if (msg.toLowerCase().includes("quá hạn") || msg.toLowerCase().includes("hủy")) {
        setRetryExpired(true);
      }
      setRetryResult({
        status: "FAILED",
        message: msg
      });
      showError(msg, "Thanh toán thất bại");
      await loadOrders();
      await refreshProducts();
    } finally {
      setRetryLoading(false);
    }
  };

  if (!isAuthenticated || !user) {
    return null;
  }

  const formatPrice = (val) => {
    return new Intl.NumberFormat("vi-VN", { style: "currency", currency: "VND" }).format(val || 0);
  };

  const getOrderStatusDisplay = (ord) => {
    if (isOrderPaid(ord)) {
      return { text: "ĐÃ THANH TOÁN THÀNH CÔNG", className: "badge-success" };
    }
    if (ord.status === "PENDING") {
      return { text: "CHỜ THANH TOÁN", className: "badge-warning" };
    }
    if (ord.status === "CANCELLED") {
      return { text: "ĐÃ HỦY", className: "badge-danger" };
    }
    if (ord.status === "EXPIRED") {
      return { text: "HẾT HẠN", className: "badge-danger" };
    }
    if (ord.status === "FAILED") {
      return { text: "THẤT BẠI", className: "badge-danger" };
    }
    return { text: "KHÔNG XÁC ĐỊNH", className: "badge-neutral" };
  };

  return (
    <div className="page order-history-page">
      <div className="container">
        <div className="page-header">
          <div>
            <h2>Lịch Sử Đơn Hàng</h2>
            <p className="subtitle">Danh sách đơn hàng của bạn</p>
          </div>

          <button type="button" className="btn-outline-action" onClick={loadOrders}>
            <IconRefresh size={16} /> Làm mới
          </button>
        </div>

        {loading ? (
          <div className="status-box loading-box">Đang tải đơn hàng...</div>
        ) : orders.length === 0 ? (
          <div className="status-box empty-box" style={{ padding: "40px" }}>
            <h3 style={{ marginBottom: "8px" }}>Bạn chưa có đơn hàng nào</h3>
            <p style={{ color: "var(--color-text-secondary)", marginBottom: "16px" }}>
              Chưa có giao dịch nào.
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
          <div className="orders-list-wrapper" style={{ display: "flex", flexDirection: "column", gap: "16px" }}>
            {orders.map((ord) => {
              const statusDisplay = getOrderStatusDisplay(ord);
              const canRetry = ord.status === "PENDING" && !isOrderPaid(ord);
              return (
                <div
                  key={ord.id}
                  className="admin-panel-card"
                  style={{ padding: "20px", borderRadius: "10px", border: "1px solid var(--color-border)" }}
                >
                  <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", flexWrap: "wrap", gap: "10px", borderBottom: "1px solid var(--color-border)", paddingBottom: "12px", marginBottom: "14px" }}>
                    <div>
                      <span style={{ fontWeight: 700, fontSize: "1.05rem", color: "var(--color-primary)" }}>
                        Mã đơn hàng: #{ord.id}
                      </span>
                      <span style={{ fontSize: "13px", color: "var(--color-text-secondary)", marginLeft: "12px" }}>
                        Ngày đặt: {ord.createdAt ? new Date(ord.createdAt).toLocaleString("vi-VN") : "Hôm nay"}
                      </span>
                    </div>

                    <div style={{ display: "flex", alignItems: "center", gap: "10px", flexWrap: "wrap" }}>
                      {canRetry && (
                        <OrderCountdown
                          deadlineMs={resolveDeadlineMs(ord)}
                          variant="inline"
                          onExpire={loadOrders}
                        />
                      )}

                      <span className={`badge ${statusDisplay.className}`}>
                        {statusDisplay.text}
                      </span>

                      {canRetry && (
                        <button
                          type="button"
                          className="btn-admin-action"
                          style={{ padding: "6px 12px", fontSize: "13px" }}
                          disabled={retryLoading}
                          onClick={() => buildRetryPaymentSession(ord, "BANK_TRANSFER")}
                        >
                          <IconPayment size={14} /> Thanh toán lại
                        </button>
                      )}

                      <button
                        type="button"
                        className="btn-outline-action"
                        style={{ padding: "6px 12px", fontSize: "13px" }}
                        onClick={() => handleViewInvoice(ord.id)}
                      >
                        <IconEye size={14} /> {isOrderPaid(ord) ? "Xem Hóa Đơn" : "Xem Chi Tiết"}
                      </button>
                    </div>
                  </div>

                  <div style={{ display: "flex", flexDirection: "column", gap: "8px" }}>
                    {ord.items && ord.items.map((it, idx) => (
                      <div
                        key={it.id || idx}
                        style={{
                          display: "flex",
                          justifyContent: "space-between",
                          alignItems: "center",
                          padding: "8px 12px",
                          background: "#f8fafc",
                          borderRadius: "6px",
                          fontSize: "14px"
                        }}
                      >
                        <div style={{ display: "flex", alignItems: "center", gap: "10px" }}>
                          {it.packageId ? <IconPackage size={18} color="var(--color-primary)" /> : <IconProduct size={18} color="var(--color-primary)" />}
                          <div>
                            <strong>{getItemName(it)}</strong>
                            <span style={{ fontSize: "12px", color: "var(--color-text-secondary)", marginLeft: "8px" }}>
                              {it.packageId ? "(Gói tập thể hình)" : "(Sản phẩm bổ sung)"}
                            </span>
                          </div>
                        </div>

                        <div style={{ textAlign: "right" }}>
                          <span style={{ color: "var(--color-text-secondary)", marginRight: "14px" }}>
                            Số lượng: x{it.quantity}
                          </span>
                          <strong style={{ color: "var(--color-text-main)" }}>
                            {formatPrice(it.price * it.quantity)}
                          </strong>
                        </div>
                      </div>
                    ))}
                  </div>

                  <div style={{ display: "flex", justifyContent: "flex-end", alignItems: "center", gap: "10px", marginTop: "14px", paddingTop: "12px", borderTop: "1px dashed var(--color-border)" }}>
                    <span style={{ fontSize: "14px", color: "var(--color-text-secondary)" }}>
                      {isOrderPaid(ord) ? "Tổng số tiền đã thanh toán:" : "Tổng giá trị đơn hàng:"}
                    </span>
                    <span style={{ fontSize: "1.2rem", fontWeight: 800, color: "var(--color-primary)" }}>
                      {formatPrice(ord.totalAmount)}
                    </span>
                  </div>
                </div>
              );
            })}
          </div>
        )}

        {/* MODAL HÓA ĐƠN / CHI TIẾT ĐƠN HÀNG */}
        {showInvoiceModal && selectedInvoice && (
          <div className="modal-overlay">
            <div className="modal-card" style={{ maxWidth: "600px" }}>
              <div className="modal-header">
                <h3>{selectedInvoice.paid ? "Hóa Đơn Điện Tử WebGym" : "Chi Tiết Đơn Hàng WebGym"}</h3>
                <button type="button" className="modal-close-btn" onClick={() => setShowInvoiceModal(false)}>
                  <IconX size={18} />
                </button>
              </div>

              <div className="modal-body" style={{ lineHeight: "1.8" }}>
                <div style={{ textAlign: "center", marginBottom: "16px" }}>
                  <div style={{ fontWeight: 800, fontSize: "1.2rem", color: "var(--color-primary)" }}>
                    TRUNG TÂM THỂ DỤC THỂ HÌNH WEBGYM
                  </div>
                  <div style={{ fontSize: "13px", color: "var(--color-text-secondary)" }}>
                    Mã số thuế: 0312984572 • Hotline: 1900 6868 • Địa chỉ: 123 Lê Duẩn, Q.1, TP.HCM
                  </div>
                </div>

                <div style={{ borderTop: "1px dashed var(--color-border)", borderBottom: "1px dashed var(--color-border)", padding: "12px 0", margin: "12px 0", display: "grid", gridTemplateColumns: "1fr 1fr", gap: "8px", fontSize: "13px" }}>
                  <div><strong>Mã hóa đơn:</strong> {selectedInvoice.invoiceNumber}</div>
                  <div><strong>Mã đơn hàng:</strong> #{selectedInvoice.orderId}</div>
                  <div><strong>Khách hàng:</strong> {selectedInvoice.customerName}</div>
                  <div><strong>Ngày tạo:</strong> {selectedInvoice.issuedDate ? new Date(selectedInvoice.issuedDate).toLocaleString("vi-VN") : "Hôm nay"}</div>
                  <div style={{ gridColumn: "span 2" }}>
                    <strong>Trạng thái:</strong>{" "}
                    {selectedInvoice.paid ? (
                      <span className="badge badge-success">ĐÃ THANH TOÁN ĐỦ</span>
                    ) : selectedInvoice.status === "PENDING" ? (
                      <span className="badge badge-warning">CHỜ THANH TOÁN (CHƯA THANH TOÁN)</span>
                    ) : (
                      <span className="badge badge-danger">ĐÃ HỦY</span>
                    )}
                  </div>
                </div>

                {selectedInvoice.items && selectedInvoice.items.length > 0 && (
                  <div style={{ marginTop: "14px" }}>
                    <div style={{ fontWeight: 700, fontSize: "13px", marginBottom: "8px" }}>Chi tiết các món:</div>
                    <table className="admin-table" style={{ fontSize: "13px" }}>
                      <thead>
                        <tr>
                          <th>Tên sản phẩm / Gói tập</th>
                          <th style={{ width: "70px", textAlign: "center" }}>SL</th>
                          <th style={{ width: "110px", textAlign: "right" }}>Thành tiền</th>
                        </tr>
                      </thead>
                      <tbody>
                        {selectedInvoice.items.map((it, i) => (
                          <tr key={it.id || i}>
                            <td>{getItemName(it)}</td>
                            <td style={{ textAlign: "center" }}>{it.quantity}</td>
                            <td style={{ textAlign: "right", fontWeight: 600 }}>{formatPrice(it.price * it.quantity)}</td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                )}

                <div style={{ marginTop: "16px", paddingTop: "12px", borderTop: "2px solid var(--color-primary)" }}>
                  <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", fontSize: "0.95rem", color: "var(--color-text-secondary)", marginBottom: "6px" }}>
                    <span>Tổng giá trị đơn hàng:</span>
                    <strong>{formatPrice(selectedInvoice.totalAmount)}</strong>
                  </div>
                  <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", fontSize: "1.2rem", fontWeight: 800, color: selectedInvoice.paid ? "var(--color-primary)" : "var(--color-warning)" }}>
                    <span>Số tiền đã thanh toán:</span>
                    <span>{formatPrice(selectedInvoice.totalPaid)}</span>
                  </div>
                </div>
              </div>

              <div className="modal-footer">
                {selectedInvoice.status === "PENDING" && !selectedInvoice.paid && (
                  <button
                    type="button"
                    className="btn-admin-action"
                    style={{ background: "#059669" }}
                    onClick={() => {
                      const ord = orders.find((o) => o.id === selectedInvoice.orderId);
                      setShowInvoiceModal(false);
                      if (ord) {
                        buildRetryPaymentSession(ord, "BANK_TRANSFER");
                      }
                    }}
                  >
                    <IconPayment size={16} /> Thanh toán lại ngay
                  </button>
                )}
                {selectedInvoice.paid && (
                  <button type="button" className="btn-outline-action" onClick={() => window.print()}>
                    In Hóa Đơn
                  </button>
                )}
                <button type="button" className="btn-outline-action" onClick={() => setShowInvoiceModal(false)}>
                  Đóng
                </button>
              </div>
            </div>
          </div>
        )}

        {retryModalData && (
          <div className="modal-overlay">
            <div className="modal-card" style={{ maxWidth: "520px" }}>
              <div className="modal-header">
                <h3>Thanh Toán Lại Đơn Hàng #{retryModalData.orderId}</h3>
                <button
                  type="button"
                  className="modal-close-btn"
                  onClick={() => {
                    setRetryModalData(null);
                    setRetryResult(null);
                    setRetryExpired(false);
                  }}
                >
                  <IconX size={18} />
                </button>
              </div>

              <div className="modal-body" style={{ textAlign: "center", padding: "20px" }}>
                {retryResult?.status !== "SUCCESS" && retryModalData.deadlineMs && (
                  <OrderCountdown
                    deadlineMs={retryModalData.deadlineMs}
                    variant="banner"
                    onExpire={handleRetryExpired}
                  />
                )}

                <div style={{ display: "flex", gap: "10px", justifyContent: "center", marginBottom: "16px" }}>
                  <button
                    type="button"
                    className={retryMethod === "BANK_TRANSFER" ? "btn-admin-action" : "btn-outline-action"}
                    disabled={retryLoading || retryExpired || retryResult?.status === "SUCCESS"}
                    onClick={() => buildRetryPaymentSession(retryModalData.order, "BANK_TRANSFER")}
                  >
                    VietQR (MBBank)
                  </button>
                  <button
                    type="button"
                    className={retryMethod === "MOMO" ? "btn-admin-action" : "btn-outline-action"}
                    disabled={retryLoading || retryExpired || retryResult?.status === "SUCCESS"}
                    onClick={() => buildRetryPaymentSession(retryModalData.order, "MOMO")}
                  >
                    Ví MoMo
                  </button>
                </div>

                {retryMethod === "BANK_TRANSFER" && retryModalData.qrCodeUrl && (
                  <div style={{ marginBottom: "18px" }}>
                    <img
                      src={retryModalData.qrCodeUrl}
                      alt="VietQR MBBank"
                      style={{
                        width: "220px",
                        height: "220px",
                        borderRadius: "10px",
                        border: "1px solid var(--color-border)",
                        margin: "0 auto 12px"
                      }}
                    />
                    <div style={{ fontSize: "13px", color: "var(--color-text-secondary)" }}>
                      Ngân hàng: <strong>MBBank</strong> • STK: <strong>0375859041</strong>
                    </div>
                    <div style={{ fontSize: "13px", color: "var(--color-primary)", fontWeight: 600, marginTop: "4px" }}>
                      Số tiền cần thanh toán: {formatPrice(retryModalData.total)}
                    </div>
                  </div>
                )}

                {retryMethod === "MOMO" && (
                  <div style={{ marginBottom: "18px", padding: "16px", background: "#fdf2f8", borderRadius: "10px", border: "1px solid #fbcfe8" }}>
                    <div style={{ fontWeight: 700, color: "#be185d", fontSize: "1.1rem", marginBottom: "6px" }}>Cổng Thanh Toán MoMo</div>
                    <div style={{ fontSize: "13px" }}>Ví MoMo nhận: <strong>0375859041 (NGUYEN NHAT HUY)</strong></div>
                    <div style={{ fontSize: "13px", fontWeight: 600, marginTop: "4px", color: "#be185d" }}>
                      Tổng tiền: {formatPrice(retryModalData.total)}
                    </div>
                  </div>
                )}

                {retryResult && (
                  <div
                    style={{
                      padding: "14px",
                      borderRadius: "8px",
                      marginBottom: "16px",
                      background: retryResult.status === "SUCCESS" ? "#ecfdf5" : "#fef2f2",
                      border: "1px solid " + (retryResult.status === "SUCCESS" ? "#a7f3d0" : "#fecaca"),
                      textAlign: "left"
                    }}
                  >
                    <div style={{ display: "flex", alignItems: "center", gap: "8px", fontWeight: 700, color: retryResult.status === "SUCCESS" ? "#059669" : "#dc2626", marginBottom: "4px" }}>
                      {retryResult.status === "SUCCESS" ? <IconCheck size={18} /> : <IconAlertCircle size={18} />}
                      <span>{retryResult.status === "SUCCESS" ? "Thanh Toán Thành Công" : "Thanh Toán Thất Bại"}</span>
                    </div>
                    <p style={{ fontSize: "13px", margin: 0 }}>{retryResult.message}</p>
                  </div>
                )}

                <div style={{ display: "flex", flexDirection: "column", gap: "10px" }}>
                  {retryResult?.status !== "SUCCESS" && !retryExpired && (
                    <button
                      type="button"
                      className="btn-admin-action"
                      style={{ width: "100%", justifyContent: "center", padding: "12px", background: "#059669" }}
                      disabled={retryLoading}
                      onClick={handleConfirmRetryPayment}
                    >
                      {retryLoading ? "Đang xử lý..." : "Xác nhận đã thanh toán"}
                    </button>
                  )}

                  <button
                    type="button"
                    className="btn-outline-action"
                    style={{ width: "100%", justifyContent: "center" }}
                    onClick={() => {
                      setRetryModalData(null);
                      setRetryResult(null);
                      setRetryExpired(false);
                    }}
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
