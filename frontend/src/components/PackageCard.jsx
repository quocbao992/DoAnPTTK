import React from 'react';

export default function PackageCard({ pkg, onSelect }) {
  const isVip = pkg.isVip();

  return (
    <div className={`package-card ${isVip ? 'package-card-vip' : ''}`}>
      {isVip && <div className="package-badge-vip">GÓI VIP</div>}
      <h3 className="package-title">{pkg.name}</h3>
      <p className="package-desc">{pkg.description}</p>
      
      <div className="package-info-row">
        <span className="info-label">Thời hạn:</span>
        <span className="info-value">{pkg.getDurationText()}</span>
      </div>

      <div className="package-info-row">
        <span className="info-label">Hạn dự kiến:</span>
        <span className="info-value">{pkg.calculateExpirationDate()}</span>
      </div>

      <div className="package-price-box">
        <span className="package-price">{pkg.formatPrice()}</span>
      </div>

      <button 
        type="button" 
        className={`btn-package ${isVip ? 'btn-vip' : 'btn-standard'}`}
        onClick={() => onSelect && onSelect(pkg)}
      >
        Đăng Ký Ngay
      </button>
    </div>
  );
}
