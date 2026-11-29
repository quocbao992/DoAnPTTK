import React from 'react';
import { IconClock } from './common/Icons.jsx';
import { useCart } from '../context/CartContext.jsx';
import { useAuth } from '../context/AuthContext.jsx';
import { useNotification } from '../context/NotificationContext.jsx';

export default function PackageCard({ pkg, onSelect }) {
  const { addToCart } = useCart();
  const { user, isAuthenticated } = useAuth();
  const { showLoginRequired } = useNotification();
  const isVip =
    typeof pkg.isVip === 'function'
      ? pkg.isVip()
      : (pkg.name || '').toUpperCase().includes('VIP') || pkg.price >= 3000000 || pkg.durationInDays >= 365;

  const formatPrice = (val) => {
    return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(val || 0);
  };

  const handleRegister = async () => {
    if (!isAuthenticated || !user) {
      showLoginRequired('Bạn cần đăng nhập để tiếp tục.');
      return;
    }

    const res = await addToCart(pkg, true, 1);
    if (!res.success && res.requiresAuth) {
      showLoginRequired('Bạn cần đăng nhập để tiếp tục.');
      return;
    }

    if (onSelect) {
      onSelect(pkg);
    }
  };

  return (
    <div className={`package-card ${isVip ? 'vip-card' : ''}`}>
      <div className="package-card-top">
        <div className="package-tag">
          {isVip ? 'ĐẶC QUYỀN VIP' : 'TIÊU CHUẨN'}
        </div>
        {isVip && <span className="package-popular-note">Phổ biến nhất</span>}
      </div>

      <h3 className="package-title">{pkg.name}</h3>
      <p className="package-desc">{pkg.description || 'Quyền lợi hội viên WebGym.'}</p>

      <div className="package-duration">
        <IconClock size={16} />
        <span>Thời hạn: {pkg.durationInDays || 30} ngày ({Math.round((pkg.durationInDays || 30) / 30)} tháng)</span>
      </div>

      <div className="package-price-wrap">
        <div className="package-price">{formatPrice(pkg.price)}</div>
      </div>

      <button
        type="button"
        className={`btn-card-action ${isVip ? 'vip-action' : 'standard-action'}`}
        onClick={handleRegister}
      >
        {isVip ? 'Đăng ký gói VIP' : 'Đăng ký gói'}
      </button>
    </div>
  );
}
