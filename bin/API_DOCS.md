# TÀI LIỆU QUY CHUẨN REST API — WEBGYM (DoAn)
> **Phiên bản:** 1.0.0  
> **Base URL (Local):** `http://localhost:8080/api`  
> **Content-Type:** `application/json`  
> **Mục đích:** Bản giao ước API (API Contract) giữa Frontend và Backend cho hệ thống quản lý phòng gym.

---

## MỤC LỤC
1. [Quy chuẩn định dạng Response chung](#1-quy-chuẩn-định-dạng-response-chung)
2. [Bảng mã trạng thái HTTP (Status Codes)](#2-bảng-mã-trạng-thái-http-status-codes)
3. [Chi tiết các Endpoint API](#3-chi-tiết-các-endpoint-api)
   - [Hệ thống & Kiểm tra (System & Health)](#1-hệ-thống--kiểm-tra-system--health)
   - [Xác thực & Người dùng (Auth & Users)](#2-xác-thực--người-dùng-auth--users)
   - [Gói tập Gym (Gym Packages)](#3-gói-tập-gym-gym-packages)
   - [Sản phẩm & Thực phẩm bổ sung (Products)](#4-sản-phẩm--thực-phẩm-bổ-sung-products)
   - [Đơn hàng & Đăng ký gói tập (Orders)](#5-đơn-hàng--đăng-ký-gói-tập-orders)
4. [Ví dụ gọi API bằng JavaScript (Fetch & Axios)](#4-ví-dụ-gọi-api-bằng-javascript-fetch--axios)

---

## 1. Quy chuẩn định dạng Response chung

### Phản hồi thành công (Success Response)
```json
{
  "success": true,
  "message": "Thao tác thành công",
  "data": { ... } // hoặc [ ... ] nếu là danh sách
}
```

### Phản hồi thất bại (Error Response)
```json
{
  "success": false,
  "status": 400,
  "message": "Dữ liệu gửi lên không hợp lệ",
  "errors": {
    "phone": "Số điện thoại không đúng định dạng",
    "password": "Mật khẩu phải từ 8 ký tự trở lên"
  }
}
```

---

## 2. Bảng mã trạng thái HTTP (Status Codes)

| Mã | Tên | Ý nghĩa |
|---|---|---|
| **200** | OK | Lấy dữ liệu (GET) hoặc cập nhật (PUT) thành công |
| **201** | Created | Tạo mới thành công (Đăng ký tài khoản, đặt đơn hàng) |
| **400** | Bad Request | Dữ liệu gửi lên sai định dạng hoặc thiếu thông tin bắt buộc |
| **401** | Unauthorized | Chưa đăng nhập hoặc token không hợp lệ |
| **403** | Forbidden | Không có quyền (Ví dụ: Khách hàng gọi API dành cho Admin) |
| **404** | Not Found | Không tìm thấy dữ liệu theo ID |
| **500** | Internal Server Error | Lỗi hệ thống server |

---

## 3. Chi tiết các Endpoint API

### 1. Hệ thống & Kiểm tra (System & Health)

#### `GET /api/health`
Kiểm tra xem Backend server phòng gym có đang chạy hay không.

- **Response (200 OK):**
```json
{
  "application": "WebGym",
  "status": "UP"
}
```

---

### 2. Xác thực & Người dùng (Auth & Users)

#### `POST /api/auth/register`
Đăng ký hội viên mới.

- **Request Body:**
```json
{
  "username": "hoivien01",
  "password": "Password@123",
  "fullName": "Trần Văn Gymmer",
  "email": "gymmer@gmail.com",
  "phone": "0987654321",
  "gender": "MALE",
  "dateOfBirth": "2000-05-15",
  "address": "Số 10 Võ Văn Ngân, Thủ Đức"
}
```

- **Response (201 Created):**
```json
{
  "success": true,
  "message": "Đăng ký tài khoản hội viên thành công!",
  "data": {
    "id": 1,
    "username": "hoivien01",
    "fullName": "Trần Văn Gymmer",
    "role": "CUSTOMER"
  }
}
```

#### `POST /api/auth/login`
Đăng nhập vào hệ thống.

- **Request Body:**
```json
{
  "username": "hoivien01",
  "password": "Password@123"
}
```

- **Response (200 OK):**
```json
{
  "success": true,
  "message": "Đăng nhập thành công!",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "user": {
      "id": 1,
      "username": "hoivien01",
      "fullName": "Trần Văn Gymmer",
      "role": "CUSTOMER"
    }
  }
}
```

---

### 3. Gói tập Gym (Gym Packages)

#### `GET /api/gym-packages`
Lấy danh sách các gói tập (1 tháng, 3 tháng, 1 năm, có PT kèm...).

- **Response (200 OK):**
```json
{
  "success": true,
  "data": [
    {
      "id": 1,
      "code": "GYM-1M",
      "name": "Gói Tập Gym 1 Tháng Standard",
      "description": "Tập luyện không giới hạn khung giờ, miễn phí tủ đồ",
      "durationDays": 30,
      "price": 450000.00,
      "active": true
    },
    {
      "id": 2,
      "code": "GYM-VIP-1Y",
      "name": "Gói Hội Viên VIP 1 Năm + PT Kèm",
      "description": "Tập cả gym, yoga, xông hơi và 10 buổi PT",
      "durationDays": 365,
      "price": 4500000.00,
      "active": true
    }
  ]
}
```

#### `GET /api/gym-packages/{id}`
Lấy chi tiết một gói tập theo ID.

- **Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "id": 1,
    "code": "GYM-1M",
    "name": "Gói Tập Gym 1 Tháng Standard",
    "description": "Tập luyện không giới hạn khung giờ, miễn phí tủ đồ",
    "durationDays": 30,
    "price": 450000.00,
    "active": true
  }
}
```

---

### 4. Sản phẩm & Thực phẩm bổ sung (Products)

#### `GET /api/products`
Lấy danh sách sản phẩm bán kèm (Whey protein, Creatine, găng tay tập, bình lắc...).

- **Query Parameters:**
  - `category` *(tùy chọn)*: Lọc theo danh mục (`WHEY`, `EQUIPMENT`, `DRINK`)
  - `search` *(tùy chọn)*: Tìm kiếm theo tên sản phẩm

- **Response (200 OK):**
```json
{
  "success": true,
  "data": [
    {
      "id": 1,
      "sku": "WHEY-GOLD-5LBS",
      "name": "Whey Gold Standard 100% 5lbs",
      "description": "Bổ sung protein tinh khiết phát triển cơ bắp",
      "category": "SUPPLEMENT",
      "price": 1650000.00,
      "stockQuantity": 25,
      "imageUrl": "/image/products/whey-gold.png",
      "active": true
    },
    {
      "id": 2,
      "sku": "GLOVE-PRO",
      "name": "Găng Tay Tập Gym Có Đệm Cổ Tay",
      "description": "Chống chai tay và bảo vệ cổ tay khi nâng tạ nặng",
      "category": "EQUIPMENT",
      "price": 180000.00,
      "stockQuantity": 50,
      "imageUrl": "/image/products/gang-tay.png",
      "active": true
    }
  ]
}
```

---

### 5. Đơn hàng & Đăng ký gói tập (Orders)

#### `POST /api/orders`
Tạo đơn mua hàng hoặc đăng ký gói tập.

- **Request Body:**
```json
{
  "customerId": 1,
  "paymentMethod": "BANK_TRANSFER", // CASH, BANK_TRANSFER, CARD
  "packageId": 1, // ID gói tập nếu có đăng ký gói
  "items": [
    {
      "productId": 2,
      "quantity": 1,
      "price": 180000.00
    }
  ]
}
```

- **Response (201 Created):**
```json
{
  "success": true,
  "message": "Tạo đơn hàng thành công!",
  "data": {
    "orderCode": "GYM-ORD-000123",
    "total": 630000.00,
    "status": "PENDING",
    "paymentMethod": "BANK_TRANSFER",
    "createdAt": "2026-09-28T14:40:00"
  }
}
```

---

## 4. Ví dụ gọi API bằng JavaScript (Fetch & Axios)

### Ví dụ tải danh sách gói tập ra giao diện Web:

```javascript
const API_BASE_URL = "http://localhost:8080/api";

// 1. Tải danh sách gói tập gym
async function loadGymPackages() {
    try {
        const response = await fetch(`${API_BASE_URL}/gym-packages`);
        const result = await response.json();

        if (result.success) {
            const container = document.getElementById("package-list");
            container.innerHTML = ""; // Xóa dữ liệu cũ

            result.data.forEach(pkg => {
                const card = document.createElement("div");
                card.className = "package-card";
                card.innerHTML = `
                    <h3>${pkg.name}</h3>
                    <p>${pkg.description}</p>
                    <p class="price">${Number(pkg.price).toLocaleString()} VNĐ</p>
                    <button onclick="registerPackage(${pkg.id})">Đăng Ký Ngay</button>
                `;
                container.appendChild(card);
            });
        }
    } catch (error) {
        console.error("Không thể tải danh sách gói tập:", error);
    }
}

// 2. Đăng ký gói tập
async function registerPackage(packageId) {
    const payload = {
        customerId: 1, // Lấy ID của user đang đăng nhập
        paymentMethod: "BANK_TRANSFER",
        packageId: packageId,
        items: []
    };

    try {
        const response = await fetch(`${API_BASE_URL}/orders`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });

        const result = await response.json();
        if (response.ok) {
            alert(`Đăng ký thành công! Mã đơn: ${result.data.orderCode}`);
        } else {
            alert("Lỗi: " + result.message);
        }
    } catch (err) {
        console.error("Lỗi gửi dữ liệu:", err);
    }
}
```
