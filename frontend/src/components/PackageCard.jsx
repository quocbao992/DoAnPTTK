import React from 'react';
import { IconPackage, IconClock } from './common/Icons.jsx';
import { useCart } from '../context/CartContext.jsx';

export default function PackageCard({ pkg, onSelect }) {
  const { addToCart } = useCart();
  const isVip = typeof pkg.isVip === 'function' ? pkg.isVip() : (pkg.price >= 3000000 || (pkg.durationInDays >= 365));

  const formatPrice = (val) => {
    return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val || 0);
  };

  const handleRegister = () => {
    addToCart(pkg, true, 1);
    if (onSelect) {
      onSelect(pkg);
    }
  };

  return (
    <div className={`package-card ${isVip ? 'vip-card' : ''}`}>
      <div className="package-tag">
        {isVip ? 'ĐẶC QUYỀN VIP' : 'TIÊU CHUẨN'}
      </div>

      <h3 className="package-title">{pkg.name}</h3>
      <p className="package-desc">{pkg.description || 'Gói tập luyện thể hình đầy đủ trang thiết bị hiện đại tại WebGym.'}</p>

      <div className="package-duration">
        <IconClock size={16} />
        <span>Thời hạn: {pkg.durationInDays || 30} ngày ({Math.round((pkg.durationInDays || 30) / 30)} tháng)</span>
      </div>

      <div className="package-price-wrap">
        <div className="package-price">{formatPrice(pkg.price)}</div>
      </div>

      <button
        type="button"
        className="btn-card-action"
        onClick={handleRegister}
      >
        Đăng Ký Gói Này
      </button>
    </div>
  );
}
