const STORAGE_KEY = "webgym_promotions";

const DEFAULT_PROMOTIONS = [
  {
    id: "PROMO_01",
    code: "GYMNEW10",
    description: "Giảm 10% cho hội viên mới gia nhập WebGym",
    discountType: "PERCENT", // PERCENT hoặc FIXED
    discountValue: 10,
    minOrderAmount: 200000,
    maxDiscount: 150000,
    startDate: "2026-01-01",
    endDate: "2026-12-31",
    usageLimit: 100,
    usedCount: 14,
    active: true
  },
  {
    id: "PROMO_02",
    code: "FITNESS50K",
    description: "Giảm ngay 50.000 VNĐ cho đơn phụ kiện & thực phẩm bổ sung từ 300.000 VNĐ",
    discountType: "FIXED",
    discountValue: 50000,
    minOrderAmount: 300000,
    maxDiscount: 50000,
    startDate: "2026-01-01",
    endDate: "2026-12-31",
    usageLimit: 50,
    usedCount: 22,
    active: true
  },
  {
    id: "PROMO_03",
    code: "VIPDIAMOND",
    description: "Giảm 200.000 VNĐ khi đăng ký các gói tập dài hạn từ 2.000.000 VNĐ",
    discountType: "FIXED",
    discountValue: 200000,
    minOrderAmount: 2000000,
    maxDiscount: 200000,
    startDate: "2026-01-01",
    endDate: "2026-12-31",
    usageLimit: 30,
    usedCount: 9,
    active: true
  }
];

export class PromotionApi {
  getAll() {
    try {
      const saved = localStorage.getItem(STORAGE_KEY);
      if (!saved) {
        localStorage.setItem(STORAGE_KEY, JSON.stringify(DEFAULT_PROMOTIONS));
        return DEFAULT_PROMOTIONS;
      }
      return JSON.parse(saved);
    } catch {
      return DEFAULT_PROMOTIONS;
    }
  }

  saveAll(promos) {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(promos));
    } catch (err) {
      console.error("Không thể lưu khuyến mãi:", err);
    }
  }

  create(promoData) {
    const list = this.getAll();
    const newPromo = {
      ...promoData,
      id: "PROMO_" + Date.now(),
      code: promoData.code ? promoData.code.trim().toUpperCase() : "",
      usedCount: 0,
      active: promoData.active !== undefined ? promoData.active : true
    };
    list.unshift(newPromo);
    this.saveAll(list);
    return newPromo;
  }

  update(id, promoData) {
    const list = this.getAll();
    const index = list.findIndex(p => p.id === id);
    if (index !== -1) {
      list[index] = {
        ...list[index],
        ...promoData,
        code: promoData.code ? promoData.code.trim().toUpperCase() : list[index].code
      };
      this.saveAll(list);
      return list[index];
    }
    throw new Error("Không tìm thấy mã khuyến mãi");
  }

  toggleStatus(id) {
    const list = this.getAll();
    const item = list.find(p => p.id === id);
    if (item) {
      item.active = !item.active;
      this.saveAll(list);
      return item;
    }
    throw new Error("Không tìm thấy mã khuyến mãi");
  }

  delete(id) {
    const list = this.getAll();
    const filtered = list.filter(p => p.id !== id);
    this.saveAll(filtered);
    return { success: true };
  }

  validateCode(code, orderTotal = 0) {
    if (!code || !code.trim()) {
      return { valid: false, message: "Vui lòng nhập mã khuyến mãi" };
    }
    const cleanCode = code.trim().toUpperCase();
    const list = this.getAll();
    const promo = list.find(p => p.code === cleanCode);

    if (!promo) {
      return { valid: false, message: "Mã khuyến mãi không tồn tại" };
    }
    if (!promo.active) {
      return { valid: false, message: "Mã khuyến mãi này đã tạm ngưng áp dụng" };
    }
    if (promo.minOrderAmount && orderTotal < promo.minOrderAmount) {
      return {
        valid: false,
        message: `Đơn hàng tối thiểu phải từ ${Number(promo.minOrderAmount).toLocaleString()} VNĐ để dùng mã này`
      };
    }

    let discountAmount = 0;
    if (promo.discountType === "PERCENT") {
      discountAmount = (orderTotal * Number(promo.discountValue)) / 100;
      if (promo.maxDiscount && discountAmount > promo.maxDiscount) {
        discountAmount = promo.maxDiscount;
      }
    } else {
      discountAmount = Number(promo.discountValue);
    }

    return {
      valid: true,
      promo,
      discountAmount: Math.min(discountAmount, orderTotal),
      message: `Áp dụng mã ${promo.code} thành công!`
    };
  }
}

export const promotionApi = new PromotionApi();

