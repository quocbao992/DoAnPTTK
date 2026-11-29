import { productApi } from "./productApi.js";
import { packageApi } from "./packageApi.js";
import { orderApi } from "./orderApi.js";
import { customerApi } from "./customerApi.js";

const DAY_MS = 24 * 60 * 60 * 1000;

const isCompletedOrder = (order) =>
  order?.status === "COMPLETED" || order?.status === "SUCCESS";

const startOfDay = (d) => {
  const copy = new Date(d);
  copy.setHours(0, 0, 0, 0);
  return copy;
};

const endOfDay = (d) => {
  const copy = new Date(d);
  copy.setHours(23, 59, 59, 999);
  return copy;
};

const formatShortDate = (d) => {
  const day = String(d.getDate()).padStart(2, "0");
  const month = String(d.getMonth() + 1).padStart(2, "0");
  return `${day}/${month}`;
};

const buildBuckets = (granularity, referenceDate = new Date()) => {
  const now = new Date(referenceDate);
  const buckets = [];

  if (granularity === "day") {
    for (let i = 13; i >= 0; i--) {
      const d = new Date(now.getTime() - i * DAY_MS);
      const start = startOfDay(d).getTime();
      const end = endOfDay(d).getTime();
      buckets.push({
        key: `${d.getFullYear()}-${d.getMonth()}-${d.getDate()}`,
        label: formatShortDate(d),
        rangeLabel: d.toLocaleDateString("vi-VN"),
        startMs: start,
        endMs: end
      });
    }
    return buckets;
  }

  if (granularity === "month") {
    for (let i = 5; i >= 0; i--) {
      const mStart = new Date(now.getFullYear(), now.getMonth() - i, 1, 0, 0, 0, 0);
      const mEnd = new Date(now.getFullYear(), now.getMonth() - i + 1, 0, 23, 59, 59, 999);
      const monthNum = String(mStart.getMonth() + 1).padStart(2, "0");
      buckets.push({
        key: `${mStart.getFullYear()}-${monthNum}`,
        label: `T${monthNum}/${String(mStart.getFullYear()).slice(-2)}`,
        rangeLabel: `Tháng ${monthNum}/${mStart.getFullYear()}`,
        startMs: mStart.getTime(),
        endMs: mEnd.getTime()
      });
    }
    return buckets;
  }

  // Default: "week" (8 calendar weeks ending in current week)
  const todayStart = startOfDay(now);
  const dayOfWeek = (todayStart.getDay() + 6) % 7; // Mon=0 .. Sun=6
  const currentMonday = new Date(todayStart.getTime() - dayOfWeek * DAY_MS);

  for (let i = 7; i >= 0; i--) {
    const wStart = new Date(currentMonday.getTime() - i * 7 * DAY_MS);
    const wEnd = endOfDay(new Date(wStart.getTime() + 6 * DAY_MS));
    buckets.push({
      key: `W-${wStart.toISOString().slice(0, 10)}`,
      label: formatShortDate(wStart),
      rangeLabel: `${formatShortDate(wStart)} - ${formatShortDate(wEnd)}`,
      startMs: wStart.getTime(),
      endMs: wEnd.getTime()
    });
  }
  return buckets;
};

const computeSeries = (granularity, completedOrders, intervals, nowMs) => {
  const buckets = buildBuckets(granularity, new Date(nowMs));
  let cumulativeProductRevenue = 0;
  let cumulativeTotalRevenue = 0;

  // Baseline revenue before the first bucket
  const firstBucketStart = buckets[0]?.startMs ?? 0;
  for (const ord of completedOrders) {
    if (ord.createdAtMs < firstBucketStart) {
      cumulativeProductRevenue += ord.productRev;
      cumulativeTotalRevenue += ord.productRev + ord.packageRev;
    }
  }

  const revenueSeries = [];
  const memberSeries = [];

  for (const b of buckets) {
    let productRevenue = 0;
    let packageRevenue = 0;
    let productOrderCount = 0;
    let productUnitsSold = 0;

    for (const ord of completedOrders) {
      if (ord.createdAtMs >= b.startMs && ord.createdAtMs <= b.endMs) {
        productRevenue += ord.productRev;
        packageRevenue += ord.packageRev;
        if (ord.productUnits > 0) {
          productOrderCount += 1;
          productUnitsSold += ord.productUnits;
        }
      }
    }

    cumulativeProductRevenue += productRevenue;
    cumulativeTotalRevenue += productRevenue + packageRevenue;

    revenueSeries.push({
      key: b.key,
      label: b.label,
      rangeLabel: b.rangeLabel,
      productRevenue,
      packageRevenue,
      totalRevenue: productRevenue + packageRevenue,
      cumulativeProductRevenue,
      cumulativeTotalRevenue,
      productOrderCount,
      productUnitsSold
    });

    const checkMs = Math.min(b.endMs, nowMs);
    const activeSet = new Set();
    const newSet = new Set();

    for (const iv of intervals) {
      if (iv.startMs <= checkMs && iv.endMs >= checkMs) {
        activeSet.add(iv.customerId);
      }
      if (iv.startMs >= b.startMs && iv.startMs <= b.endMs) {
        newSet.add(iv.customerId);
      }
    }

    memberSeries.push({
      key: b.key,
      label: b.label,
      rangeLabel: b.rangeLabel,
      activeCount: activeSet.size,
      newActivations: newSet.size
    });
  }

  return { revenueSeries, memberSeries };
};

export class AnalyticsApi {
  async getDashboardAnalytics() {
    const [products, packages, orders, customers] = await Promise.all([
      productApi.getAllForAdmin().catch(() => []),
      packageApi.getAllForAdmin().catch(() => []),
      orderApi.getAllOrdersForAdmin().catch(() => []),
      customerApi.getAllForAdmin().catch(() => [])
    ]);

    const productMap = new Map((products || []).map((p) => [p.id, p]));
    const packageMap = new Map((packages || []).map((p) => [p.id, p]));
    const nowMs = Date.now();

    const activeProducts = products.filter((p) => p.status !== false).length;
    const activePackages = packages.filter((p) => p.status !== false).length;
    const pendingOrders = orders.filter((o) => o.status === "PENDING").length;

    let totalRevenue = 0;
    let productRevenue = 0;
    let packageRevenue = 0;
    const productSalesMap = new Map();
    const completedOrdersNormalized = [];

    for (const ord of orders) {
      if (!isCompletedOrder(ord)) continue;
      const orderAmt = Number(ord.totalAmount) || 0;
      totalRevenue += orderAmt;

      let ordProdRev = 0;
      let ordPkgRev = 0;
      let ordProdUnits = 0;

      const items = Array.isArray(ord.items) ? ord.items : [];
      if (items.length === 0) {
        ordPkgRev = orderAmt;
      } else {
        for (const item of items) {
          const qty = Number(item.quantity) || 1;
          const lineAmt = (Number(item.price) || 0) * qty;
          if (item.productId) {
            ordProdRev += lineAmt;
            ordProdUnits += qty;
            const existing = productSalesMap.get(item.productId) || {
              productId: item.productId,
              name: productMap.get(item.productId)?.name || item.productId,
              unitsSold: 0,
              revenue: 0
            };
            existing.unitsSold += qty;
            existing.revenue += lineAmt;
            productSalesMap.set(item.productId, existing);
          } else if (item.packageId) {
            ordPkgRev += lineAmt;
          }
        }
      }

      productRevenue += ordProdRev;
      packageRevenue += ordPkgRev;

      const createdAtMs = ord.createdAt ? new Date(ord.createdAt).getTime() : nowMs;
      completedOrdersNormalized.push({
        id: ord.id,
        customerId: ord.customerId,
        createdAtMs: Number.isFinite(createdAtMs) ? createdAtMs : nowMs,
        productRev: ordProdRev,
        packageRev: ordPkgRev,
        productUnits: ordProdUnits,
        items
      });
    }

    // Build subscription intervals for active-member timeline
    const intervals = [];
    const activePackageCounts = new Map();
    let activeMembers = 0;

    for (const cus of customers) {
      const daysLeft =
        cus.daysRemaining !== null && cus.daysRemaining !== undefined
          ? Number(cus.daysRemaining)
          : cus.endDate
            ? Math.ceil((new Date(cus.endDate).getTime() - nowMs) / DAY_MS)
            : 0;
      const isActive =
        Boolean(cus.packageName) &&
        (cus.subscriptionStatus === "ACTIVE" || daysLeft > 0);

      if (isActive) {
        activeMembers += 1;
        activePackageCounts.set(
          cus.packageName,
          (activePackageCounts.get(cus.packageName) || 0) + 1
        );
      }

      if (cus.startDate && cus.endDate) {
        const startMs = new Date(cus.startDate).getTime();
        const endMs = new Date(cus.endDate).getTime();
        if (Number.isFinite(startMs) && Number.isFinite(endMs)) {
          intervals.push({
            customerId: cus.id,
            startMs,
            endMs,
            packageName: cus.packageName || "Gói tập"
          });
        }
      }
    }

    // Add historical package activations from completed orders if not already represented
    for (const ord of completedOrdersNormalized) {
      for (const item of ord.items) {
        if (!item.packageId) continue;
        const pkg = packageMap.get(item.packageId);
        const durationDays = Number(pkg?.durationInDays) || 30;
        const startMs = ord.createdAtMs;
        const endMs = startMs + durationDays * DAY_MS;

        const alreadyExists = intervals.some(
          (iv) =>
            iv.customerId === ord.customerId &&
            Math.abs(iv.startMs - startMs) <= 2 * DAY_MS
        );
        if (!alreadyExists) {
          intervals.push({
            customerId: ord.customerId,
            startMs,
            endMs,
            packageName: pkg?.name || item.packageId
          });
        }
      }
    }

    const weekSeries = computeSeries("week", completedOrdersNormalized, intervals, nowMs);
    const monthSeries = computeSeries("month", completedOrdersNormalized, intervals, nowMs);
    const daySeries = computeSeries("day", completedOrdersNormalized, intervals, nowMs);

    const packageDistribution = Array.from(activePackageCounts.entries())
      .map(([name, count]) => ({ name, count }))
      .sort((a, b) => b.count - a.count);

    const topProducts = Array.from(productSalesMap.values())
      .sort((a, b) => b.revenue - a.revenue)
      .slice(0, 5);

    return {
      summary: {
        totalProducts: products.length,
        activeProducts,
        totalPackages: packages.length,
        activePackages,
        totalOrders: orders.length,
        pendingOrders,
        totalRevenue,
        productRevenue,
        packageRevenue,
        totalCustomers: customers.length,
        activeMembers
      },
      orders,
      products,
      packages,
      customers,
      seriesByGranularity: {
        week: weekSeries,
        month: monthSeries,
        day: daySeries
      },
      packageDistribution,
      topProducts
    };
  }

  async getDashboardSummary() {
    try {
      const data = await this.getDashboardAnalytics();
      return data.summary;
    } catch {
      return {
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
      };
    }
  }
}

export const analyticsApi = new AnalyticsApi();
