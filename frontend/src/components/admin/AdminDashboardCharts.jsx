import React, { useState } from "react";

const formatCurrencyShort = (val) => {
  const num = Number(val) || 0;
  if (num >= 1_000_000) {
    const m = num / 1_000_000;
    return `${Number.isInteger(m) ? m : m.toFixed(1)}tr`;
  }
  if (num >= 1_000) {
    return `${Math.round(num / 1_000)}k`;
  }
  return String(num);
};

const formatCurrencyFull = (val) =>
  new Intl.NumberFormat("vi-VN", { style: "currency", currency: "VND" }).format(val || 0);

const niceMax = (rawMax, minFloor = 100_000) => {
  const val = Math.max(rawMax, minFloor);
  const magnitude = Math.pow(10, Math.floor(Math.log10(val)));
  const fraction = val / magnitude;
  let niceFrac = 1;
  if (fraction <= 1) niceFrac = 1;
  else if (fraction <= 2) niceFrac = 2;
  else if (fraction <= 2.5) niceFrac = 2.5;
  else if (fraction <= 5) niceFrac = 5;
  else niceFrac = 10;
  return niceFrac * magnitude;
};

const niceIntegerTicks = (maxVal) => {
  const top = Math.max(4, Math.ceil(maxVal * 1.25));
  const step = Math.max(1, Math.ceil(top / 4));
  const adjustedTop = step * 4;
  return [0, step, step * 2, step * 3, adjustedTop];
};

export default function AdminDashboardCharts({ analytics, onViewCustomers, onViewProducts }) {
  const [granularity, setGranularity] = useState("week");
  const [revenueMode, setRevenueMode] = useState("product_growth"); // "product_growth" | "compare"
  const [hoveredRevIdx, setHoveredRevIdx] = useState(null);
  const [hoveredMemIdx, setHoveredMemIdx] = useState(null);

  const summary = analytics?.summary || {};
  const seriesSet = analytics?.seriesByGranularity?.[granularity] || {
    revenueSeries: [],
    memberSeries: []
  };
  const revenueSeries = seriesSet.revenueSeries || [];
  const memberSeries = seriesSet.memberSeries || [];
  const packageDistribution = analytics?.packageDistribution || [];
  const topProducts = analytics?.topProducts || [];

  // --- Revenue Chart Geometry ---
  const revW = 640;
  const revH = 240;
  const revPad = { top: 20, right: 48, bottom: 34, left: 52 };
  const revPlotW = revW - revPad.left - revPad.right;
  const revPlotH = revH - revPad.top - revPad.bottom;

  const maxPeriodicRev = Math.max(
    100_000,
    ...revenueSeries.map((d) =>
      revenueMode === "compare"
        ? Math.max(d.productRevenue, d.packageRevenue)
        : d.productRevenue
    )
  );
  const yRevMax = niceMax(maxPeriodicRev, 200_000);
  const revTicks = [0, 0.25, 0.5, 0.75, 1].map((t) => Math.round(yRevMax * t));

  const maxCumProd = Math.max(
    200_000,
    ...revenueSeries.map((d) => d.cumulativeProductRevenue)
  );
  const yCumMax = niceMax(maxCumProd, 200_000);

  const revStepX = revenueSeries.length > 0 ? revPlotW / revenueSeries.length : revPlotW;

  const cumLinePoints = revenueSeries
    .map((d, idx) => {
      const cx = revPad.left + revStepX * idx + revStepX / 2;
      const cy =
        revPad.top +
        revPlotH -
        (d.cumulativeProductRevenue / yCumMax) * revPlotH;
      return `${cx},${cy}`;
    })
    .join(" ");

  const hoveredRev = hoveredRevIdx !== null ? revenueSeries[hoveredRevIdx] : null;

  // --- Member Growth Chart Geometry ---
  const memW = 500;
  const memH = 240;
  const memPad = { top: 20, right: 20, bottom: 34, left: 36 };
  const memPlotW = memW - memPad.left - memPad.right;
  const memPlotH = memH - memPad.top - memPad.bottom;

  const maxActiveMem = Math.max(
    1,
    ...memberSeries.map((d) => Math.max(d.activeCount, d.newActivations))
  );
  const memTicks = niceIntegerTicks(maxActiveMem);
  const yMemMax = memTicks[memTicks.length - 1];
  const memStepX =
    memberSeries.length > 1
      ? memPlotW / (memberSeries.length - 1)
      : memPlotW;

  const memCoords = memberSeries.map((d, idx) => {
    const x =
      memberSeries.length > 1
        ? memPad.left + idx * memStepX
        : memPad.left + memPlotW / 2;
    const y = memPad.top + memPlotH - (d.activeCount / yMemMax) * memPlotH;
    return { x, y, ...d };
  });

  const memLinePath = memCoords
    .map((pt, i) => `${i === 0 ? "M" : "L"} ${pt.x} ${pt.y}`)
    .join(" ");

  const memAreaPath =
    memCoords.length > 0
      ? `${memLinePath} L ${memCoords[memCoords.length - 1].x} ${memPad.top + memPlotH} L ${memCoords[0].x} ${memPad.top + memPlotH} Z`
      : "";

  const hoveredMem = hoveredMemIdx !== null ? memberSeries[hoveredMemIdx] : null;

  // Growth calculations
  const productShare =
    summary.totalRevenue > 0
      ? Math.round((summary.productRevenue / summary.totalRevenue) * 100)
      : 0;
  const activeRate =
    summary.totalCustomers > 0
      ? Math.round((summary.activeMembers / summary.totalCustomers) * 100)
      : 0;
  const inactiveMembers = Math.max(
    0,
    (summary.totalCustomers || 0) - (summary.activeMembers || 0)
  );
  const maxTopProdRev = Math.max(1, ...topProducts.map((p) => p.revenue));

  return (
    <div className="admin-analytics-section">
      <div className="analytics-toolbar">
        <div>
          <h2 className="analytics-heading">Biểu đồ tăng trưởng & Hoạt động hội viên</h2>
          <p className="analytics-subheading">
            Theo dõi tốc độ tăng trưởng doanh thu sản phẩm và số lượng hội viên đang kích hoạt gói tập
          </p>
        </div>

        <div className="segmented-control" role="group" aria-label="Chu kỳ thống kê">
          <button
            type="button"
            className={`segment-btn ${granularity === "week" ? "active" : ""}`}
            onClick={() => {
              setGranularity("week");
              setHoveredRevIdx(null);
              setHoveredMemIdx(null);
            }}
          >
            8 tuần
          </button>
          <button
            type="button"
            className={`segment-btn ${granularity === "month" ? "active" : ""}`}
            onClick={() => {
              setGranularity("month");
              setHoveredRevIdx(null);
              setHoveredMemIdx(null);
            }}
          >
            6 tháng
          </button>
          <button
            type="button"
            className={`segment-btn ${granularity === "day" ? "active" : ""}`}
            onClick={() => {
              setGranularity("day");
              setHoveredRevIdx(null);
              setHoveredMemIdx(null);
            }}
          >
            14 ngày
          </button>
        </div>
      </div>

      <div className="analytics-charts-grid">
        {/* CHART 1: PRODUCT REVENUE GROWTH */}
        <div className="admin-panel-card analytics-chart-card">
          <div className="chart-card-header">
            <div>
              <span className="chart-eyebrow">Doanh thu bán lẻ sản phẩm</span>
              <div className="chart-metric-row">
                <strong className="chart-metric-value">
                  {formatCurrencyFull(summary.productRevenue)}
                </strong>
                <span className="chart-metric-pill">
                  Chiếm {productShare}% tổng doanh thu
                </span>
              </div>
            </div>

            <div className="segmented-control compact">
              <button
                type="button"
                className={`segment-btn ${revenueMode === "product_growth" ? "active" : ""}`}
                onClick={() => setRevenueMode("product_growth")}
              >
                Tăng trưởng SP
              </button>
              <button
                type="button"
                className={`segment-btn ${revenueMode === "compare" ? "active" : ""}`}
                onClick={() => setRevenueMode("compare")}
              >
                SP vs Gói tập
              </button>
            </div>
          </div>

          <div className="chart-legend-row">
            {revenueMode === "product_growth" ? (
              <>
                <span className="legend-item">
                  <span className="legend-swatch bar-primary" />
                  Doanh thu sản phẩm theo kỳ (trục trái)
                </span>
                <span className="legend-item">
                  <span className="legend-swatch line-accent" />
                  Lũy kế tăng trưởng SP (trục phải)
                </span>
              </>
            ) : (
              <>
                <span className="legend-item">
                  <span className="legend-swatch bar-primary" />
                  Doanh thu sản phẩm
                </span>
                <span className="legend-item">
                  <span className="legend-swatch bar-navy" />
                  Doanh thu gói tập
                </span>
              </>
            )}
          </div>

          <div className="chart-svg-wrap">
            <svg
              viewBox={`0 0 ${revW} ${revH}`}
              className="analytics-svg"
              role="img"
              aria-label="Biểu đồ tăng trưởng doanh thu sản phẩm"
            >
              {/* Gridlines + Left Y Axis */}
              {revTicks.map((tick, i) => {
                const y = revPad.top + revPlotH - (tick / yRevMax) * revPlotH;
                const cumTick = Math.round((yCumMax / 4) * i);
                return (
                  <g key={i}>
                    <line
                      x1={revPad.left}
                      y1={y}
                      x2={revW - revPad.right}
                      y2={y}
                      stroke="#dce4ef"
                      strokeDasharray={i === 0 ? "none" : "4 4"}
                      strokeWidth="1"
                    />
                    <text
                      x={revPad.left - 8}
                      y={y + 4}
                      textAnchor="end"
                      className="chart-axis-text"
                    >
                      {formatCurrencyShort(tick)}
                    </text>
                    {revenueMode === "product_growth" && (
                      <text
                        x={revW - revPad.right + 8}
                        y={y + 4}
                        textAnchor="start"
                        className="chart-axis-text axis-accent"
                      >
                        {formatCurrencyShort(cumTick)}
                      </text>
                    )}
                  </g>
                );
              })}

              {/* Bars */}
              {revenueSeries.map((d, idx) => {
                const groupX = revPad.left + idx * revStepX;
                const isHovered = hoveredRevIdx === idx;
                const slotCenter = groupX + revStepX / 2;

                if (revenueMode === "compare") {
                  const barW = Math.min(20, revStepX * 0.32);
                  const gap = 4;
                  const hProd = (d.productRevenue / yRevMax) * revPlotH;
                  const hPkg = (d.packageRevenue / yRevMax) * revPlotH;
                  return (
                    <g
                      key={d.key}
                      onMouseEnter={() => setHoveredRevIdx(idx)}
                      onMouseLeave={() => setHoveredRevIdx(null)}
                      style={{ cursor: "pointer" }}
                    >
                      <rect
                        x={groupX + 2}
                        y={revPad.top}
                        width={Math.max(4, revStepX - 4)}
                        height={revPlotH}
                        rx="6"
                        fill={isHovered ? "rgba(29, 78, 216, 0.06)" : "transparent"}
                      />
                      <rect
                        x={slotCenter - barW - gap / 2}
                        y={revPad.top + revPlotH - hProd}
                        width={barW}
                        height={Math.max(hProd > 0 ? 3 : 0, hProd)}
                        rx="4"
                        fill={isHovered ? "#1e40af" : "#1d4ed8"}
                      />
                      <rect
                        x={slotCenter + gap / 2}
                        y={revPad.top + revPlotH - hPkg}
                        width={barW}
                        height={Math.max(hPkg > 0 ? 3 : 0, hPkg)}
                        rx="4"
                        fill={isHovered ? "#3b82f6" : "#60a5fa"}
                      />
                      <text
                        x={slotCenter}
                        y={revH - 10}
                        textAnchor="middle"
                        className={`chart-axis-text ${isHovered ? "active-label" : ""}`}
                      >
                        {d.label}
                      </text>
                    </g>
                  );
                }

                const barW = Math.min(28, revStepX * 0.5);
                const hProd = (d.productRevenue / yRevMax) * revPlotH;
                return (
                  <g
                    key={d.key}
                    onMouseEnter={() => setHoveredRevIdx(idx)}
                    onMouseLeave={() => setHoveredRevIdx(null)}
                    style={{ cursor: "pointer" }}
                  >
                    <rect
                      x={groupX + 2}
                      y={revPad.top}
                      width={Math.max(4, revStepX - 4)}
                      height={revPlotH}
                      rx="6"
                      fill={isHovered ? "rgba(29, 78, 216, 0.06)" : "transparent"}
                    />
                    <rect
                      x={slotCenter - barW / 2}
                      y={revPad.top + revPlotH - hProd}
                      width={barW}
                      height={Math.max(hProd > 0 ? 3 : 0, hProd)}
                      rx="4"
                      fill={isHovered ? "#1e3a8a" : "#1d4ed8"}
                    />
                    <text
                      x={slotCenter}
                      y={revH - 10}
                      textAnchor="middle"
                      className={`chart-axis-text ${isHovered ? "active-label" : ""}`}
                    >
                      {d.label}
                    </text>
                  </g>
                );
              })}

              {/* Cumulative Growth Line */}
              {revenueMode === "product_growth" && revenueSeries.length > 0 && (
                <g pointerEvents="none">
                  <polyline
                    fill="none"
                    stroke="#3b82f6"
                    strokeWidth="2.5"
                    strokeLinecap="round"
                    strokeLinejoin="round"
                    points={cumLinePoints}
                  />
                  {revenueSeries.map((d, idx) => {
                    const cx = revPad.left + revStepX * idx + revStepX / 2;
                    const cy =
                      revPad.top +
                      revPlotH -
                      (d.cumulativeProductRevenue / yCumMax) * revPlotH;
                    const isHovered = hoveredRevIdx === idx;
                    return (
                      <circle
                        key={`pt-${d.key}`}
                        cx={cx}
                        cy={cy}
                        r={isHovered ? 5 : 3.5}
                        fill="#ffffff"
                        stroke="#3b82f6"
                        strokeWidth={isHovered ? 3 : 2}
                      />
                    );
                  })}
                </g>
              )}
            </svg>

            {hoveredRev && (
              <div className="chart-hover-strip">
                <span>
                  <strong>Kỳ {hoveredRev.rangeLabel}:</strong>{" "}
                  Doanh thu SP:{" "}
                  <strong style={{ color: "#93c5fd" }}>
                    {formatCurrencyFull(hoveredRev.productRevenue)}
                  </strong>
                  {" • "}
                  Lũy kế SP:{" "}
                  <strong>{formatCurrencyFull(hoveredRev.cumulativeProductRevenue)}</strong>
                  {revenueMode === "compare" && (
                    <>
                      {" • "}Gói tập:{" "}
                      <strong>{formatCurrencyFull(hoveredRev.packageRevenue)}</strong>
                    </>
                  )}
                  {" • "}
                  {hoveredRev.productUnitsSold} SP bán ra
                </span>
              </div>
            )}
          </div>

          <div className="chart-subpanel">
            <div className="chart-subpanel-head">
              <span>Top sản phẩm đóng góp doanh thu</span>
              {onViewProducts && (
                <button type="button" className="chart-link-btn" onClick={onViewProducts}>
                  Quản lý SP →
                </button>
              )}
            </div>
            {topProducts.length > 0 ? (
              <div className="mini-rank-list">
                {topProducts.slice(0, 3).map((prod) => (
                  <div key={prod.productId} className="mini-rank-item">
                    <div className="mini-rank-meta">
                      <span className="mini-rank-name" title={prod.name}>
                        {prod.name}
                      </span>
                      <span className="mini-rank-val">
                        {prod.unitsSold} món • <strong>{formatCurrencyFull(prod.revenue)}</strong>
                      </span>
                    </div>
                    <div className="mini-progress-track">
                      <div
                        className="mini-progress-fill"
                        style={{ width: `${Math.max(8, Math.round((prod.revenue / maxTopProdRev) * 100))}%` }}
                      />
                    </div>
                  </div>
                ))}
              </div>
            ) : (
              <div className="chart-empty-note">Chưa có giao dịch sản phẩm hoàn tất.</div>
            )}
          </div>
        </div>

        {/* CHART 2: ACTIVE PACKAGE MEMBERS */}
        <div className="admin-panel-card analytics-chart-card">
          <div className="chart-card-header">
            <div>
              <span className="chart-eyebrow">Hội viên đang active gói tập</span>
              <div className="chart-metric-row">
                <strong className="chart-metric-value">
                  {summary.activeMembers || 0} / {summary.totalCustomers || 0}
                </strong>
                <span className="chart-metric-pill success">
                  {activeRate}% đang hiệu lực
                </span>
              </div>
            </div>
            {onViewCustomers && (
              <button type="button" className="btn-outline-action" style={{ fontSize: "12px", padding: "6px 10px" }} onClick={onViewCustomers}>
                Danh sách
              </button>
            )}
          </div>

          <div className="chart-legend-row">
            <span className="legend-item">
              <span className="legend-swatch line-primary" />
              Hội viên active cuối kỳ
            </span>
            <span className="legend-item">
              <span className="legend-swatch bar-emerald" />
              Kích hoạt mới trong kỳ
            </span>
          </div>

          <div className="chart-svg-wrap">
            <svg
              viewBox={`0 0 ${memW} ${memH}`}
              className="analytics-svg"
              role="img"
              aria-label="Biểu đồ số lượng hội viên active gói tập"
            >
              <defs>
                <linearGradient id="activeMemberAreaGrad" x1="0" y1="0" x2="0" y2="1">
                  <stop offset="0%" stopColor="#1d4ed8" stopOpacity="0.22" />
                  <stop offset="100%" stopColor="#1d4ed8" stopOpacity="0.02" />
                </linearGradient>
              </defs>

              {memTicks.map((tick, i) => {
                const y = memPad.top + memPlotH - (tick / yMemMax) * memPlotH;
                return (
                  <g key={tick}>
                    <line
                      x1={memPad.left}
                      y1={y}
                      x2={memW - memPad.right}
                      y2={y}
                      stroke="#dce4ef"
                      strokeDasharray={i === 0 ? "none" : "4 4"}
                      strokeWidth="1"
                    />
                    <text
                      x={memPad.left - 8}
                      y={y + 4}
                      textAnchor="end"
                      className="chart-axis-text"
                    >
                      {tick}
                    </text>
                  </g>
                );
              })}

              {memAreaPath && (
                <path d={memAreaPath} fill="url(#activeMemberAreaGrad)" />
              )}

              {/* New activation subtle bars */}
              {memCoords.map((pt, idx) => {
                const barH = (pt.newActivations / yMemMax) * memPlotH;
                const isHovered = hoveredMemIdx === idx;
                return (
                  <rect
                    key={`new-${pt.key}`}
                    x={pt.x - 6}
                    y={memPad.top + memPlotH - barH}
                    width={12}
                    height={Math.max(pt.newActivations > 0 ? 3 : 0, barH)}
                    rx="3"
                    fill={isHovered ? "#3b82f6" : "#60a5fa"}
                    opacity="0.9"
                  />
                );
              })}

              {/* Active member line */}
              {memLinePath && (
                <path
                  d={memLinePath}
                  fill="none"
                  stroke="#1d4ed8"
                  strokeWidth="2.5"
                  strokeLinecap="round"
                  strokeLinejoin="round"
                />
              )}

              {/* Interactive nodes & x-labels */}
              {memCoords.map((pt, idx) => {
                const isHovered = hoveredMemIdx === idx;
                const hitW = memberSeries.length > 1 ? memStepX : memPlotW;
                return (
                  <g
                    key={`mem-node-${pt.key}`}
                    onMouseEnter={() => setHoveredMemIdx(idx)}
                    onMouseLeave={() => setHoveredMemIdx(null)}
                    style={{ cursor: "pointer" }}
                  >
                    <rect
                      x={pt.x - hitW / 2}
                      y={memPad.top}
                      width={hitW}
                      height={memPlotH}
                      fill="transparent"
                    />
                    {isHovered && (
                      <line
                        x1={pt.x}
                        y1={memPad.top}
                        x2={pt.x}
                        y2={memPad.top + memPlotH}
                        stroke="#93c5fd"
                        strokeDasharray="3 3"
                      />
                    )}
                    <circle
                      cx={pt.x}
                      cy={pt.y}
                      r={isHovered ? 5.5 : 4}
                      fill="#ffffff"
                      stroke="#1d4ed8"
                      strokeWidth={isHovered ? 3 : 2.2}
                    />
                    <text
                      x={pt.x}
                      y={memH - 10}
                      textAnchor="middle"
                      className={`chart-axis-text ${isHovered ? "active-label" : ""}`}
                    >
                      {pt.label}
                    </text>
                  </g>
                );
              })}
            </svg>

            {hoveredMem && (
              <div className="chart-hover-strip">
                <span>
                  <strong>Kỳ {hoveredMem.rangeLabel}:</strong>{" "}
                  Đang active: <strong style={{ color: "#93c5fd" }}>{hoveredMem.activeCount} hội viên</strong>
                  {" • "}
                  Kích hoạt mới: <strong style={{ color: "#6ee7b7" }}>+{hoveredMem.newActivations}</strong>
                </span>
              </div>
            )}
          </div>

          <div className="chart-subpanel">
            <div className="chart-subpanel-head">
              <span>Phân bố hội viên theo gói tập</span>
              <span className="chart-subpanel-note">
                {inactiveMembers} chưa đăng ký / hết hạn
              </span>
            </div>
            {packageDistribution.length > 0 ? (
              <div className="mini-rank-list">
                {packageDistribution.map((pkg) => {
                  const pct =
                    summary.totalCustomers > 0
                      ? Math.round((pkg.count / summary.totalCustomers) * 100)
                      : 0;
                  return (
                    <div key={pkg.name} className="mini-rank-item">
                      <div className="mini-rank-meta">
                        <span className="mini-rank-name" title={pkg.name}>
                          {pkg.name}
                        </span>
                        <span className="mini-rank-val">
                          <strong>{pkg.count} hội viên</strong> ({pct}%)
                        </span>
                      </div>
                      <div className="mini-progress-track">
                        <div
                          className="mini-progress-fill accent"
                          style={{ width: `${Math.max(10, pct)}%` }}
                        />
                      </div>
                    </div>
                  );
                })}
              </div>
            ) : (
              <div className="chart-empty-note">Chưa có hội viên nào đang kích hoạt gói tập.</div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
