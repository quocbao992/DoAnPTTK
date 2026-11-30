import React, { useState, useEffect } from "react";
import { packageApi } from "../api/packageApi.js";
import PackageCard from "../components/PackageCard.jsx";
import { IconPackage, IconProduct, IconShield, IconClock } from "../components/common/Icons.jsx";

const GYM_GALLERY_SLIDES = [
  {
    src: "/images/waystation-gym-1.jpg",
    title: "Khu tập tạ & Smith Machine",
    alt: "Không gian tập tạ đa năng và máy Smith tại Waystation Gym"
  },
  {
    src: "/images/waystation-gym-2.jpg",
    title: "Khu máy kéo cáp & đa năng",
    alt: "Hệ thống máy tập kéo cáp và dàn tạ tay tại Waystation Gym"
  },
  {
    src: "/images/waystation-gym-3.jpg",
    title: "Dàn tạ đơn Technogym",
    alt: "Hàng tạ đơn Technogym đầy đủ mức tạ tại Waystation Gym"
  }
];

export default function HomePage({ onNavigate }) {
  const [featuredPackages, setFeaturedPackages] = useState([]);
  const [activeSlide, setActiveSlide] = useState(0);
  const [isPaused, setIsPaused] = useState(false);

  useEffect(() => {
    packageApi
      .getAllActive()
      .then((data) => setFeaturedPackages(data.slice(0, 3)))
      .catch(() => {});
  }, []);

  useEffect(() => {
    if (isPaused) return undefined;
    const timer = setInterval(() => {
      setActiveSlide((prev) => (prev + 1) % GYM_GALLERY_SLIDES.length);
    }, 4000);
    return () => clearInterval(timer);
  }, [isPaused]);

  const currentSlide = GYM_GALLERY_SLIDES[activeSlide];

  return (
    <div className="home-page">
      {/* Split Hero nền trắng sạch + slider ảnh Waystation Gym */}
      <section className="home-split-hero">
        <div className="container">
          <div className="home-hero-grid">
            <div className="home-hero-copy">
              <div className="home-hero-eyebrow">
                <span className="home-hero-eyebrow-line" aria-hidden="true" />
                WEBGYM FITNESS • CHUẨN OLYMPIC
              </div>

              <h1 className="home-hero-title">
                TẬP LUYỆN BỀN BỈ.
                <br />
                <span>NÂNG TẦM THỂ CHẤT.</span>
              </h1>

              <p className="home-hero-desc">
                Không gian tập rộng rãi với thiết bị chuẩn Olympic, gói hội viên linh hoạt và thực phẩm bổ sung chính hãng giao ngay tại phòng tập.
              </p>

              <div className="home-hero-actions">
                <button
                  type="button"
                  className="home-btn-primary"
                  onClick={() => onNavigate("packages")}
                >
                  Xem Gói Tập →
                </button>
                <button
                  type="button"
                  className="home-btn-secondary"
                  onClick={() => onNavigate("products")}
                >
                  Ghé Cửa Hàng
                </button>
              </div>

              <div className="home-hero-metrics">
                <div>
                  <div className="home-metric-val">05:30 – 22:00</div>
                  <div className="home-metric-label">Mở cửa mỗi ngày</div>
                </div>
                <div>
                  <div className="home-metric-val accent">100%</div>
                  <div className="home-metric-label">Dinh dưỡng chính hãng</div>
                </div>
                <div>
                  <div className="home-metric-val">PT 1-1</div>
                  <div className="home-metric-label">Đo InBody miễn phí</div>
                </div>
              </div>
            </div>

            <div
              className="home-hero-gallery"
              onMouseEnter={() => setIsPaused(true)}
              onMouseLeave={() => setIsPaused(false)}
            >
              <div className="home-gallery-frame">
                <div className="home-gallery-viewport">
                  {GYM_GALLERY_SLIDES.map((slide, idx) => (
                    <img
                      key={slide.src}
                      src={slide.src}
                      alt={slide.alt}
                      className={`home-gallery-img ${idx === activeSlide ? "active" : ""}`}
                    />
                  ))}

                  <div className="home-gallery-controls">
                    <button
                      type="button"
                      className="home-gallery-arrow"
                      aria-label="Ảnh trước"
                      onClick={() =>
                        setActiveSlide(
                          (prev) => (prev - 1 + GYM_GALLERY_SLIDES.length) % GYM_GALLERY_SLIDES.length
                        )
                      }
                    >
                      ‹
                    </button>
                    <div className="home-gallery-dots" role="tablist" aria-label="Chọn ảnh phòng tập">
                      {GYM_GALLERY_SLIDES.map((slide, idx) => (
                        <button
                          key={slide.src}
                          type="button"
                          role="tab"
                          aria-selected={idx === activeSlide}
                          aria-label={slide.title}
                          className={`home-gallery-dot ${idx === activeSlide ? "active" : ""}`}
                          onClick={() => setActiveSlide(idx)}
                        />
                      ))}
                    </div>
                    <button
                      type="button"
                      className="home-gallery-arrow"
                      aria-label="Ảnh tiếp theo"
                      onClick={() =>
                        setActiveSlide((prev) => (prev + 1) % GYM_GALLERY_SLIDES.length)
                      }
                    >
                      ›
                    </button>
                  </div>
                </div>

                <div className="home-gallery-caption">
                  <span>Hình ảnh minh họa từ Waystation Gym</span>
                  <strong>{currentSlide.title}</strong>
                </div>
              </div>
            </div>
          </div>

          {/* Dải 4 ưu điểm đồng bộ trắng - xanh */}
          <div className="home-feature-strip">
            <div className="home-feature-item">
              <div className="home-feature-icon">
                <IconPackage size={20} />
              </div>
              <div>
                <div className="home-feature-title">Máy Móc Cao Cấp</div>
                <div className="home-feature-sub">Thiết bị chuẩn Olympic</div>
              </div>
            </div>

            <div className="home-feature-item">
              <div className="home-feature-icon">
                <IconClock size={20} />
              </div>
              <div>
                <div className="home-feature-title">Giờ Tập Linh Hoạt</div>
                <div className="home-feature-sub">Mở cửa 05:30 – 22:00</div>
              </div>
            </div>

            <div className="home-feature-item">
              <div className="home-feature-icon">
                <IconProduct size={20} />
              </div>
              <div>
                <div className="home-feature-title">Dinh Dưỡng Chính Hãng</div>
                <div className="home-feature-sub">Whey, BCAA, Creatine</div>
              </div>
            </div>

            <div className="home-feature-item">
              <div className="home-feature-icon">
                <IconShield size={20} />
              </div>
              <div>
                <div className="home-feature-title">Huấn Luyện Viên 1-1</div>
                <div className="home-feature-sub">PT chứng chỉ quốc tế</div>
              </div>
            </div>
          </div>
        </div>
      </section>

      {/* Gói tập nổi bật */}
      <section className="home-packages-section">
        <div className="container">
          <div className="home-section-head">
            <div>
              <span className="home-section-eyebrow">Hội viên linh hoạt</span>
              <h2>Gói Tập Nổi Bật</h2>
            </div>
            <button
              type="button"
              className="btn-outline-action"
              onClick={() => onNavigate("packages")}
            >
              Xem tất cả gói tập →
            </button>
          </div>

          <div className="package-grid">
            {featuredPackages.map((pkg) => (
              <PackageCard
                key={pkg.id}
                pkg={pkg}
                onSelect={() => onNavigate("cart")}
              />
            ))}
          </div>
        </div>
      </section>
    </div>
  );
}
