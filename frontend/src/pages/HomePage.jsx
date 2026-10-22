import React from 'react';

export default function HomePage({ onNavigate }) {
  return (
    <div className="page home-page">
      <div className="hero">
        <h1>Nâng Tầm Thể Chất Cùng WebGym</h1>
        <p>Hệ thống phòng tập hiện đại, gói tập linh hoạt và thực phẩm bổ sung chính hãng.</p>
        <div className="hero-actions">
          <button className="btn-primary" onClick={() => onNavigate('packages')}>Xem Gói Tập</button>
          <button className="btn-outline" onClick={() => onNavigate('products')}>Cửa Hàng</button>
        </div>
      </div>
    </div>
  );
}
