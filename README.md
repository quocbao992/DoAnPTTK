# DoAnPTTK — WebGym Backend

Backend hệ thống quản lý phòng gym xây dựng trên nền tảng **Spring Boot 3** và **Microsoft SQL Server**.

---

## 🛠 Công nghệ sử dụng

- **Java**: 17+
- **Framework**: Spring Boot 3.4.4 (Spring Web, Spring JDBC, Spring Security, Validation)
- **Database**: Microsoft SQL Server 2022 (chạy qua Docker) / H2 Database (In-memory testing)
- **Build Tool**: Maven Wrapper (đã tích hợp sẵn, không cần cài Maven)
- **Containerization**: Docker & Docker Compose

---

## 📋 Yêu cầu môi trường cài đặt (Prerequisites)

Trước khi bắt đầu, máy tính của bạn cần có:

1. **Git**: Để clone mã nguồn.
2. **JDK 17 trở lên**: Kiểm tra bằng lệnh `java -version`.
   > Nếu chưa nhận lệnh `java`, hãy cấu hình biến môi trường `JAVA_HOME` trỏ tới thư mục cài đặt JDK 17 (ví dụ: `C:\Program Files\Java\jdk-17`) và thêm `%JAVA_HOME%\bin` vào `Path`.
3. **Docker Desktop**: Để chạy container Microsoft SQL Server. Kiểm tra bằng `docker --version`.
4. *(Khuyến nghị)* **DBeaver Community**: Công cụ quản trị CSDL trực quan, tải miễn phí tại [dbeaver.io](https://dbeaver.io).

---

## 🚀 Hướng dẫn Cài đặt & Chạy dự án (Quick Start)

Dành cho thành viên nhóm hoặc người mới clone dự án về máy:

### Bước 1: Clone dự án về máy

Mở terminal (PowerShell / Command Prompt / Terminal) và chạy:

```bash
git clone <URL_REPO_CUA_BAN>
cd DoAn
```

---

### Bước 2: Khởi động toàn bộ hệ thống bằng Docker (Khuyến nghị)

Hãy đảm bảo **Docker Desktop đã được bật** trên máy của bạn. Tại thư mục gốc của dự án (`DoAn`), chạy lệnh:

```bash
docker compose up --build -d
```

> **Cơ chế tự động:** Docker Compose sẽ build và khởi động đầy đủ 5 service:
> - `sqlserver` (SQL Server 2022, cổng `1433`)
> - `sqlserver-init` (tự động chạy `init.sql` theo cơ chế idempotent để tạo database **`DoAn`**, 9 bảng, index và dữ liệu mẫu)
> - `redis` (Redis 7, cổng `6379`)
> - `backend` (Spring Boot API, cổng `8080`, healthcheck `/api/health`)
> - `frontend` (React + Nginx SPA & reverse proxy `/api` -> `backend:8080`, cổng `3636`)

Sau khi các container ở trạng thái `healthy`:
- Truy cập giao diện web tại: `http://localhost:3636`
- Kiểm tra API Backend tại: `http://localhost:8080/api/health`

Kiểm tra trạng thái container:
```bash
docker compose ps
```

*(Nếu chỉ muốn chạy CSDL + Redis trên Docker để dev local Backend/Frontend bằng `mvnw` và `npm run dev`, chạy: `docker compose up -d sqlserver sqlserver-init redis`.)*

---

### Bước 3: (Tùy chọn) Kết nối xem CSDL bằng DBeaver

Để xem các bảng và dữ liệu trực quan:

1. Mở **DBeaver** -> Nhấn biểu tượng **New Database Connection** (`Ctrl + Shift + N`).
2. Chọn **Microsoft SQL Server** -> Bấm **Next**.
3. Điền thông tin kết nối:
   - **Host:** `localhost`
   - **Port:** `1433`
   - **Database:** `DoAn`
   - **Authentication:** `SQL Server Authentication`
   - **Username:** `sa`
   - **Password:** `WebGym@2026`
4. **Quan trọng (Tránh lỗi SSL/TLS của SQL Server 2022):**
   - Chuyển sang tab **Driver properties**.
   - Tìm thuộc tính `trustServerCertificate` -> đổi sang **`true`**.
5. Bấm **Test Connection** -> Khi báo thành công, bấm **Finish**.
6. Vào `DoAn` -> `Schemas` -> `dbo` -> `Tables` để xem 9 bảng dữ liệu.

---

### Bước 4: Khởi động ứng dụng Spring Boot

Tại thư mục gốc của dự án, chạy lệnh:

- Trên **Windows (PowerShell)**:
  ```powershell
  .\mvnw.cmd spring-boot:run
  ```
- Trên **macOS / Linux**:
  ```bash
  chmod +x mvnw
  ./mvnw spring-boot:run
  ```

> Ứng dụng sẽ tự động đọc cấu hình từ `application.properties` và kết nối trực tiếp đến CSDL SQL Server `DoAn` trên Docker Desktop (cổng 1433).

---

### Bước 5: Kiểm tra kết nối & API

Sau khi terminal hiển thị thông báo ứng dụng đã chạy trên cổng `8080`:

1. Kiểm tra trạng thái ứng dụng:
   - Mở trình duyệt truy cập: `http://localhost:8080/api/health`
   - Kết quả mong đợi:
     ```json
     {
       "application": "DoAnPTTK",
       "status": "UP"
     }
     ```
2. Bạn có thể sử dụng file test API có sẵn tại: `src/main/java/vn/doan/test-api.http` (dùng REST Client trong VS Code hoặc Postman) để test các endpoint đăng nhập, sản phẩm, gói tập, đơn hàng.

---

## 🗄️ Cấu trúc Cơ sở Dữ liệu & Dữ liệu mẫu (Seed Data)

Cơ sở dữ liệu `DoAn` gồm 9 bảng được thiết kế khớp 100% với Domain Model trong source code:

| Bảng | Mô tả | Domain Model |
|---|---|---|
| `users` | Tài khoản hệ thống (admin, user) | [User.java](src/main/java/vn/doan/domain/User.java) |
| `customer` | Thông tin khách hàng tập gym | [Customer.java](src/main/java/vn/doan/domain/Customer.java) |
| `product` | Sản phẩm/phụ kiện/whey protein | [Product.java](src/main/java/vn/doan/domain/Product.java) |
| `package` | Các gói tập gym (1 tháng, 3 tháng, VIP,...) | [Package.java](src/main/java/vn/doan/domain/Package.java) |
| `orders` | Đơn hàng mua gói tập / sản phẩm | [Order.java](src/main/java/vn/doan/domain/Order.java) |
| `order_items` | Chi tiết các món hàng trong đơn | [OrderItem.java](src/main/java/vn/doan/domain/OrderItem.java) |
| `payment` | Giao dịch thanh toán (MOMO, BANK_TRANSFER) | [Payment.java](src/main/java/vn/doan/domain/Payment.java) |
| `subscription` | Gói tập đã kích hoạt của khách hàng | [Subscription.java](src/main/java/vn/doan/domain/Subscription.java) |
| `invoices` | Hóa đơn bán hàng | [Invoices.java](src/main/java/vn/doan/domain/Invoices.java) |

### Tài khoản mẫu đăng nhập thử nghiệm:
Mật khẩu mặc định của tất cả các tài khoản mẫu dưới đây là: **`password`**

- **Quản trị viên (Admin):**
  - Username: `admin`
  - Email: `admin@doan.vn`
- **Khách hàng (User 1):**
  - Username: `nguyenvana`
  - Email: `vana@gmail.com`
- **Khách hàng (User 2):**
  - Username: `tranthib`
  - Email: `thib@gmail.com`

---

## 📁 Cấu trúc thư mục mã nguồn

```text
src/main/java/vn/doan/
├── DoAnApplication.java       # Lớp khởi chạy Spring Boot chính
├── config/                   # Cấu hình Spring Security, CORS,...
├── controller/               # REST API Controllers (nhận request & trả response)
├── domain/                   # Các Domain Entities & Enums nghiệp vụ
├── dto/                      # Data Transfer Objects (Request/Response)
├── repository/               # Tầng tương tác CSDL (Spring JDBC / RowMapper)
└── service/                  # Tầng xử lý nghiệp vụ chính (Business Logic)
```

---

## 📌 Các lệnh thường dùng

### Docker

| Thao tác | Lệnh |
|---|---|
| Khởi động toàn bộ stack (build + run) | `docker compose up --build -d` |
| Chỉ khởi động CSDL & Redis cho dev local | `docker compose up -d sqlserver sqlserver-init redis` |
| Xem trạng thái container | `docker compose ps` |
| Xem log các service | `docker compose logs -f backend frontend sqlserver` |
| Tắt hệ thống (giữ nguyên dữ liệu) | `docker compose stop` |
| Xóa container (xóa sạch cả dữ liệu để nạp lại) | `docker compose down -v` |

### Maven Wrapper

| Thao tác | Windows | macOS / Linux |
|---|---|---|
| Kiểm tra phiên bản | `.\mvnw.cmd -version` | `./mvnw -version` |
| Biên dịch dự án | `.\mvnw.cmd compile` | `./mvnw compile` |
| Chạy unit test | `.\mvnw.cmd test` | `./mvnw test` |
| Xóa cache & build lại | `.\mvnw.cmd clean test` | `./mvnw clean test` |
| Đóng gói file JAR | `.\mvnw.cmd clean package` | `./mvnw clean package` |

---

## ❓ Xử lý lỗi thường gặp (Troubleshooting)

### 1. `docker: command not found` hoặc không chạy được Docker Compose
- **Nguyên nhân:** Chưa bật Docker Desktop hoặc chưa cài Docker.
- **Cách khắc phục:** Mở ứng dụng **Docker Desktop**, chờ biểu tượng cá voi chuyển sang màu xanh (Engine running).

### 2. DBeaver báo lỗi `The driver could not establish a secure connection...`
- **Nguyên nhân:** SQL Server 2022 yêu cầu mã hóa kết nối TLS/SSL nhưng máy dùng chứng chỉ tự ký.
- **Cách khắc phục:** Trong cài đặt kết nối của DBeaver -> Tab **Driver properties** -> Đổi `trustServerCertificate` = `true`.

### 3. Cổng `8080` hoặc cổng `1433` đang bị ứng dụng khác chiếm dụng
- Với cổng `8080`: Chạy với tham số cổng khác:
  ```powershell
  .\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--server.port=8081"
  ```
- Với cổng `1433`: Kiểm tra xem máy bạn có đang cài SQL Server cục bộ không. Nếu có, hãy tạm dừng SQL Server Service trong `services.msc` hoặc đổi port ánh xạ trong `docker-compose.yml` (ví dụ `"14333:1433"`).

### 4. Lỗi `mvnw : The term 'mvnw' is not recognized`
- Trên PowerShell, bạn cần gõ rõ `.\mvnw.cmd` thay vì gõ `mvn` hoặc `mvnw`.
