import React, { useState, useEffect } from "react";
import { orderApi } from "../api/orderApi.js";
import { invoiceApi } from "../api/invoiceApi.js";
import { productApi } from "../api/productApi.js";
import { packageApi } from "../api/packageApi.js";
import { useAuth } from "../context/AuthContext.jsx";
import { IconOrders, IconEye, IconRefresh, IconX, IconPackage, IconProduct } from "../components/common/Icons.jsx";

export default function OrderHistoryPage({ onNavigate }) {
  const { user, isAuthenticated } = useAuth();
  const [orders, setOrders] = useState([]);
  const [products, setProducts] = useState([]);
  const [packages, setPackages] = useState([]);
  const [loading, setLoading] = useState(true);
  const [selectedInvoice, setSelectedInvoice] = useState(null);
  const [showInvoiceModal, setShowInvoiceModal] = useState(false);

  useEffect(() => {
    if (!isAuthenticated) {
      onNavigate("login");
      return;
    }
    // Tải danh mục sản phẩm và gói tập để hiển thị tên chính xác
    try {
      if (typeof productApi.getAllActive === "function") {
        productApi.getAllActive().then((data) => setProducts(Array.isArray(data) ? data : [])).catch(() => {});
      }
      if (typeof packageApi.getAllActive === "function") {
        packageApi.getAllActive().then((data) => setPackages(Array.isArray(data) ? data : [])).catch(() => {});
      }
    } catch {}

    loadOrders();
  }, [isAuthenticated, user?.userId, user?.id]);

  const loadOrders = async () => {
    setLoading(true);
    try {
      const customerId = user?.userId || user?.id || "CUS_001";
      let data = await orderApi.getOrdersByCustomer(customerId).catch(async () => {
        // Fallback lấy toàn bộ rồi lọc theo userId hoặc customerId nếu API customer lỗi
        const all = await orderApi.getAllOrdersForAdmin().catch(() => []);
        return all.filter((o) => o.customerId === customerId || o.customerId === user?.userId);
      });

      // Nếu rỗng, thử gọi qua userId
      if ((!data || data.length === 0) && user?.userId) {
        data = await orderApi.getOrdersByCustomer(user.userId).catch(() => []);
      }

      setOrders(Array.isArray(data) ? data : []);
    } catch (err) {
      console.error("Lỗi tải đơn:", err);
      setOrders([]);
    } finally {
      setLoading(false);
    }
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
      let inv = null;
      try {
        inv = await invoiceApi.getByOrderId(orderId);
      } catch {}

      const ord = orders.find((o) => o.id === orderId);

      setSelectedInvoice({
        invoiceNumber: inv?.invoiceNumber || "HD" + Date.now().toString().slice(-8),
        orderId: orderId,
        customerName: user?.name || user?.username || "Hội viên WebGym",
        totalPaid: inv?.totalPaid || ord?.totalAmount || 0,
        issuedDate: inv?.issuedDate || ord?.createdAt || new Date().toISOString(),
        items: ord?.items || []
      });
      setShowInvoiceModal(true);
    } catch (err) {
      console.error("Lỗi mở hóa đơn:", err);
    }
  };

  const formatPrice = (val) => {
    return new Intl.NumberFormat("vi-VN", { style: "currency", currency: "VND" }).format(val || 0);
  };

  return (
    <div className="page order-history-page">
      <div className="container">
        <div className="page-header">
          <div>
            <h2>Lịch Sử Đơn Hàng Của Bạn</h2>
            <p className="subtitle">Theo dõi trạng thái các gói tập và sản phẩm đã thanh toán tại WebGym</p>
          </div>

          <button type="button" className="btn-outline-action" onClick={loadOrders}>
            <IconRefresh size={16} /> Làm mới
          </button>
        </div>

        {loading ? (
          <div className="status-box loading-box">Đang tải lịch sử giao dịch...</div>
        ) : orders.length === 0 ? (
          <div className="status-box empty-box" style={{ padding: "40px" }}>
            <h3 style={{ marginBottom: "8px" }}>Bạn chưa có đơn hàng nào</h3>
            <p style={{ color: "var(--color-text-secondary)", marginBottom: "16px" }}>
              Đăng ký gói tập hoặc mua sản phẩm phụ kiện để rèn luyện ngay!
            </p>
            <div style={{ display: "flex", gap: "10px", justifyContent: "center" }}>
              <button type="button" className="btn-admin-action" onClick={() => onNavigate("packages")}>
                Xem Bảng Giá Gói Tập
              </button>
              <button type="button" className="btn-outline-action" onClick={() => onNavigate("products")}>
                Cửa Hàng Sản Phẩm
              </button>
            </div>
          </div>
        ) : (
          <div className="orders-list-wrapper" style={{ display: "flex", flexDirection: "column", gap: "16px" }}>
            {orders.map((ord) => (
              <div
                key={ord.id}
                className="admin-panel-card"
                style={{ padding: "20px", borderRadius: "10px", border: "1px solid var(--color-border)" }}
              >
                <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", borderBottom: "1px solid var(--color-border)", paddingBottom: "12px", marginBottom: "14px" }}>
                  <div>
                    <span style={{ fontWeight: 700, fontSize: "1.05rem", color: "var(--color-primary)" }}>
                      Mã đơn hàng: #{ord.id}
                    </span>
                    <span style={{ fontSize: "13px", color: "var(--color-text-secondary)", marginLeft: "12px" }}>
                      Ngày đặt: {ord.createdAt ? new Date(ord.createdAt).toLocaleString("vi-VN") : "Hôm nay"}
                    </span>
                  </div>

                  <div style={{ display: "flex", alignItems: "center", gap: "10px" }}>
                    <span
                      className={`badge ${
                        ord.status === "COMPLETED" || ord.status === "SUCCESS"
                          ? "badge-success"
                          : ord.status === "PENDING"
                          ? "badge-warning"
                          : "badge-danger"
                      }`}
                    >
                      {ord.status === "COMPLETED" ? "ĐÃ THANH TOÁN THÀNH CÔNG" : ord.status}
                    </span>

                    <button
                      type="button"
                      className="btn-outline-action"
                      style={{ padding: "6px 12px", fontSize: "13px" }}
                      onClick={() => handleViewInvoice(ord.id)}
                    >
                      <IconEye size={14} /> Xem Hóa Đơn
                    </button>
                  </div>
                </div>

                {/* Danh sách các mặt hàng trong đơn */}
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

                {/* Tổng thanh toán */}
                <div style={{ display: "flex", justifyContent: "flex-end", alignItems: "center", gap: "10px", marginTop: "14px", paddingTop: "12px", borderTop: "1px dashed var(--color-border)" }}>
                  <span style={{ fontSize: "14px", color: "var(--color-text-secondary)" }}>Tổng số tiền thanh toán:</span>
                  <span style={{ fontSize: "1.2rem", fontWeight: 800, color: "var(--color-primary)" }}>
                    {formatPrice(ord.totalAmount)}
                  </span>
                </div>
              </div>
            ))}
          </div>
        )}

        {/* MODAL HÓA ĐƠN CHI TIẾT */}
        {showInvoiceModal && selectedInvoice && (
          <div className="modal-overlay">
            <div className="modal-card" style={{ maxWidth: "600px" }}>
              <div className="modal-header">
                <h3>Hóa Đơn Điện Tử WebGym</h3>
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
                  <div><strong>Ngày xuất:</strong> {selectedInvoice.issuedDate ? new Date(selectedInvoice.issuedDate).toLocaleString("vi-VN") : "Hôm nay"}</div>
                  <div style={{ gridColumn: "span 2" }}>
                    <strong>Trạng thái:</strong> <span className="badge badge-success">ĐÃ THANH TOÁN ĐỦ</span>
                  </div>
                </div>

                {/* BẢNG CHI TIẾT MẶT HÀNG */}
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

                <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", fontSize: "1.2rem", fontWeight: 800, color: "var(--color-primary)", marginTop: "16px", paddingTop: "12px", borderTop: "2px solid var(--color-primary)" }}>
                  <span>Số tiền thanh toán:</span>
                  <span>{formatPrice(selectedInvoice.totalPaid)}</span>
                </div>
              </div>

              <div className="modal-footer">
                <button type="button" className="btn-outline-action" onClick={() => window.print()}>
                  In Hóa Đơn
                </button>
                <button type="button" className="btn-admin-action" onClick={() => setShowInvoiceModal(false)}>
                  Đóng Hóa Đơn
                </button>
              </div>
            </div>
          </div>
        )}
      </div>
    </div>
  );
}

