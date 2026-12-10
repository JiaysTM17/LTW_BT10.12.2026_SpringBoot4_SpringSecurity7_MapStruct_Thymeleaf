# 🔐 Bài Tập Lập Trình Web (10/12/2026) — Spring Boot 4.1.1 & Spring Security 7

> **Môn học:** Lập Trình Web (`WEBPR330479`) — Khoa CNTT, Trường ĐH Sư Phạm Kỹ Thuật TP.HCM (HCMUTE)  
> **Giảng viên hướng dẫn:** ThS. Nguyễn Hữu Trung  
> **Công nghệ cốt lõi:** Spring Boot `4.1.1` · Spring Security `7.1.x` · Java `21+` · Spring Data JPA / Hibernate · MapStruct `1.6.3` · Thymeleaf · SQL Server · Cloudinary · Spring Mail (OTP)

---

## 📌 Tổng Quan & Lý Do Tách Project

Theo yêu cầu đề bài gồm **3 bài ví dụ độc lập** với cấu trúc bảng (`User`, `Role`, `OtpToken`, `Product`), cơ chế xác thực và template engine khác nhau (không dùng chung schema), repository được tổ chức thành **3 Maven project tách biệt** để đảm bảo tính độc lập, chuẩn hóa và dễ chạy kiểm thử từng bài:

| Project | Thư mục | Artifact ID | Database | Điểm nhấn kỹ thuật |
| :--- | :--- | :--- | :--- | :--- |
| **Ví dụ 1** | [`vidu1-login-basic/`](./vidu1-login-basic) | `springboot1-8` | `webst4` | Login bằng **Email**, phân quyền `ADMIN` / `USER`, hiển thị thông tin user ở `header.html` bằng Thymeleaf Fragment (**không dùng Layout Dialect**), cấu hình `.env` |
| **Ví dụ 2** | [`vidu2-custom-login-dialect/`](./vidu2-custom-login-dialect) | `springboot1-9` | `webst9` | **Custom Login** bằng **Username hoặc Email**, `CustomUserDetails` tùy chỉnh hiển thị **Avatar + FullName + Username + Email + Role** ở `header.html`, sử dụng **Thymeleaf Layout Dialect** (`layout:decorate`), hỗ trợ `.env` |
| **Ví dụ 3** | [`vidu3-shop-otp-cloudinary-crud/`](./vidu3-shop-otp-cloudinary-crud) | `shop-springboot-4-1-1` | `webst3` | Hệ thống Shop hoàn chỉnh: **Register + OTP Email**, **Forgot/Reset Password OTP**, **Login Session Management**, **CRUD + Search + Pagination** cho `Users` & `Products`, đếm tổng User & số Product của từng User, **Upload/Delete ảnh Cloudinary**, **MapStruct** DTO ↔ Entity |

---

## 🏗️ Kiến Trúc Tổng Quát (Ví Dụ 3)

```mermaid
flowchart TD
    UI["Thymeleaf Views & Fragments (SSR + CSRF)"] --> C1["AuthController<br/>(Login, Register, OTP, Forgot/Reset)"]
    UI --> C2["UserController<br/>(ADMIN: CRUD, Search, Pagination)"]
    UI --> C3["ProductController<br/>(CRUD, Search, Pagination, Upload)"]
    UI --> C4["HomeController<br/>(Dashboard Thống Kê)"]

    C1 --> S1["AuthService / OtpService / EmailService"]
    C2 --> S2["UserService + UserMapper (MapStruct)"]
    C3 --> S3["ProductService + ProductMapper + CloudinaryService"]

    S1 --> SEC["Spring Security 7 (BCrypt, Session, CustomUserDetailsService)"]
    S1 --> R1["UserRepository / RoleRepository / OtpTokenRepository"]
    S2 --> R1
    S3 --> R2["ProductRepository"]

    R1 --> DB[("SQL Server (webst3 / webst4 / webst9)")]
    R2 --> DB
```

---

## ⚙️ Hướng Dẫn Cấu Hình Môi Trường & Chạy Project

### 1. Yêu cầu hệ thống
- **JDK:** Java 21 (khuyến nghị JDK 21 LTS; lưu ý Lombok chưa tương thích hoàn toàn AST của JDK 27+)
- **Maven:** Apache Maven 3.9+ / 3.10.0
- **Database:** Microsoft SQL Server (hoặc cấu hình H2 cho mục đích test)

### 2. Tạo Database trên SQL Server
Tạo 3 database tương ứng cho từng ví dụ (các bảng sẽ được Hibernate tự động sinh khi khởi chạy với `DDL_AUTO=update`):

```sql
CREATE DATABASE webst4; -- Ví dụ 1
CREATE DATABASE webst9; -- Ví dụ 2
CREATE DATABASE webst3; -- Ví dụ 3
```

> Với **Ví dụ 3**, có thể chạy thêm script [`vidu3-shop-otp-cloudinary-crud/sql/init-roles.sql`](./vidu3-shop-otp-cloudinary-crud/sql/init-roles.sql) (hoặc để `ShopApplication` tự động seed `ROLE_USER`, `ROLE_ADMIN` và tài khoản `admin` khi khởi động).

### 3. Cấu hình biến môi trường (`.env`)
Mỗi project đều có sẵn file `.env.example` (được tích hợp qua `spring.config.import=optional:file:.env[.properties]`). File `.env` thật đã được loại trừ trong `.gitignore` để bảo mật thông tin nhạy cảm.

Tại thư mục của ví dụ muốn chạy, sao chép `.env.example` thành `.env` và điền thông tin máy của bạn:

```bash
cp .env.example .env
```

Các biến cần cấu hình:
- `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`: Chuỗi kết nối SQL Server
- `SERVER_PORT`: Cổng chạy ứng dụng (`8080` cho Ví dụ 1 & 3, `8081` cho Ví dụ 2)
- `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`: Thông tin SMTP Gmail App Password (Ví dụ 3)
- `CLOUDINARY_CLOUD_NAME`, `CLOUDINARY_API_KEY`, `CLOUDINARY_API_SECRET`: Thông tin tài khoản Cloudinary (Ví dụ 3)

### 4. Chạy & Kiểm thử từng Project

```bash
# Kiểm thử tự động (sử dụng H2 in-memory profile 'test')
cd vidu1-login-basic && mvn test
cd ../vidu2-custom-login-dialect && mvn test
cd ../vidu3-shop-otp-cloudinary-crud && mvn test

# Khởi chạy ứng dụng với SQL Server
mvn spring-boot:run
```

---

## 🔑 Tài Khoản Khởi Tạo Mặc Định

| Project | Tài khoản Seed sẵn | Mật khẩu | Vai trò | Ghi chú |
| :--- | :--- | :--- | :--- | :--- |
| **Ví dụ 1** (`8080`) | `trungnh@hcmute.edu.vn` | `123456` | `ADMIN` | Đăng nhập bằng **Email** |
| **Ví dụ 2** (`8081`) | `user01` / `user01@gmail.com` | `123456` | `ROLE_USER` | Đăng nhập bằng **Username hoặc Email** |
| **Ví dụ 3** (`8080`) | `admin` | `123456` | `ROLE_ADMIN` | Hoặc đăng ký tài khoản mới qua `/register` + xác thực OTP Email |

---

## 📂 Cấu Trúc Thư Mục Repository

```text
LTW_BT10.12.2026_SpringBoot4_SpringSecurity7_MapStruct_Thymeleaf/
├── .gitignore
├── README.md
├── vidu1-login-basic/                  # Ví dụ 1: Spring Boot 4.1.1 + Security 7 + Thymeleaf Fragment
│   ├── .env.example
│   ├── pom.xml
│   └── src/
├── vidu2-custom-login-dialect/         # Ví dụ 2: Custom Login (Username/Email) + Layout Dialect
│   ├── .env.example
│   ├── pom.xml
│   └── src/
└── vidu3-shop-otp-cloudinary-crud/     # Ví dụ 3: Full Shop (OTP Mail, Cloudinary, MapStruct, CRUD)
    ├── .env.example
    ├── pom.xml
    ├── sql/init-roles.sql
    └── src/
```

---

## 🌐 Bảng Route & Phân Quyền (Ví Dụ 3)

| Route | Phương thức | Quyền truy cập | Chức năng |
| :--- | :--- | :--- | :--- |
| `/` | `GET` | Công khai (`permitAll`) | Dashboard thống kê `Total Users`, `Total Products` |
| `/login`, `/register`, `/verify-otp`, `/resend-register-otp` | `GET`, `POST` | Công khai (`permitAll`) | Đăng nhập, đăng ký & xác thực OTP qua email |
| `/forgot-password`, `/reset-password` | `GET`, `POST` | Công khai (`permitAll`) | Quên mật khẩu & đặt lại mật khẩu bằng OTP |
| `/products`, `/products/create`, `/products/edit/{id}`, `/products/delete/{id}` | `GET`, `POST` | Đã đăng nhập (`authenticated`) | CRUD + tìm kiếm + phân trang sản phẩm, upload/xóa ảnh Cloudinary |
| `/users`, `/users/create`, `/users/edit/{id}`, `/users/delete/{id}` | `GET`, `POST` | Chỉ `ROLE_ADMIN` | CRUD + tìm kiếm + phân trang user, đếm số sản phẩm theo từng user |

---

## ✅ Kết Quả Kiểm Thử (Verified)

Cả 3 project đã được biên dịch và chạy kiểm thử tích hợp (`SpringBootTest` + `MockMvc` + `H2` test profile) với JDK 21:
- `vidu1-login-basic`: **BUILD SUCCESS** (Context load, Admin seed, MapStruct, Login bằng Email & hiển thị `header.html`)
- `vidu2-custom-login-dialect`: **BUILD SUCCESS** (Custom Login bằng Username hoặc Email, `CustomUserDetails`, Avatar/FullName/Role tại `header.html`, Thymeleaf Layout Dialect)
- `vidu3-shop-otp-cloudinary-crud`: **BUILD SUCCESS** (Register + OTP, CRUD User & Product, phân quyền `ADMIN`/`USER`, đếm User/Product, `MockMvc` SSR views)
