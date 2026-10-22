# HƯỚNG DẪN PHÁT TRIỂN FRONTEND — WEBGYM

---

## 1. KHỞI ĐỘNG DỰ ÁN

```bash
cd D:\CongNghePhanMem\DoAn\frontend
npm install
npm run dev
```
Truy cập: `http://localhost:3000` (Backend chạy ở `http://localhost:8080`).

---

## 2. QUY TRÌNH 4 BƯỚC LÀM 1 CHỨC NĂNG

Mỗi thành viên làm tính năng theo đúng 4 bước:

```text
[1. Model OOP]        -->  [2. API Client]      -->  [3. Component]      -->  [4. Page]
src/models/TenModel.js     src/api/tenApi.js         src/components/...jsx     src/pages/...jsx
```

### Bước 1: Viết Class OOP (`src/models/`)
Tạo class chứa thuộc tính và các phương thức xử lý (tính tiền, kiểm tra trạng thái):
```javascript
export class GymPackage {
  constructor(data = {}) {
    this.id = data.id || "";
    this.name = data.name || "";
    this.price = Number(data.price) || 0;
  }

  formatPrice() {
    return new Intl.NumberFormat("vi-VN", { style: "currency", currency: "VND" }).format(this.price);
  }
}
```

### Bước 2: Viết hàm gọi API (`src/api/`)
Dùng `httpClient` để gọi Backend và map dữ liệu về Class OOP:
```javascript
import { httpClient } from "../core/httpClient.js";
import { GymPackage } from "../models/GymPackage.js";

export const packageApi = {
  async getAll() {
    const data = await httpClient.get("/api/package");
    return data.map(item => new GymPackage(item));
  }
};
```

### Bước 3: Viết Component hiển thị (`src/components/`)
Nhận object Model từ props và gọi các hàm nghiệp vụ:
```jsx
export default function PackageCard({ pkg }) {
  return (
    <div className="package-card">
      <h3>{pkg.name}</h3>
      <p>{pkg.formatPrice()}</p>
    </div>
  );
}
```

### Bước 4: Viết Trang (`src/pages/`)
Dùng `useState` và `useEffect` để lấy dữ liệu từ API và render:
```jsx
import React, { useState, useEffect } from "react";
import { packageApi } from "../api/packageApi.js";
import PackageCard from "../components/PackageCard.jsx";

export default function PackagesPage() {
  const [list, setList] = useState([]);

  useEffect(() => {
    packageApi.getAll().then(setList);
  }, []);

  return (
    <div className="package-grid">
      {list.map(item => <PackageCard key={item.id} pkg={item} />)}
    </div>
  );
}
```

---

## 3. PHÂN CÔNG CÔNG VIỆC

| Thành viên | Module | File Model (`src/models/`) | File API (`src/api/`) | File Trang (`src/pages/`) |
| :--- | :--- | :--- | :--- | :--- |
| **Phần 1** | Gói tập & Sản phẩm | `GymPackage.js`, `Product.js` | `packageApi.js`, `productApi.js` | `PackagesPage.jsx`, `ProductsPage.jsx` |
| **Phần 2** | Đăng nhập, Đăng ký, Hội viên | `User.js`, `Customer.js` | `authApi.js`, `customerApi.js` | `LoginPage.jsx`, `RegisterPage.jsx` |
| **Phần 3** | Giỏ hàng | `Cart.js`, `CartItem.js` | `cartApi.js` | `CartPage.jsx` |
| **Phần 4** | Đơn hàng & Thanh toán | `Order.js`, `OrderItem.js`, `Payment.js` | `orderApi.js`, `paymentApi.js` | `CartPage.jsx` (Checkout), Order tracking |
| **Phần 5** | Quản trị & Báo cáo | `Invoice.js` | `analyticsApi.js`, `invoiceApi.js` | `AdminPage.jsx` |

---

## 4. QUY TẮC LÀM VIỆC
1. Không gọi trực tiếp `fetch()` trong component, bắt buộc thông qua `src/api/`.
2. Không viết logic định dạng/tính toán trong JSX, viết thành method trong `src/models/`.
3. Code tính năng mới: Tạo nhánh Git `feature/<ten-tinh-nang>`, test chạy xong mới tạo Pull Request.
