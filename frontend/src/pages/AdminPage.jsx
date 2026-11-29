import React, { useState, useEffect } from "react";
import AdminLeftSidebar from "../components/common/AdminLeftSidebar.jsx";
import {
  IconDashboard,
  IconProduct,
  IconPackage,
  IconPayment,
  IconPromotion,
  IconCustomers,
  IconAccounts,
  IconSearch,
  IconPlus,
  IconEdit,
  IconTrash,
  IconCheck,
  IconX,
  IconEye,
  IconEyeOff,
  IconRefresh,
  IconClock,
  IconAlertCircle,
  IconUpload,
  IconImage
} from "../components/common/Icons.jsx";
import { productApi } from "../api/productApi.js";
import { packageApi } from "../api/packageApi.js";
import { orderApi } from "../api/orderApi.js";
import { paymentApi } from "../api/paymentApi.js";
import { invoiceApi } from "../api/invoiceApi.js";
import { customerApi } from "../api/customerApi.js";
import { promotionApi } from "../api/promotionApi.js";
import { userApi } from "../api/userApi.js";
import { analyticsApi } from "../api/analyticsApi.js";
import { authApi } from "../api/authApi.js";
import { useAuth } from "../context/AuthContext.jsx";
import { useProducts } from "../context/ProductContext.jsx";
import { useNotification } from "../context/NotificationContext.jsx";
import ChangePasswordCard from "../components/common/ChangePasswordCard.jsx";
import AdminDashboardCharts from "../components/admin/AdminDashboardCharts.jsx";
import { validateFullName, validatePhone } from "../utils/validators.js";
import { normalizeVietnamese } from "../utils/textNormalize.js";

export default function AdminPage({ onNavigate }) {
  const { user } = useAuth();
  const { refreshProducts } = useProducts();
  const { showError, showSuccess, showConfirm, showPrompt } = useNotification();
  const [activeTab, setActiveTab] = useState("dashboard");
  const [loading, setLoading] = useState(false);

  // 1. Dữ liệu Dashboard
  const [summary, setSummary] = useState({
    totalProducts: 0,
    activeProducts: 0,
    totalPackages: 0,
    activePackages: 0,
    totalOrders: 0,
    pendingOrders: 0,
    totalRevenue: 0,
    productRevenue: 0,
    packageRevenue: 0,
    totalCustomers: 0,
    activeMembers: 0
  });
  const [dashboardAnalytics, setDashboardAnalytics] = useState(null);

  // 2. Quản lý Sản phẩm
  const [products, setProducts] = useState([]);
  const [productSearch, setProductSearch] = useState("");
  const [productFilter, setProductFilter] = useState("ALL");
  const [showProductModal, setShowProductModal] = useState(false);
  const [editingProduct, setEditingProduct] = useState(null);
  const [productForm, setProductForm] = useState({
    id: "",
    name: "",
    price: "",
    stockQuantity: "",
    description: "",
    imageUrl: "",
    status: true
  });

  // 3. Quản lý Gói tập
  const [packages, setPackages] = useState([]);
  const [packageSearch, setPackageSearch] = useState("");
  const [showPackageModal, setShowPackageModal] = useState(false);
  const [editingPackage, setEditingPackage] = useState(null);
  const [packageForm, setPackageForm] = useState({
    id: "",
    name: "",
    description: "",
    durationInDays: 30,
    price: "",
    status: true
  });

  // 4. Quản lý Thanh toán & Đơn hàng
  const [orders, setOrders] = useState([]);
  const [orderSearch, setOrderSearch] = useState("");
  const [orderStatusFilter, setOrderStatusFilter] = useState("ALL");
  const [selectedInvoice, setSelectedInvoice] = useState(null);
  const [showInvoiceModal, setShowInvoiceModal] = useState(false);

  // 5. Quản lý Khuyến mãi (Promotion)
  const [promotions, setPromotions] = useState([]);
  const [promoSearch, setPromoSearch] = useState("");
  const [showPromoModal, setShowPromoModal] = useState(false);
  const [editingPromo, setEditingPromo] = useState(null);
  const [promoForm, setPromoForm] = useState({
    id: "",
    code: "",
    description: "",
    discountType: "PERCENT",
    discountValue: 10,
    minOrderAmount: 200000,
    maxDiscount: 100000,
    startDate: "2026-01-01",
    endDate: "2026-12-31",
    usageLimit: 100,
    active: true
  });

  // 6. Quản lý Khách hàng
  const [customers, setCustomers] = useState([]);
  const [customerSearch, setCustomerSearch] = useState("");

  // 7. Quản lý Tài khoản
  const [users, setUsers] = useState([]);
  const [userSearch, setUserSearch] = useState("");
  const [showUserModal, setShowUserModal] = useState(false);
  const [userForm, setUserForm] = useState({
    username: "",
    password: "",
    fullName: "",
    email: "",
    phone: "",
    address: "",
    gender: true,
    dateOfBirth: "",
    role: "STAFF"
  });

  // Tải dữ liệu theo tab
  useEffect(() => {
    loadTabData(activeTab);
  }, [activeTab]);

  const showNotification = (text, type = "success") => {
    if (type === "error") {
      showError(text);
    } else {
      showSuccess(text);
    }
  };

  const loadTabData = async (tab) => {
    setLoading(true);
    try {
      if (tab === "dashboard") {
        const analytics = await analyticsApi.getDashboardAnalytics();
        setDashboardAnalytics(analytics);
        setSummary(analytics.summary);
        setOrders(analytics.orders || []);
        setProducts(analytics.products || []);
        setPackages(analytics.packages || []);
        setCustomers(analytics.customers || []);
      } else if (tab === "products") {
        const data = await productApi.getAllForAdmin();
        setProducts(data);
      } else if (tab === "packages") {
        const data = await packageApi.getAllForAdmin();
        setPackages(data);
      } else if (tab === "payments") {
        const data = await orderApi.getAllOrdersForAdmin();
        setOrders(data);
      } else if (tab === "promotions") {
        const data = promotionApi.getAll();
        setPromotions(data);
      } else if (tab === "customers") {
        const data = await customerApi.getAllForAdmin();
        setCustomers(data);
      } else if (tab === "accounts") {
        const data = userApi.getAllUsers();
        setUsers(data);
      }
    } catch (err) {
      console.error("Lỗi tải dữ liệu admin:", err);
      showNotification(err.message || "Không thể tải dữ liệu", "error");
    } finally {
      setLoading(false);
    }
  };

  const formatPrice = (val) => {
    return new Intl.NumberFormat("vi-VN", { style: "currency", currency: "VND" }).format(val || 0);
  };

  const getOrderStatusBadge = (status) => {
    if (status === "COMPLETED" || status === "SUCCESS") {
      return { text: "Đã thanh toán", className: "badge-success" };
    }
    if (status === "PENDING") {
      return { text: "Chờ thanh toán", className: "badge-warning" };
    }
    if (status === "CANCELLED") {
      return { text: "Đã hủy", className: "badge-danger" };
    }
    if (status === "EXPIRED") {
      return { text: "Hết hạn", className: "badge-danger" };
    }
    return { text: "Không xác định", className: "badge-neutral" };
  };

  // ==========================================
  // XỬ LÝ SẢN PHẨM
  // ==========================================
  const handleOpenAddProduct = () => {
    setEditingProduct(null);
    setProductForm({
      id: "PROD_" + Date.now().toString().slice(-4),
      name: "",
      price: "",
      stockQuantity: "",
      description: "",
      imageUrl: "",
      status: true
    });
    setShowProductModal(true);
  };

  const handleOpenEditProduct = (prod) => {
    setEditingProduct(prod);
    setProductForm({
      id: prod.id,
      name: prod.name,
      price: prod.price,
      stockQuantity: prod.stockQuantity,
      description: prod.description || "",
      imageUrl: prod.imageUrl || "",
      status: prod.status !== false
    });
    setShowProductModal(true);
  };

  const handleProductFileChange = (e) => {
    const file = e.target.files && e.target.files[0];
    if (file) {
      if (file.size > 3 * 1024 * 1024) {
        showNotification("Kích thước ảnh quá lớn! Vui lòng chọn file dưới 3MB.", "error");
        return;
      }
      const reader = new FileReader();
      reader.onloadend = () => {
        setProductForm(prev => ({ ...prev, imageUrl: reader.result }));
      };
      reader.readAsDataURL(file);
    }
  };

  const handleSaveProduct = async (e) => {
    e.preventDefault();
    try {
      if (editingProduct) {
        await productApi.update(editingProduct.id, {
          ...productForm,
          price: Number(productForm.price),
          stockQuantity: Number(productForm.stockQuantity)
        });
        showNotification("Cập nhật sản phẩm thành công!");
      } else {
        await productApi.create({
          ...productForm,
          price: Number(productForm.price),
          stockQuantity: Number(productForm.stockQuantity)
        });
        showNotification("Thêm sản phẩm mới thành công!");
      }
      setShowProductModal(false);
      loadTabData("products");
      refreshProducts();
    } catch (err) {
      showNotification(err.message || "Lỗi lưu sản phẩm", "error");
    }
  };

  const handleToggleProductStatus = async (prod) => {
    const isCurrentlyActive = prod.status !== false;
    const confirmed = await showConfirm({
      title: isCurrentlyActive ? "Tạm ẩn sản phẩm" : "Mở bán lại sản phẩm",
      message: isCurrentlyActive
        ? "Bạn có chắc chắn muốn tạm ẩn (ngừng bán) sản phẩm này?"
        : "Bạn có chắc chắn muốn mở bán lại sản phẩm này?",
      confirmText: isCurrentlyActive ? "Tạm ẩn" : "Mở bán lại",
      cancelText: "Hủy",
      danger: isCurrentlyActive
    });
    if (!confirmed) return;
    try {
      if (isCurrentlyActive) {
        await productApi.delete(prod.id);
        showNotification("Đã tạm ẩn sản phẩm.");
      } else {
        await productApi.update(prod.id, {
          name: prod.name,
          price: Number(prod.price),
          stockQuantity: Number(prod.stockQuantity),
          description: prod.description || "",
          imageUrl: prod.imageUrl || "",
          status: true
        });
        showNotification("Đã mở bán lại sản phẩm.");
      }
      loadTabData("products");
      refreshProducts();
    } catch (err) {
      showNotification(err.message || "Lỗi cập nhật trạng thái sản phẩm", "error");
    }
  };

  // ==========================================
  // XỬ LÝ GÓI TẬP
  // ==========================================
  const handleOpenAddPackage = () => {
    setEditingPackage(null);
    setPackageForm({
      id: "PKG_" + Date.now().toString().slice(-4),
      name: "",
      description: "",
      durationInDays: 30,
      price: "",
      status: true
    });
    setShowPackageModal(true);
  };

  const handleOpenEditPackage = (pkg) => {
    setEditingPackage(pkg);
    setPackageForm({
      id: pkg.id,
      name: pkg.name,
      description: pkg.description || "",
      durationInDays: pkg.durationInDays || 30,
      price: pkg.price,
      status: pkg.status !== false
    });
    setShowPackageModal(true);
  };

  const handleSavePackage = async (e) => {
    e.preventDefault();
    try {
      if (editingPackage) {
        await packageApi.update(editingPackage.id, {
          ...packageForm,
          price: Number(packageForm.price),
          durationInDays: Number(packageForm.durationInDays)
        });
        showNotification("Cập nhật gói tập thành công!");
      } else {
        await packageApi.create({
          ...packageForm,
          price: Number(packageForm.price),
          durationInDays: Number(packageForm.durationInDays)
        });
        showNotification("Tạo gói tập mới thành công!");
      }
      setShowPackageModal(false);
      loadTabData("packages");
    } catch (err) {
      showNotification(err.message || "Lỗi lưu gói tập", "error");
    }
  };

  const handleTogglePackageStatus = async (pkg) => {
    try {
      const nextActive = !pkg.status;
      await packageApi.updateStatus(pkg.id, nextActive);
      showNotification(`Đã ${nextActive ? "kích hoạt" : "tạm dừng"} gói tập ${pkg.name}!`);
      loadTabData("packages");
    } catch (err) {
      showNotification(err.message || "Lỗi đổi trạng thái gói tập", "error");
    }
  };

  // ==========================================
  // XỬ LÝ THANH TOÁN & ĐƠN HÀNG
  // ==========================================
  const handleConfirmPayment = async (orderId) => {
    try {
      await paymentApi.mockSuccess(orderId);
      showNotification(`Xác nhận thanh toán đơn #${orderId} thành công!`);
      loadTabData("payments");
      refreshProducts();
    } catch (err) {
      showNotification(err.message || "Lỗi xác nhận thanh toán", "error");
    }
  };

  const handleCancelOrder = async (orderId) => {
    const reason = await showPrompt({
      title: "Hủy đơn hàng",
      message: "Nhập lý do hủy đơn hàng:",
      defaultValue: "Khách hàng yêu cầu hủy",
      placeholder: "Lý do hủy...",
      confirmText: "Xác nhận hủy",
      cancelText: "Đóng"
    });
    if (!reason || !reason.trim()) return;
    try {
      await orderApi.cancelOrder(orderId, reason.trim());
      showNotification(`Đã hủy đơn hàng #${orderId}!`);
      loadTabData("payments");
    } catch (err) {
      showNotification(err.message || "Lỗi khi hủy đơn", "error");
    }
  };

  const handleViewInvoice = async (orderId) => {
    try {
      let ordDetails = null;
      try {
        ordDetails = await orderApi.getOrderDetails(orderId);
      } catch {
        ordDetails = orders.find((o) => o.id === orderId);
      }

      const isPaid =
        ordDetails?.paid === true ||
        ordDetails?.status === "COMPLETED" ||
        ordDetails?.status === "SUCCESS";

      let inv = null;
      if (isPaid) {
        try {
          inv = await invoiceApi.getByOrderId(orderId);
        } catch {}
      }

      let customerName = "Hội viên WebGym";
      if (ordDetails?.customerId) {
        const cus = customers.find(
          (c) => c.id === ordDetails.customerId || c.userId === ordDetails.customerId
        );
        if (cus) customerName = cus.name;
      }

      setSelectedInvoice({
        invoiceNumber: inv?.invoiceNumber || ordDetails?.invoiceNumber || (isPaid ? `HD-${orderId}` : "Chưa xuất hóa đơn"),
        orderId: orderId,
        status: ordDetails?.status || "PENDING",
        paid: isPaid,
        customerName: customerName,
        totalAmount: ordDetails?.totalAmount || 0,
        totalPaid: isPaid ? (inv?.totalPaid ?? ordDetails?.totalPaid ?? ordDetails?.totalAmount ?? 0) : (inv?.totalPaid ?? ordDetails?.totalPaid ?? 0),
        issuedDate: inv?.issuedDate || ordDetails?.createdAt || new Date().toISOString(),
        items: ordDetails?.items || []
      });
      setShowInvoiceModal(true);
    } catch (err) {
      showNotification("Lỗi khi mở hóa đơn: " + err.message, "error");
    }
  };

  // ==========================================
  // XỬ LÝ KHUYẾN MÃI
  // ==========================================
  const handleOpenAddPromo = () => {
    setEditingPromo(null);
    setPromoForm({
      id: "",
      code: "",
      description: "",
      discountType: "PERCENT",
      discountValue: 10,
      minOrderAmount: 200000,
      maxDiscount: 100000,
      startDate: "2026-01-01",
      endDate: "2026-12-31",
      usageLimit: 100,
      active: true
    });
    setShowPromoModal(true);
  };

  const handleOpenEditPromo = (promo) => {
    setEditingPromo(promo);
    setPromoForm({ ...promo });
    setShowPromoModal(true);
  };

  const handleSavePromo = (e) => {
    e.preventDefault();
    try {
      if (editingPromo) {
        promotionApi.update(editingPromo.id, promoForm);
        showNotification("Cập nhật khuyến mãi thành công!");
      } else {
        promotionApi.create(promoForm);
        showNotification("Thêm khuyến mãi mới thành công!");
      }
      setShowPromoModal(false);
      loadTabData("promotions");
    } catch (err) {
      showNotification(err.message || "Lỗi lưu khuyến mãi", "error");
    }
  };

  const handleTogglePromo = (id) => {
    try {
      promotionApi.toggleStatus(id);
      showNotification("Đã đổi trạng thái mã khuyến mãi!");
      loadTabData("promotions");
    } catch (err) {
      showNotification(err.message || "Lỗi cập nhật", "error");
    }
  };

  const handleDeletePromo = async (id) => {
    const confirmed = await showConfirm({
      title: "Xóa mã khuyến mãi",
      message: "Bạn có chắc muốn xóa mã khuyến mãi này?",
      confirmText: "Xóa",
      cancelText: "Hủy",
      danger: true
    });
    if (!confirmed) return;
    try {
      promotionApi.delete(id);
      showNotification("Đã xóa mã khuyến mãi thành công!");
      loadTabData("promotions");
    } catch (err) {
      showNotification(err.message || "Lỗi xóa", "error");
    }
  };

  // ==========================================
  // XỬ LÝ KHÁCH HÀNG & TÀI KHOẢN
  // ==========================================
  const handleDeleteCustomer = async (userId) => {
    const confirmed = await showConfirm({
      title: "Xóa hội viên",
      message: "Bạn có chắc muốn xóa hội viên này?",
      confirmText: "Xóa",
      cancelText: "Hủy",
      danger: true
    });
    if (!confirmed) return;
    try {
      await customerApi.deleteCustomer(userId);
      showNotification("Xóa hội viên thành công!");
      loadTabData("customers");
    } catch (err) {
      showNotification(err.message || "Lỗi khi xóa hội viên", "error");
    }
  };

  const handleCreateUser = async (e) => {
    e.preventDefault();
    try {
      const nameError = validateFullName(userForm.fullName);
      if (nameError) {
        showNotification(nameError, "error");
        return;
      }

      const phoneError = validatePhone(userForm.phone, { required: true });
      if (phoneError) {
        showNotification(phoneError, "error");
        return;
      }

      if (!userForm.password || userForm.password.length < 6) {
        showNotification("Mật khẩu phải từ 6 ký tự trở lên!", "error");
        return;
      }

      userApi.createUser({
        ...userForm,
        fullName: userForm.fullName.trim(),
        phone: userForm.phone.trim()
      });

      // Đồng bộ đăng ký vào database Spring Boot nếu có
      try {
        await authApi.register({
          username: userForm.username.trim(),
          password: userForm.password,
          name: userForm.fullName.trim(),
          email: userForm.email ? userForm.email.trim() : "",
          phone: userForm.phone.trim(),
          gender: userForm.gender,
          address: userForm.address,
          dateOfBirth: userForm.dateOfBirth
        });
      } catch (backendErr) {
        console.warn("Đồng bộ backend DB:", backendErr.message);
      }

      showNotification("Tạo tài khoản mới thành công!");
      setShowUserModal(false);
      setUserForm({
        username: "",
        password: "",
        fullName: "",
        email: "",
        phone: "",
        address: "",
        gender: true,
        dateOfBirth: "",
        role: "STAFF"
      });
      loadTabData("accounts");
    } catch (err) {
      showNotification(err.message || "Lỗi tạo tài khoản", "error");
    }
  };

  const handleToggleUserLock = (userId) => {
    try {
      userApi.toggleLock(userId);
      showNotification("Cập nhật trạng thái khóa/mở tài khoản thành công!");
      loadTabData("accounts");
    } catch (err) {
      showNotification(err.message || "Không thể thực hiện", "error");
    }
  };

  // ==========================================
  // RENDER TỪNG PHÂN HỆ
  // ==========================================

  // Tab 1: Dashboard
  const renderDashboard = () => (
    <div>
      <div className="admin-stats-grid">
        <div className="admin-stat-card">
          <div className="stat-icon-box green">
            <IconPayment size={24} />
          </div>
          <div className="stat-info">
            <span className="stat-value">{formatPrice(summary.totalRevenue)}</span>
            <span className="stat-label">Tổng doanh thu thanh toán</span>
          </div>
        </div>

        <div className="admin-stat-card">
          <div className="stat-icon-box purple">
            <IconProduct size={24} />
          </div>
          <div className="stat-info">
            <span className="stat-value">{formatPrice(summary.productRevenue)}</span>
            <span className="stat-label">Doanh thu sản phẩm ({summary.activeProducts}/{summary.totalProducts} SP)</span>
          </div>
        </div>

        <div className="admin-stat-card">
          <div className="stat-icon-box">
            <IconCustomers size={24} />
          </div>
          <div className="stat-info">
            <span className="stat-value">{summary.activeMembers} / {summary.totalCustomers}</span>
            <span className="stat-label">Hội viên đang active gói</span>
          </div>
        </div>

        <div className="admin-stat-card">
          <div className="stat-icon-box amber">
            <IconClock size={24} />
          </div>
          <div className="stat-info">
            <span className="stat-value">{summary.pendingOrders}</span>
            <span className="stat-label">Đơn chờ xác nhận thanh toán</span>
          </div>
        </div>
      </div>

      <AdminDashboardCharts
        analytics={dashboardAnalytics}
        onViewCustomers={() => setActiveTab("customers")}
        onViewProducts={() => setActiveTab("products")}
      />

      <div className="admin-panel-card">
        <div className="panel-header">
          <h3 className="panel-header-title">
            <IconPayment size={18} />
            Đơn hàng & Giao dịch thanh toán gần nhất
          </h3>
          <button type="button" className="btn-outline-action" onClick={() => setActiveTab("payments")}>
            Xem toàn bộ ({orders.length})
          </button>
        </div>

        <div className="table-responsive">
          <table className="admin-table">
            <thead>
              <tr>
                <th>Mã đơn</th>
                <th>Khách hàng</th>
                <th>Tổng tiền</th>
                <th>Trạng thái</th>
                <th>Thời gian</th>
                <th>Thao tác</th>
              </tr>
            </thead>
            <tbody>
              {orders.slice(0, 5).map((ord) => {
                const statusBadge = getOrderStatusBadge(ord.status);
                return (
                <tr key={ord.id}>
                  <td><strong>#{ord.id}</strong></td>
                  <td>{ord.customerId}</td>
                  <td style={{ color: "var(--color-primary)", fontWeight: 600 }}>
                    {formatPrice(ord.totalAmount)}
                  </td>
                  <td>
                    <span className={`badge ${statusBadge.className}`}>
                      {statusBadge.text}
                    </span>
                  </td>
                  <td>{ord.createdAt ? new Date(ord.createdAt).toLocaleDateString("vi-VN") : "Hôm nay"}</td>
                  <td>
                    <div className="action-btns">
                      {ord.status === "PENDING" && (
                        <button
                          type="button"
                          className="btn-icon-action"
                          title="Xác nhận thanh toán"
                          onClick={() => handleConfirmPayment(ord.id)}
                        >
                          <IconCheck size={16} color="#10b981" />
                        </button>
                      )}
                      <button
                        type="button"
                        className="btn-icon-action"
                        title="Xem hóa đơn"
                        onClick={() => handleViewInvoice(ord.id)}
                      >
                        <IconEye size={16} />
                      </button>
                    </div>
                  </td>
                </tr>
                );
              })}
              {orders.length === 0 && (
                <tr>
                  <td colSpan="6" style={{ textAlign: "center", padding: "24px", color: "var(--color-text-muted)" }}>
                    Chưa có đơn hàng nào trong hệ thống.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );

  // Tab 2: Quản lý Sản phẩm
  const renderProducts = () => {
    const normalizedSearch = normalizeVietnamese(productSearch);
    const filtered = products.filter((p) => {
      const matchSearch = !normalizedSearch || normalizeVietnamese(p.name || "").includes(normalizedSearch);
      if (productFilter === "IN_STOCK") return matchSearch && Number(p.stockQuantity) > 0;
      if (productFilter === "OUT_OF_STOCK") return matchSearch && Number(p.stockQuantity) <= 0;
      if (productFilter === "ACTIVE") return matchSearch && p.status !== false;
      if (productFilter === "INACTIVE") return matchSearch && p.status === false;
      return matchSearch;
    });

    return (
      <div className="admin-panel-card">
        <div className="panel-header">
          <div className="panel-controls">
            <div className="search-input-box">
              <span className="search-icon-pos">
                <IconSearch size={16} />
              </span>
              <input
                type="text"
                placeholder="Tìm sản phẩm theo tên..."
                value={productSearch}
                onChange={(e) => setProductSearch(e.target.value)}
              />
            </div>

            <select
              className="select-filter"
              value={productFilter}
              onChange={(e) => setProductFilter(e.target.value)}
            >
              <option value="ALL">Tất cả sản phẩm</option>
              <option value="ACTIVE">Đang kinh doanh</option>
              <option value="INACTIVE">Ngừng kinh doanh</option>
              <option value="IN_STOCK">Còn hàng tồn</option>
              <option value="OUT_OF_STOCK">Hết hàng tồn</option>
            </select>
          </div>

          <button type="button" className="btn-admin-action" onClick={handleOpenAddProduct}>
            <IconPlus size={16} />
            Thêm Sản Phẩm Mới
          </button>
        </div>

        <div className="table-responsive">
          <table className="admin-table">
            <thead>
              <tr>
                <th>Mã SP</th>
                <th>Hình ảnh</th>
                <th>Tên sản phẩm</th>
                <th>Giá bán</th>
                <th>Tồn kho</th>
                <th>Trạng thái</th>
                <th>Thao tác</th>
              </tr>
            </thead>
            <tbody>
              {filtered.map((prod) => (
                <tr key={prod.id}>
                  <td><strong>{prod.id}</strong></td>
                  <td>
                    <img
                      src={prod.imageUrl || "/images/product-whey.jpg"}
                      alt={prod.name}
                      style={{ width: "42px", height: "42px", borderRadius: "6px", objectFit: "cover" }}
                    />
                  </td>
                  <td>
                    <div style={{ fontWeight: 600 }}>{prod.name}</div>
                    <div style={{ fontSize: "12px", color: "var(--color-text-muted)" }}>{prod.description}</div>
                  </td>
                  <td style={{ fontWeight: 600, color: "var(--color-primary)" }}>{formatPrice(prod.price)}</td>
                  <td>
                    {Number(prod.stockQuantity) > 0 ? (
                      <span className="badge badge-success">{prod.stockQuantity} món</span>
                    ) : (
                      <span className="badge badge-danger">Hết hàng</span>
                    )}
                  </td>
                  <td>
                    <span className={`badge ${prod.status !== false ? "badge-info" : "badge-neutral"}`}>
                      {prod.status !== false ? "Đang bán" : "Ngừng bán"}
                    </span>
                  </td>
                  <td>
                    <div className="action-btns">
                      <button
                        type="button"
                        className="btn-icon-action"
                        title="Chỉnh sửa sản phẩm"
                        onClick={() => handleOpenEditProduct(prod)}
                      >
                        <IconEdit size={16} />
                      </button>
                      <button
                        type="button"
                        className="btn-icon-action"
                        title={prod.status !== false ? "Tạm ẩn (ngừng bán)" : "Mở bán lại"}
                        onClick={() => handleToggleProductStatus(prod)}
                      >
                        {prod.status !== false ? (
                          <IconEyeOff size={16} color="#f59e0b" />
                        ) : (
                          <IconEye size={16} color="#10b981" />
                        )}
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
              {filtered.length === 0 && (
                <tr>
                  <td colSpan="7" style={{ textAlign: "center", padding: "30px", color: "var(--color-text-muted)" }}>
                    Không tìm thấy sản phẩm nào phù hợp.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </div>
    );
  };

  // Tab 3: Quản lý Gói tập
  const renderPackages = () => {
    const filtered = packages.filter((pkg) =>
      (pkg.name || "").toLowerCase().includes(packageSearch.toLowerCase())
    );

    return (
      <div className="admin-panel-card">
        <div className="panel-header">
          <div className="panel-controls">
            <div className="search-input-box">
              <span className="search-icon-pos">
                <IconSearch size={16} />
              </span>
              <input
                type="text"
                placeholder="Tìm gói tập theo tên..."
                value={packageSearch}
                onChange={(e) => setPackageSearch(e.target.value)}
              />
            </div>
          </div>

          <button type="button" className="btn-admin-action" onClick={handleOpenAddPackage}>
            <IconPlus size={16} />
            Tạo Gói Tập Mới
          </button>
        </div>

        <div className="table-responsive">
          <table className="admin-table">
            <thead>
              <tr>
                <th>Mã gói</th>
                <th>Tên gói tập</th>
                <th>Thời hạn</th>
                <th>Giá niêm yết</th>
                <th>Phân loại</th>
                <th>Trạng thái</th>
                <th>Thao tác</th>
              </tr>
            </thead>
            <tbody>
              {filtered.map((pkg) => {
                const isVip = typeof pkg.isVip === "function" ? pkg.isVip() : pkg.price >= 3000000;
                return (
                  <tr key={pkg.id}>
                    <td><strong>{pkg.id}</strong></td>
                    <td>
                      <div style={{ fontWeight: 600 }}>{pkg.name}</div>
                      <div style={{ fontSize: "12px", color: "var(--color-text-muted)" }}>{pkg.description}</div>
                    </td>
                    <td>{pkg.durationInDays} ngày (~{Math.round(pkg.durationInDays / 30)} tháng)</td>
                    <td style={{ fontWeight: 600, color: "var(--color-primary)" }}>{formatPrice(pkg.price)}</td>
                    <td>
                      <span className={`badge ${isVip ? "badge-warning" : "badge-info"}`}>
                        {isVip ? "GÓI VIP" : "TIÊU CHUẨN"}
                      </span>
                    </td>
                    <td>
                      <span className={`badge ${pkg.status ? "badge-success" : "badge-neutral"}`}>
                        {pkg.status ? "Đang mở" : "Tạm khóa"}
                      </span>
                    </td>
                    <td>
                      <div className="action-btns">
                        <button
                          type="button"
                          className="btn-icon-action"
                          title={pkg.status ? "Tạm ngưng gói" : "Kích hoạt lại"}
                          onClick={() => handleTogglePackageStatus(pkg)}
                        >
                          <IconCheck size={16} color={pkg.status ? "#10b981" : "#94a3b8"} />
                        </button>
                        <button
                          type="button"
                          className="btn-icon-action"
                          title="Sửa thông tin gói"
                          onClick={() => handleOpenEditPackage(pkg)}
                        >
                          <IconEdit size={16} />
                        </button>
                      </div>
                    </td>
                  </tr>
                );
              })}
              {filtered.length === 0 && (
                <tr>
                  <td colSpan="7" style={{ textAlign: "center", padding: "30px", color: "var(--color-text-muted)" }}>
                    Không có gói tập nào phù hợp.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </div>
    );
  };

  // Tab 4: Quản lý Thanh toán & Đơn hàng
  const renderPayments = () => {
    const filtered = orders.filter((ord) => {
      const matchSearch =
        (ord.id || "").toLowerCase().includes(orderSearch.toLowerCase()) ||
        (ord.customerId || "").toLowerCase().includes(orderSearch.toLowerCase());
      if (orderStatusFilter === "ALL") return matchSearch;
      return matchSearch && ord.status === orderStatusFilter;
    });

    return (
      <div className="admin-panel-card">
        <div className="panel-header">
          <div className="panel-controls">
            <div className="search-input-box">
              <span className="search-icon-pos">
                <IconSearch size={16} />
              </span>
              <input
                type="text"
                placeholder="Tìm mã đơn hoặc khách..."
                value={orderSearch}
                onChange={(e) => setOrderSearch(e.target.value)}
              />
            </div>

            <select
              className="select-filter"
              value={orderStatusFilter}
              onChange={(e) => setOrderStatusFilter(e.target.value)}
            >
              <option value="ALL">Tất cả trạng thái</option>
              <option value="PENDING">Chờ thanh toán</option>
              <option value="COMPLETED">Đã thanh toán</option>
              <option value="CANCELLED">Đã hủy</option>
            </select>
          </div>

          <button type="button" className="btn-outline-action" onClick={() => loadTabData("payments")}>
            <IconRefresh size={16} />
            Đồng bộ dữ liệu
          </button>
        </div>

        <div className="table-responsive">
          <table className="admin-table">
            <thead>
              <tr>
                <th>Mã đơn hàng</th>
                <th>Mã khách</th>
                <th>Số món</th>
                <th>Tổng thanh toán</th>
                <th>Trạng thái đơn</th>
                <th>Ngày tạo</th>
                <th>Thao tác quản trị</th>
              </tr>
            </thead>
            <tbody>
              {filtered.map((ord) => {
                const statusBadge = getOrderStatusBadge(ord.status);
                return (
                <tr key={ord.id}>
                  <td><strong>#{ord.id}</strong></td>
                  <td>{ord.customerId}</td>
                  <td>{ord.items ? ord.items.length : 1} mục</td>
                  <td style={{ fontWeight: 700, color: "var(--color-primary)" }}>{formatPrice(ord.totalAmount)}</td>
                  <td>
                    <span className={`badge ${statusBadge.className}`}>
                      {statusBadge.text}
                    </span>
                  </td>
                  <td>{ord.createdAt ? new Date(ord.createdAt).toLocaleDateString("vi-VN") : "Hôm nay"}</td>
                  <td>
                    <div className="action-btns">
                      {ord.status === "PENDING" && (
                        <button
                          type="button"
                          className="btn-icon-action"
                          style={{ borderColor: "#a7f3d0", color: "#059669" }}
                          title="Xác nhận thanh toán"
                          onClick={() => handleConfirmPayment(ord.id)}
                        >
                          <IconCheck size={16} />
                        </button>
                      )}
                      {ord.status === "PENDING" && (
                        <button
                          type="button"
                          className="btn-icon-action delete"
                          title="Hủy đơn hàng này"
                          onClick={() => handleCancelOrder(ord.id)}
                        >
                          <IconX size={16} />
                        </button>
                      )}
                      <button
                        type="button"
                        className="btn-icon-action"
                        title="Xem hóa đơn điện tử"
                        onClick={() => handleViewInvoice(ord.id)}
                      >
                        <IconEye size={16} />
                      </button>
                    </div>
                  </td>
                </tr>
                );
              })}
              {filtered.length === 0 && (
                <tr>
                  <td colSpan="7" style={{ textAlign: "center", padding: "30px", color: "var(--color-text-muted)" }}>
                    Không tìm thấy đơn hàng hoặc giao dịch nào.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </div>
    );
  };

  // Tab 5: Quản lý Khuyến mãi (Promotion)
  const renderPromotions = () => {
    const filtered = promotions.filter((p) =>
      (p.code || "").toLowerCase().includes(promoSearch.toLowerCase()) ||
      (p.description || "").toLowerCase().includes(promoSearch.toLowerCase())
    );

    return (
      <div className="admin-panel-card">
        <div className="panel-header">
          <div className="panel-controls">
            <div className="search-input-box">
              <span className="search-icon-pos">
                <IconSearch size={16} />
              </span>
              <input
                type="text"
                placeholder="Tìm mã hoặc nội dung khuyến mãi..."
                value={promoSearch}
                onChange={(e) => setPromoSearch(e.target.value)}
              />
            </div>
          </div>

          <button type="button" className="btn-admin-action" onClick={handleOpenAddPromo}>
            <IconPlus size={16} />
            Tạo Mã Khuyến Mãi Mới
          </button>
        </div>

        <div className="table-responsive">
          <table className="admin-table">
            <thead>
              <tr>
                <th>Mã Voucher</th>
                <th>Nội dung chương trình</th>
                <th>Mức giảm</th>
                <th>Đơn tối thiểu</th>
                <th>Thời hạn áp dụng</th>
                <th>Trạng thái</th>
                <th>Thao tác</th>
              </tr>
            </thead>
            <tbody>
              {filtered.map((pr) => (
                <tr key={pr.id}>
                  <td><strong style={{ color: "var(--color-primary)", letterSpacing: "0.5px" }}>{pr.code}</strong></td>
                  <td>{pr.description}</td>
                  <td style={{ fontWeight: 600 }}>
                    {pr.discountType === "PERCENT" ? `${pr.discountValue}%` : formatPrice(pr.discountValue)}
                  </td>
                  <td>{pr.minOrderAmount ? formatPrice(pr.minOrderAmount) : "Không giới hạn"}</td>
                  <td style={{ fontSize: "13px" }}>{pr.startDate} → {pr.endDate}</td>
                  <td>
                    <span className={`badge ${pr.active ? "badge-success" : "badge-neutral"}`}>
                      {pr.active ? "Đang áp dụng" : "Đã tạm dừng"}
                    </span>
                  </td>
                  <td>
                    <div className="action-btns">
                      <button
                        type="button"
                        className="btn-icon-action"
                        title={pr.active ? "Tạm dừng mã" : "Kích hoạt mã"}
                        onClick={() => handleTogglePromo(pr.id)}
                      >
                        <IconCheck size={16} color={pr.active ? "#10b981" : "#94a3b8"} />
                      </button>
                      <button
                        type="button"
                        className="btn-icon-action"
                        title="Chỉnh sửa mã"
                        onClick={() => handleOpenEditPromo(pr)}
                      >
                        <IconEdit size={16} />
                      </button>
                      <button
                        type="button"
                        className="btn-icon-action delete"
                        title="Xóa mã khuyến mãi"
                        onClick={() => handleDeletePromo(pr.id)}
                      >
                        <IconTrash size={16} />
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
              {filtered.length === 0 && (
                <tr>
                  <td colSpan="7" style={{ textAlign: "center", padding: "30px", color: "var(--color-text-muted)" }}>
                    Chưa có mã khuyến mãi nào phù hợp.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </div>
    );
  };

  // Tab 6: Quản lý Khách hàng
  const renderCustomers = () => {
    const filtered = customers.filter(
      (c) =>
        (c.name || "").toLowerCase().includes(customerSearch.toLowerCase()) ||
        (c.phone || "").includes(customerSearch) ||
        (c.userId || "").toLowerCase().includes(customerSearch.toLowerCase()) ||
        (c.id || "").toLowerCase().includes(customerSearch.toLowerCase()) ||
        (c.packageName || "").toLowerCase().includes(customerSearch.toLowerCase())
    );

    return (
      <div className="admin-panel-card">
        <div className="panel-header">
          <div className="panel-controls">
            <div className="search-input-box">
              <span className="search-icon-pos">
                <IconSearch size={16} />
              </span>
              <input
                type="text"
                placeholder="Tìm theo tên, SĐT, mã khách hoặc gói tập..."
                value={customerSearch}
                onChange={(e) => setCustomerSearch(e.target.value)}
              />
            </div>
          </div>

          <button type="button" className="btn-outline-action" onClick={() => loadTabData("customers")}>
            <IconRefresh size={16} />
            Làm mới danh sách
          </button>
        </div>

        <div className="table-responsive">
          <table className="admin-table">
            <thead>
              <tr>
                <th>Mã hội viên</th>
                <th>Họ và tên</th>
                <th>Số điện thoại</th>
                <th>Giới tính</th>
                <th>Gói tập hiện tại & Hạn dùng</th>
                <th>Ngày sinh</th>
                <th>Địa chỉ</th>
                <th>Thao tác</th>
              </tr>
            </thead>
            <tbody>
              {filtered.map((cus) => {
                const daysLeft = cus.daysRemaining !== null && cus.daysRemaining !== undefined
                  ? cus.daysRemaining
                  : (cus.endDate ? Math.max(0, Math.ceil((new Date(cus.endDate) - new Date()) / (1000 * 60 * 60 * 24))) : null);

                const hasActivePkg = cus.packageName && (cus.subscriptionStatus === "ACTIVE" || (daysLeft && daysLeft > 0));

                return (
                  <tr key={cus.id}>
                    <td><strong>{cus.id}</strong></td>
                    <td style={{ fontWeight: 600 }}>{cus.name}</td>
                    <td>{cus.phone || "Chưa cập nhật"}</td>
                    <td>{cus.gender ? "Nam" : "Nữ"}</td>
                    <td>
                      {hasActivePkg ? (
                        <div style={{ display: "flex", flexDirection: "column", gap: "4px" }}>
                          <div style={{ display: "flex", alignItems: "center", gap: "6px" }}>
                            <IconPackage size={15} color="var(--color-primary)" />
                            <strong style={{ color: "var(--color-primary)", fontSize: "13px" }}>
                              {cus.packageName}
                            </strong>
                          </div>
                          <div style={{ display: "flex", alignItems: "center", gap: "6px", flexWrap: "wrap" }}>
                            <span
                              className={`badge ${
                                daysLeft > 7
                                  ? "badge-success"
                                  : daysLeft > 0
                                  ? "badge-warning"
                                  : "badge-danger"
                              }`}
                              style={{ fontSize: "11px", padding: "2px 8px", fontWeight: 700 }}
                            >
                              <IconClock size={11} style={{ marginRight: "3px", verticalAlign: "middle" }} />
                              {daysLeft > 0 ? `Còn ${daysLeft} ngày` : "Đã hết hạn"}
                            </span>
                            {cus.endDate && (
                              <span style={{ fontSize: "11px", color: "var(--color-text-secondary)" }}>
                                (Đến {new Date(cus.endDate).toLocaleDateString("vi-VN")})
                              </span>
                            )}
                          </div>
                        </div>
                      ) : (
                        <span className="badge" style={{ background: "#f1f5f9", color: "#64748b", fontSize: "12px", padding: "3px 8px" }}>
                          Chưa có gói tập
                        </span>
                      )}
                    </td>
                    <td>{cus.dateOfBirth || "Chưa cập nhật"}</td>
                    <td style={{ fontSize: "13px" }}>{cus.address || "Chưa cập nhật"}</td>
                    <td>
                      <button
                        type="button"
                        className="btn-icon-action delete"
                        title="Xóa thông tin hội viên"
                        onClick={() => handleDeleteCustomer(cus.userId)}
                      >
                        <IconTrash size={16} />
                      </button>
                    </td>
                  </tr>
                );
              })}
              {filtered.length === 0 && (
                <tr>
                  <td colSpan="8" style={{ textAlign: "center", padding: "30px", color: "var(--color-text-muted)" }}>
                    Không tìm thấy hội viên nào trong danh sách.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </div>
    );
  };

  // Tab 7: Quản lý Tài khoản
  const renderAccounts = () => {
    const filtered = users.filter(
      (u) =>
        (u.username || "").toLowerCase().includes(userSearch.toLowerCase()) ||
        (u.fullName || "").toLowerCase().includes(userSearch.toLowerCase()) ||
        (u.email || "").toLowerCase().includes(userSearch.toLowerCase())
    );

    return (
      <div className="admin-panel-card">
        <div className="panel-header">
          <div className="panel-controls">
            <div className="search-input-box">
              <span className="search-icon-pos">
                <IconSearch size={16} />
              </span>
              <input
                type="text"
                placeholder="Tìm tài khoản theo username/email..."
                value={userSearch}
                onChange={(e) => setUserSearch(e.target.value)}
              />
            </div>
          </div>

          <button
            type="button"
            className="btn-admin-action"
            onClick={() => {
              setUserForm({
                username: "",
                password: "",
                fullName: "",
                email: "",
                phone: "",
                address: "",
                gender: true,
                dateOfBirth: "",
                role: "STAFF"
              });
              setShowUserModal(true);
            }}
          >
            <IconPlus size={16} />
            Thêm Tài Khoản Nhân Viên / Admin
          </button>
        </div>

        <div className="table-responsive">
          <table className="admin-table">
            <thead>
              <tr>
                <th>Tên đăng nhập</th>
                <th>Họ và tên</th>
                <th>Email</th>
                <th>Vai trò phân quyền</th>
                <th>Trạng thái</th>
                <th>Thao tác</th>
              </tr>
            </thead>
            <tbody>
              {filtered.map((usr) => (
                <tr key={usr.id}>
                  <td><strong>{usr.username}</strong></td>
                  <td>{usr.fullName}</td>
                  <td>{usr.email || "—"}</td>
                  <td>
                    <span
                      className={`badge ${
                        usr.role === "ADMIN"
                          ? "badge-danger"
                          : usr.role === "STAFF"
                          ? "badge-info"
                          : "badge-neutral"
                      }`}
                    >
                      {usr.role}
                    </span>
                  </td>
                  <td>
                    <span className={`badge ${usr.status === "ACTIVE" ? "badge-success" : "badge-danger"}`}>
                      {usr.status === "ACTIVE" ? "Hoạt động" : "Đã khóa"}
                    </span>
                  </td>
                  <td>
                    <div className="action-btns">
                      {usr.username !== "admin" && (
                        <button
                          type="button"
                          className="btn-icon-action"
                          title={usr.status === "ACTIVE" ? "Khóa tài khoản" : "Mở khóa tài khoản"}
                          onClick={() => handleToggleUserLock(usr.id)}
                        >
                          <IconCheck size={16} color={usr.status === "ACTIVE" ? "#ef4444" : "#10b981"} />
                        </button>
                      )}
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    );
  };

  const getTabTitle = () => {
    switch (activeTab) {
      case "products":
        return { title: "Quản Lý Sản Phẩm", desc: "Danh mục sản phẩm & tồn kho" };
      case "packages":
        return { title: "Quản Lý Gói Tập", desc: "Bảng giá & thời hạn gói tập" };
      case "payments":
        return { title: "Thanh Toán & Đơn Hàng", desc: "Duyệt giao dịch & tra cứu hóa đơn" };
      case "promotions":
        return { title: "Khuyến Mãi", desc: "Mã giảm giá & voucher" };
      case "customers":
        return { title: "Khách Hàng & Hội Viên", desc: "Hồ sơ & gói tập hội viên" };
      case "accounts":
        return { title: "Tài Khoản & Phân Quyền", desc: "Tài khoản nhân viên, Admin & hội viên" };
      case "password":
        return { title: "Đổi Mật Khẩu", desc: "Cập nhật mật khẩu tài khoản quản trị" };
      default:
        return { title: "Tổng Quan Hệ Thống", desc: "Số liệu kinh doanh & giao dịch" };
    }
  };

  const tabInfo = getTabTitle();

  return (
    <div style={{ display: "flex", minHeight: "100vh", backgroundColor: "transparent" }}>
      {/* 1. Sidebar bên trái chuẩn nét */}
      <AdminLeftSidebar
        adminTab={activeTab}
        onSelectTab={setActiveTab}
        onNavigateToCustomer={() => onNavigate("home")}
      />

      {/* 2. Khu vực nội dung Quản trị */}
      <div className="admin-layout-wrapper" style={{ flex: 1 }}>
        <div className="admin-content">
          {/* Header */}
          <div className="admin-top-bar">
            <div className="admin-title-wrap">
              <h1>{tabInfo.title}</h1>
              <p>{tabInfo.desc}</p>
            </div>

            <div className="admin-actions-wrap">
              <button
                type="button"
                className={activeTab === "password" ? "btn-admin-action" : "btn-outline-action"}
                onClick={() => setActiveTab("password")}
              >
                <IconAccounts size={16} />
                Đổi mật khẩu
              </button>

              <button
                type="button"
                className="btn-outline-action"
                onClick={() => loadTabData(activeTab)}
                title="Làm mới dữ liệu"
              >
                <IconRefresh size={16} />
                Làm mới
              </button>
            </div>
          </div>

          {/* Nội dung tab */}
          {loading ? (
            <div className="status-box loading-box">Đang tải dữ liệu...</div>
          ) : (
            <>
              {activeTab === "dashboard" && renderDashboard()}
              {activeTab === "products" && renderProducts()}
              {activeTab === "packages" && renderPackages()}
              {activeTab === "payments" && renderPayments()}
              {activeTab === "promotions" && renderPromotions()}
              {activeTab === "customers" && renderCustomers()}
              {activeTab === "accounts" && renderAccounts()}
              {activeTab === "password" && <ChangePasswordCard userId={user?.userId || user?.id} />}
            </>
          )}
        </div>
      </div>

      {/* MODAL: SẢN PHẨM */}
      {showProductModal && (
        <div className="modal-overlay">
          <div className="modal-card">
            <div className="modal-header">
              <h3>{editingProduct ? "Chỉnh Sửa Sản Phẩm" : "Thêm Sản Phẩm Mới"}</h3>
              <button type="button" className="modal-close-btn" onClick={() => setShowProductModal(false)}>
                <IconX size={18} />
              </button>
            </div>

            <form onSubmit={handleSaveProduct}>
              <div className="modal-body">
                <div className="form-group">
                  <label>Tên sản phẩm (*)</label>
                  <input
                    type="text"
                    required
                    className="form-control"
                    placeholder="Ví dụ: Whey Gold Standard 5lbs"
                    value={productForm.name}
                    onChange={(e) => setProductForm({ ...productForm, name: e.target.value })}
                  />
                </div>

                <div className="form-row">
                  <div className="form-group">
                    <label>Giá bán (VNĐ) (*)</label>
                    <input
                      type="number"
                      required
                      min="0"
                      className="form-control"
                      placeholder="1650000"
                      value={productForm.price}
                      onChange={(e) => setProductForm({ ...productForm, price: e.target.value })}
                    />
                  </div>

                  <div className="form-group">
                    <label>Số lượng tồn kho (*)</label>
                    <input
                      type="number"
                      required
                      min="0"
                      className="form-control"
                      placeholder="50"
                      value={productForm.stockQuantity}
                      onChange={(e) => setProductForm({ ...productForm, stockQuantity: e.target.value })}
                    />
                  </div>
                </div>

                <div className="form-group">
                  <label style={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
                    <span>Hình ảnh sản phẩm</span>
                    <span style={{ fontSize: "12px", color: "var(--color-text-secondary)" }}>URL hoặc tải tệp từ máy</span>
                  </label>
                  <div style={{ display: "flex", gap: "8px", marginBottom: "8px" }}>
                    <input
                      type="text"
                      className="form-control"
                      placeholder="URL hình ảnh (https://...)"
                      value={productForm.imageUrl}
                      onChange={(e) => setProductForm({ ...productForm, imageUrl: e.target.value })}
                    />
                    <label
                      htmlFor="productImageUploadInput"
                      className="btn-outline-action"
                      style={{
                        display: "inline-flex",
                        alignItems: "center",
                        gap: "6px",
                        whiteSpace: "nowrap",
                        cursor: "pointer",
                        padding: "8px 14px",
                        fontWeight: 500
                      }}
                      title="Chọn ảnh từ máy tính"
                    >
                      <IconUpload size={16} />
                      Tải ảnh lên
                    </label>
                    <input
                      id="productImageUploadInput"
                      type="file"
                      accept="image/*"
                      style={{ display: "none" }}
                      onChange={handleProductFileChange}
                    />
                  </div>

                  {/* Khu vực xem trước hình ảnh */}
                  {productForm.imageUrl ? (
                    <div style={{ display: "flex", alignItems: "center", gap: "12px", padding: "8px 12px", background: "#f8fafc", borderRadius: "8px", border: "1px solid var(--color-border)" }}>
                      <img
                        src={productForm.imageUrl}
                        alt="Xem trước"
                        style={{ width: "50px", height: "50px", objectFit: "cover", borderRadius: "6px", border: "1px solid var(--color-border)" }}
                        onError={(e) => { e.target.style.display = "none"; }}
                      />
                      <div style={{ fontSize: "12px", flex: 1, color: "var(--color-text-secondary)", overflow: "hidden", textOverflow: "ellipsis", whiteSpace: "nowrap" }}>
                        Đã chọn ảnh (Xem trước thành công)
                      </div>
                      <button
                        type="button"
                        style={{ color: "var(--color-danger)", fontSize: "12px", padding: "4px 8px" }}
                        onClick={() => setProductForm({ ...productForm, imageUrl: "" })}
                      >
                        Xóa ảnh
                      </button>
                    </div>
                  ) : (
                    <div style={{ display: "flex", alignItems: "center", gap: "8px", fontSize: "12px", color: "var(--color-text-muted)", padding: "6px 0" }}>
                      <IconImage size={16} /> Chưa chọn ảnh (Bạn có thể dán link URL hoặc bấm Tải ảnh lên)
                    </div>
                  )}
                </div>

                <div className="form-group">
                  <label>Mô tả chi tiết</label>
                  <textarea
                    rows="3"
                    className="form-control"
                    placeholder="Mô tả công dụng, hương vị, xuất xứ..."
                    value={productForm.description}
                    onChange={(e) => setProductForm({ ...productForm, description: e.target.value })}
                  />
                </div>
              </div>

              <div className="modal-footer">
                <button type="button" className="btn-outline-action" onClick={() => setShowProductModal(false)}>
                  Hủy bỏ
                </button>
                <button type="submit" className="btn-admin-action">
                  Lưu Thông Tin
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* MODAL: GÓI TẬP */}
      {showPackageModal && (
        <div className="modal-overlay">
          <div className="modal-card">
            <div className="modal-header">
              <h3>{editingPackage ? "Chỉnh Sửa Gói Tập" : "Tạo Gói Tập Gym Mới"}</h3>
              <button type="button" className="modal-close-btn" onClick={() => setShowPackageModal(false)}>
                <IconX size={18} />
              </button>
            </div>

            <form onSubmit={handleSavePackage}>
              <div className="modal-body">
                <div className="form-group">
                  <label>Tên gói tập (*)</label>
                  <input
                    type="text"
                    required
                    className="form-control"
                    placeholder="Ví dụ: Gói Tập 6 Tháng (VIP)"
                    value={packageForm.name}
                    onChange={(e) => setPackageForm({ ...packageForm, name: e.target.value })}
                  />
                </div>

                <div className="form-row">
                  <div className="form-group">
                    <label>Thời hạn (Số ngày) (*)</label>
                    <input
                      type="number"
                      required
                      min="1"
                      className="form-control"
                      placeholder="180"
                      value={packageForm.durationInDays}
                      onChange={(e) => setPackageForm({ ...packageForm, durationInDays: e.target.value })}
                    />
                  </div>

                  <div className="form-group">
                    <label>Giá gói (VNĐ) (*)</label>
                    <input
                      type="number"
                      required
                      min="0"
                      className="form-control"
                      placeholder="2200000"
                      value={packageForm.price}
                      onChange={(e) => setPackageForm({ ...packageForm, price: e.target.value })}
                    />
                  </div>
                </div>

                <div className="form-group">
                  <label>Mô tả quyền lợi gói tập</label>
                  <textarea
                    rows="3"
                    className="form-control"
                    placeholder="Bao gồm xông hơi, đo InBody, kèm HLV..."
                    value={packageForm.description}
                    onChange={(e) => setPackageForm({ ...packageForm, description: e.target.value })}
                  />
                </div>
              </div>

              <div className="modal-footer">
                <button type="button" className="btn-outline-action" onClick={() => setShowPackageModal(false)}>
                  Hủy bỏ
                </button>
                <button type="submit" className="btn-admin-action">
                  Lưu Gói Tập
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* MODAL: KHUYẾN MÃI (PROMOTION) */}
      {showPromoModal && (
        <div className="modal-overlay">
          <div className="modal-card">
            <div className="modal-header">
              <h3>{editingPromo ? "Chỉnh Sửa Mã Khuyến Mãi" : "Tạo Mã Khuyến Mãi Mới"}</h3>
              <button type="button" className="modal-close-btn" onClick={() => setShowPromoModal(false)}>
                <IconX size={18} />
              </button>
            </div>

            <form onSubmit={handleSavePromo}>
              <div className="modal-body">
                <div className="form-group">
                  <label>Mã Khuyến Mãi (Code) (*)</label>
                  <input
                    type="text"
                    required
                    style={{ textTransform: "uppercase" }}
                    className="form-control"
                    placeholder="Ví dụ: SUMMER2026"
                    value={promoForm.code}
                    onChange={(e) => setPromoForm({ ...promoForm, code: e.target.value })}
                  />
                </div>

                <div className="form-group">
                  <label>Mô tả khuyến mãi (*)</label>
                  <input
                    type="text"
                    required
                    className="form-control"
                    placeholder="Giảm 10% khi đăng ký gói tập từ 500k"
                    value={promoForm.description}
                    onChange={(e) => setPromoForm({ ...promoForm, description: e.target.value })}
                  />
                </div>

                <div className="form-row">
                  <div className="form-group">
                    <label>Loại giảm giá</label>
                    <select
                      className="form-control"
                      value={promoForm.discountType}
                      onChange={(e) => setPromoForm({ ...promoForm, discountType: e.target.value })}
                    >
                      <option value="PERCENT">Giảm theo tỷ lệ %</option>
                      <option value="FIXED">Giảm số tiền cố định (VNĐ)</option>
                    </select>
                  </div>

                  <div className="form-group">
                    <label>Giá trị giảm (*)</label>
                    <input
                      type="number"
                      required
                      min="1"
                      className="form-control"
                      placeholder={promoForm.discountType === "PERCENT" ? "10" : "50000"}
                      value={promoForm.discountValue}
                      onChange={(e) => setPromoForm({ ...promoForm, discountValue: e.target.value })}
                    />
                  </div>
                </div>

                <div className="form-row">
                  <div className="form-group">
                    <label>Đơn tối thiểu (VNĐ)</label>
                    <input
                      type="number"
                      min="0"
                      className="form-control"
                      value={promoForm.minOrderAmount}
                      onChange={(e) => setPromoForm({ ...promoForm, minOrderAmount: e.target.value })}
                    />
                  </div>

                  <div className="form-group">
                    <label>Giảm tối đa (VNĐ)</label>
                    <input
                      type="number"
                      min="0"
                      className="form-control"
                      value={promoForm.maxDiscount}
                      onChange={(e) => setPromoForm({ ...promoForm, maxDiscount: e.target.value })}
                    />
                  </div>
                </div>
              </div>

              <div className="modal-footer">
                <button type="button" className="btn-outline-action" onClick={() => setShowPromoModal(false)}>
                  Hủy bỏ
                </button>
                <button type="submit" className="btn-admin-action">
                  Lưu Mã Khuyến Mãi
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* MODAL: XEM HÓA ĐƠN CHI TIẾT */}
      {showInvoiceModal && selectedInvoice && (
        <div className="modal-overlay">
          <div className="modal-card" style={{ maxWidth: "650px" }}>
            <div className="modal-header">
              <h3>Hóa Đơn Điện Tử WebGym</h3>
              <button type="button" className="modal-close-btn" onClick={() => setShowInvoiceModal(false)}>
                <IconX size={18} />
              </button>
            </div>

            <div className="modal-body" style={{ lineHeight: "1.7" }}>
              <div style={{ textAlign: "center", marginBottom: "16px" }}>
                <div style={{ fontWeight: 800, fontSize: "1.2rem", color: "var(--color-primary)", letterSpacing: "0.5px" }}>
                  TRUNG TÂM THỂ DỤC THỂ HÌNH WEBGYM
                </div>
                <div style={{ fontSize: "13px", color: "var(--color-text-secondary)" }}>
                  Mã số thuế: 0312984572 • Hotline: 1900 6868 • Địa chỉ: 123 Lê Duẩn, Q.1, TP.HCM
                </div>
              </div>

              <div style={{ borderTop: "1px dashed var(--color-border)", borderBottom: "1px dashed var(--color-border)", padding: "12px 0", margin: "12px 0", display: "grid", gridTemplateColumns: "1fr 1fr", gap: "8px", fontSize: "13px" }}>
                <div><strong>Số hóa đơn:</strong> {selectedInvoice.invoiceNumber}</div>
                <div><strong>Mã đơn hàng:</strong> #{selectedInvoice.orderId}</div>
                <div><strong>Khách hàng:</strong> {selectedInvoice.customerName || "Hội viên WebGym"}</div>
                <div><strong>Ngày xuất:</strong> {selectedInvoice.issuedDate ? new Date(selectedInvoice.issuedDate).toLocaleString("vi-VN") : "Hôm nay"}</div>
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

              {/* BẢNG CHI TIẾT MẶT HÀNG / GÓI TẬP */}
              <div style={{ marginTop: "16px" }}>
                <h4 style={{ fontSize: "14px", fontWeight: 700, marginBottom: "8px", color: "var(--color-text-main)" }}>
                  Chi Tiết Mặt Hàng & Dịch Vụ:
                </h4>
                {selectedInvoice.items && selectedInvoice.items.length > 0 ? (
                  <table className="admin-table" style={{ fontSize: "13px" }}>
                    <thead>
                      <tr>
                        <th style={{ width: "40px" }}>STT</th>
                        <th>Tên sản phẩm / Gói tập</th>
                        <th style={{ width: "80px", textAlign: "center" }}>Số lượng</th>
                        <th style={{ width: "110px", textAlign: "right" }}>Đơn giá</th>
                        <th style={{ width: "120px", textAlign: "right" }}>Thành tiền</th>
                      </tr>
                    </thead>
                    <tbody>
                      {selectedInvoice.items.map((item, idx) => {
                        let name = item.productId || item.packageId || "Mặt hàng";
                        if (item.productId) {
                          const p = products.find((x) => x.id === item.productId);
                          if (p) name = p.name;
                        } else if (item.packageId) {
                          const pk = packages.find((x) => x.id === item.packageId);
                          if (pk) name = pk.name;
                        }
                        const itemSubtotal = (item.price || 0) * (item.quantity || 1);
                        return (
                          <tr key={item.id || idx}>
                            <td>{idx + 1}</td>
                            <td>
                              <strong>{name}</strong>
                              <div style={{ fontSize: "11px", color: "var(--color-text-muted)" }}>
                                {item.packageId ? "Gói tập thể hình" : "Thực phẩm / Phụ kiện"}
                              </div>
                            </td>
                            <td style={{ textAlign: "center" }}>{item.quantity || 1}</td>
                            <td style={{ textAlign: "right" }}>{formatPrice(item.price)}</td>
                            <td style={{ textAlign: "right", fontWeight: 600 }}>{formatPrice(itemSubtotal)}</td>
                          </tr>
                        );
                      })}
                    </tbody>
                  </table>
                ) : (
                  <div style={{ padding: "12px", background: "#f8fafc", borderRadius: "6px", fontSize: "13px", color: "var(--color-text-secondary)", textAlign: "center" }}>
                    Dịch vụ thẻ hội viên thể hình / Gói tập trực tuyến
                  </div>
                )}
              </div>

              <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", fontSize: "1.15rem", fontWeight: 800, color: "var(--color-primary)", marginTop: "18px", paddingTop: "12px", borderTop: "2px solid var(--color-primary)" }}>
                <span>Tổng tiền đã thu:</span>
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

      {/* MODAL: THÊM TÀI KHOẢN MỚI */}
      {showUserModal && (
        <div className="modal-overlay">
          <div className="modal-card" style={{ maxWidth: "560px" }}>
            <div className="modal-header">
              <h3>Thêm Tài Khoản Hệ Thống</h3>
              <button type="button" className="modal-close-btn" onClick={() => setShowUserModal(false)}>
                <IconX size={18} />
              </button>
            </div>

            <form onSubmit={handleCreateUser}>
              <div className="modal-body">
                <div className="form-row">
                  <div className="form-group">
                    <label>Tên đăng nhập (*)</label>
                    <input
                      type="text"
                      required
                      className="form-control"
                      placeholder="ví dụ: hlv_tuan"
                      value={userForm.username}
                      onChange={(e) => setUserForm({ ...userForm, username: e.target.value })}
                    />
                  </div>

                  <div className="form-group">
                    <label>Mật khẩu khởi tạo (*)</label>
                    <input
                      type="password"
                      required
                      className="form-control"
                      placeholder="Tối thiểu 6 ký tự..."
                      value={userForm.password}
                      onChange={(e) => setUserForm({ ...userForm, password: e.target.value })}
                    />
                  </div>
                </div>

                <div className="form-row">
                  <div className="form-group">
                    <label>Họ và tên (*)</label>
                    <input
                      type="text"
                      required
                      className="form-control"
                      placeholder="Nguyễn Văn Tuấn"
                      value={userForm.fullName}
                      onChange={(e) => setUserForm({ ...userForm, fullName: e.target.value })}
                    />
                  </div>

                  <div className="form-group">
                    <label>Số điện thoại (*)</label>
                    <input
                      type="text"
                      required
                      className="form-control"
                      placeholder="0912345678"
                      value={userForm.phone}
                      onChange={(e) => setUserForm({ ...userForm, phone: e.target.value })}
                    />
                  </div>
                </div>

                <div className="form-row">
                  <div className="form-group">
                    <label>Email</label>
                    <input
                      type="email"
                      className="form-control"
                      placeholder="tuan.hlv@webgym.vn"
                      value={userForm.email}
                      onChange={(e) => setUserForm({ ...userForm, email: e.target.value })}
                    />
                  </div>

                  <div className="form-group">
                    <label>Vai trò phân quyền</label>
                    <select
                      className="form-control"
                      value={userForm.role}
                      onChange={(e) => setUserForm({ ...userForm, role: e.target.value })}
                    >
                      <option value="STAFF">Nhân viên / Huấn luyện viên (STAFF)</option>
                      <option value="ADMIN">Quản trị viên cấp cao (ADMIN)</option>
                      <option value="CUSTOMER">Hội viên khách hàng (CUSTOMER)</option>
                    </select>
                  </div>
                </div>

                <div className="form-row">
                  <div className="form-group">
                    <label>Ngày sinh</label>
                    <input
                      type="date"
                      className="form-control"
                      value={userForm.dateOfBirth}
                      onChange={(e) => setUserForm({ ...userForm, dateOfBirth: e.target.value })}
                    />
                  </div>

                  <div className="form-group">
                    <label>Giới tính</label>
                    <div style={{ display: "flex", gap: "20px", marginTop: "10px" }}>
                      <label style={{ display: "flex", alignItems: "center", gap: "6px", cursor: "pointer" }}>
                        <input
                          type="radio"
                          name="admin_reg_gender"
                          checked={userForm.gender === true}
                          onChange={() => setUserForm({ ...userForm, gender: true })}
                        />
                        Nam
                      </label>
                      <label style={{ display: "flex", alignItems: "center", gap: "6px", cursor: "pointer" }}>
                        <input
                          type="radio"
                          name="admin_reg_gender"
                          checked={userForm.gender === false}
                          onChange={() => setUserForm({ ...userForm, gender: false })}
                        />
                        Nữ
                      </label>
                    </div>
                  </div>
                </div>

                <div className="form-group">
                  <label>Địa chỉ liên hệ</label>
                  <input
                    type="text"
                    className="form-control"
                    placeholder="Địa chỉ cư trú..."
                    value={userForm.address}
                    onChange={(e) => setUserForm({ ...userForm, address: e.target.value })}
                  />
                </div>
              </div>

              <div className="modal-footer">
                <button type="button" className="btn-outline-action" onClick={() => setShowUserModal(false)}>
                  Hủy bỏ
                </button>
                <button type="submit" className="btn-admin-action">
                  Tạo Tài Khoản
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
