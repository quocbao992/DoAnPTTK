import React, { useState, useEffect } from "react";
import { packageApi } from "../api/packageApi.js";
import PackageCard from "../components/PackageCard.jsx";
import { IconPackage, IconRefresh } from "../components/common/Icons.jsx";

export default function PackagesPage({ onNavigate }) {
  const [packages, setPackages] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [filter, setFilter] = useState("ALL");

  useEffect(() => {
    loadPackages();
  }, []);

  const loadPackages = async () => {
    try {
      setLoading(true);
      setError(null);
      const data = await packageApi.getAllActive();
      setPackages(data);
    } catch (err) {
      setError(err.message || "Không thể tải danh sách gói tập");
    } finally {
      setLoading(false);
    }
  };

  const filteredPackages = packages.filter((pkg) => {
    const isVip = typeof pkg.isVip === "function" ? pkg.isVip() : pkg.price >= 3000000;
    if (filter === "VIP") return isVip;
    if (filter === "STANDARD") return !isVip;
    return true;
  });

  return (
    <div className="page packages-page">
      <div className="container">
        <div className="page-header">
          <div>
            <h2>Bảng Giá Gói Tập Gym & Thể Hình</h2>
            <p className="subtitle">Lựa chọn gói tập phù hợp để bắt đầu hành trình nâng cao thể chất tại WebGym</p>
          </div>

          <div className="filter-group">
            <button
              type="button"
              className={`filter-btn ${filter === "ALL" ? "active" : ""}`}
              onClick={() => setFilter("ALL")}
            >
              Tất cả ({packages.length})
            </button>
            <button
              type="button"
              className={`filter-btn ${filter === "VIP" ? "active" : ""}`}
              onClick={() => setFilter("VIP")}
            >
              Gói VIP Đặc Quyền
            </button>
            <button
              type="button"
              className={`filter-btn ${filter === "STANDARD" ? "active" : ""}`}
              onClick={() => setFilter("STANDARD")}
            >
              Gói Tiêu Chuẩn
            </button>
          </div>
        </div>

        {loading && (
          <div className="status-box loading-box">Đang tải danh sách gói tập từ máy chủ...</div>
        )}

        {error && (
          <div className="status-box error-box">
            <p>{error}</p>
            <button type="button" className="btn-outline-action" style={{ marginTop: "10px" }} onClick={loadPackages}>
              <IconRefresh size={16} /> Thử lại
            </button>
          </div>
        )}

        {!loading && !error && filteredPackages.length === 0 && (
          <div className="status-box empty-box">Hiện chưa có gói tập nào phù hợp với bộ lọc.</div>
        )}

        {!loading && !error && (
          <div className="package-grid">
            {filteredPackages.map((pkg) => (
              <PackageCard
                key={pkg.id}
                pkg={pkg}
                onSelect={() => onNavigate("cart")}
              />
            ))}
          </div>
        )}
      </div>
    </div>
  );
}
