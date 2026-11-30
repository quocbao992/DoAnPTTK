import React from "react";

export const Footer = () => {
  return (
    <footer className="footer">
      <div className="container">
        <div className="footer-grid">
          <div className="footer-col">
            <h4>WEBGYM FITNESS</h4>
            <p>
              Phòng tập hiện đại, thiết bị chuẩn quốc tế, HLV chuyên nghiệp.
            </p>
          </div>

          <div className="footer-col">
            <h4>GIỜ MỞ CỬA</h4>
            <p>Thứ 2 - Thứ 6: 05:30 - 22:00</p>
            <p>Thứ 7 - Chủ Nhật: 06:00 - 21:00</p>
            <p>Ngày lễ: 07:00 - 20:00</p>
          </div>

          <div className="footer-col">
            <h4>LIÊN HỆ</h4>
            <p>Số 10 Võ Văn Ngân, TP. Thủ Đức, TP. Hồ Chí Minh</p>
            <p>Hotline: 1900 6868</p>
            <p>Email: support@webgym.vn</p>
          </div>
        </div>

        <div className="footer-bottom">
          <p>© 2026 WebGym Fitness.</p>
        </div>
      </div>
    </footer>
  );
};

export default Footer;

