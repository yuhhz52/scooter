<a id="readme-top"></a>

<!-- PROJECT SHIELDS -->
<p align="center">
  <a href="https://github.com/yuhhz52/scooter/graphs/contributors"><img src="https://img.shields.io/github/contributors/yuhhz52/scooter.svg?style=for-the-badge" alt="Người đóng góp"></a>
  <a href="https://github.com/yuhhz52/scooter/forks"><img src="https://img.shields.io/github/forks/yuhhz52/scooter.svg?style=for-the-badge" alt="Forks"></a>
  <a href="https://github.com/yuhhz52/scooter/stargazers"><img src="https://img.shields.io/github/stars/yuhhz52/scooter.svg?style=for-the-badge" alt="Stars"></a>
  <a href="https://github.com/yuhhz52/scooter/issues"><img src="https://img.shields.io/github/issues/yuhhz52/scooter.svg?style=for-the-badge" alt="Issues"></a>
</p>

<!-- PROJECT LOGO -->
<div align="center">
  <a href="https://github.com/yuhhz52/scooter">
    <img src="docs/horizon.svg" alt="Horizon" width="80" height="80">
  </a>
  <h1 align="center">HorizonShop</h1>
  <p align="center">
    Cửa hàng scooter điện với tính năng chọn phiên bản xe, đặt hàng và thanh toán qua VNPay.
    <br />
    <a href="#getting-started"><strong>Chạy thử dự án »</strong></a>
    <br /><br />
    <a href="http://localhost:5175">Demo local</a>
    &middot;
    <a href="https://github.com/yuhhz52/scooter/issues/new?labels=bug">Báo lỗi</a>
    &middot;
    <a href="https://github.com/yuhhz52/scooter/issues/new?labels=enhancement">Đề xuất tính năng</a>
  </p>
</div>

<!-- TABLE OF CONTENTS -->
<details>
  <summary>Mục lục</summary>
  <ol>
    <li><a href="#about-the-project">Giới thiệu</a>
      <ul>
        <li><a href="#built-with">Công nghệ</a></li>
        <li><a href="#structure">Cấu trúc thư mục</a></li>
      </ul>
    </li>
    <li><a href="#getting-started">Bắt đầu</a>
      <ul>
        <li><a href="#prerequisites">Yêu cầu</a></li>
        <li><a href="#installation">Cài đặt</a></li>
        <li><a href="#environment">Biến môi trường</a></li>
      </ul>
    </li>
    <li><a href="#usage">Hướng dẫn sử dụng</a>
      <ul>
        <li><a href="#commands">Lệnh thường dùng</a></li>
        <li><a href="#testing">Kiểm thử</a></li>
      </ul>
    </li>
    <li><a href="#roadmap">Lộ trình</a></li>
    <li><a href="#contributing">Đóng góp</a>
      <ul>
        <li><a href="#security">Bảo mật</a></li>
      </ul>
    </li>
    <li><a href="#license">Giấy phép</a></li>
    <li><a href="#contact">Liên hệ</a></li>
    <li><a href="#acknowledgments">Ghi nhận</a></li>
  </ol>
</details>

<!-- ABOUT THE PROJECT -->
<a id="about-the-project"></a>

## Giới thiệu

HorizonShop kết nối hai phần của một cửa hàng xe điện. Khách hàng có thể chọn xe theo thương hiệu, kiểm tra thông số và đặt mua. Đội ngũ cửa hàng quản lý danh mục, hình ảnh và đơn hàng trên cùng hệ thống.

- **Tài khoản** — Đăng ký, đăng nhập bằng email hoặc Google, quản lý hồ sơ và địa chỉ giao hàng.
- **Sản phẩm** — Duyệt bộ sưu tập theo thương hiệu, lọc sản phẩm, xem ảnh, thông số kỹ thuật, màu sắc và phiên bản xe.
- **Mua hàng** — Thêm sản phẩm vào giỏ hoặc mua ngay, thanh toán khi nhận hàng (COD) hoặc qua VNPay.
- **Đơn hàng** — Xem lịch sử, theo dõi trạng thái và hủy đơn khi đủ điều kiện.
- **Quản trị** — Quản lý danh mục, sản phẩm và hình ảnh, xem danh sách khách hàng và đơn hàng tại `/admin` với quyền `ROLE_ADMIN`.

<a id="built-with"></a>

### Công nghệ

| Thành phần | Công nghệ |
| --- | --- |
| Frontend | React 19, JavaScript, Vite 6, React Router 7, Redux Toolkit |
| Giao diện | Tailwind CSS 4, Material UI, React Admin |
| Backend | Java 21, Spring Boot 3.5, Spring Data JPA, Maven Wrapper |
| Xác thực | Spring Security, JWT, Google OAuth 2.0 |
| Cơ sở dữ liệu | PostgreSQL 16, Flyway |
| Cache | Redis 7 |
| Thanh toán và email | VNPay, SMTP |
| Kiểm thử | JUnit 5, Mockito, Spring MockMvc, Playwright |
| Hạ tầng | Docker, Docker Compose, Nginx |

<a id="structure"></a>

### Cấu trúc thư mục

<details>
<summary>Xem cấu trúc backend và frontend</summary>

```text
.
├── backend/
│   ├── src/main/
│   │   ├── java/com/yuhecom/shopecom/
│   │   │   ├── auth/            # Đăng nhập và phân quyền
│   │   │   ├── controller/      # REST API
│   │   │   ├── service/         # Xử lý nghiệp vụ
│   │   │   ├── repository/      # Truy vấn dữ liệu
│   │   │   └── entity/          # Mô hình dữ liệu JPA
│   │   └── resources/
│   │       └── db/migration/    # Flyway và dữ liệu mẫu
│   ├── src/test/                # Kiểm thử backend
│   ├── uploads/                 # Hình ảnh tải lên
│   └── pom.xml
├── frontend/
│   ├── src/
│   │   ├── app/                 # Router và Redux store
│   │   ├── core/                # Cấu hình và HTTP client
│   │   ├── features/            # Cửa hàng, tài khoản, checkout, quản trị
│   │   ├── services/            # Các hàm gọi API
│   │   └── shared/              # Component và tiện ích dùng chung
│   └── package.json
├── docker-compose.yml
├── .env.example
└── README.md
```

</details>

<p align="right">(<a href="#readme-top">Về đầu trang</a>)</p>

<!-- GETTING STARTED -->
<a id="getting-started"></a>

## Bắt đầu

Chạy PostgreSQL và Redis bằng Docker Compose. Backend và frontend chạy ở hai terminal riêng.

<a id="prerequisites"></a>

### Yêu cầu

Môi trường phát triển đề xuất gồm JDK 21, Node.js 22, npm, Docker và Docker Compose từ v2.24. Dự án đã có Maven Wrapper.

<a id="installation"></a>

### Cài đặt

**1. Tải mã nguồn và tạo file cấu hình**

```bash
git clone https://github.com/yuhhz52/scooter.git
cd scooter
cp .env.example .env
cp frontend/.env.example frontend/.env
```

Điền các [biến môi trường](#environment) trước khi chạy ứng dụng. Đặt `DB_PASSWORD` trùng với `POSTGRES_PASSWORD` và tạo hai khóa JWT riêng.

**2. Khởi động PostgreSQL, Redis và backend**

> [!IMPORTANT]
> Dùng cơ sở dữ liệu riêng cho môi trường phát triển. Khi Spring Boot khởi động, Flyway tự cập nhật cấu trúc bảng và nạp dữ liệu mẫu. Migration V901 có lệnh xóa dữ liệu và tạo tài khoản quản trị mẫu.

```bash
docker compose up -d --wait postgres redis
cd backend
sh ./mvnw spring-boot:run
```

**3. Khởi động frontend**

Mở terminal thứ hai tại thư mục gốc của dự án.

```bash
cd frontend
npm ci
npm run dev
```

<a id="environment"></a>

### Biến môi trường

Backend và Docker Compose dùng file `.env` ở thư mục gốc. Frontend dùng `frontend/.env`. Xem đầy đủ trong [mẫu backend và Compose](.env.example) và [mẫu frontend](frontend/.env.example).

| Biến | Mô tả | Ví dụ hoặc nguồn giá trị |
| --- | --- | --- |
| `POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD` | Khởi tạo PostgreSQL trong Docker | `shopecom`, `postgres`, mật khẩu local |
| `DB_URL` | Kết nối JDBC khi chạy backend trên máy | `jdbc:postgresql://localhost:5432/shopecom` |
| `DB_USERNAME`, `DB_PASSWORD` | Tài khoản kết nối từ Spring Boot | Khớp với tài khoản PostgreSQL |
| `REDIS_HOST`, `REDIS_PORT` | Kết nối Redis | `localhost`, `6379` |
| `JWT_AUTH_SECRET`, `JWT_REFRESH_SECRET` | Khóa ký access token và refresh token | Chạy `openssl rand -base64 48` riêng cho từng khóa |
| `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET` | Đăng nhập Google | Google Cloud Console |
| `APP_BASE_URL`, `APP_CORS_ORIGINS` | Địa chỉ cửa hàng và các origin được phép | `http://localhost:5175` |
| `APP_OAUTH2_REDIRECT_URI` | Trang React sau khi đăng nhập Google | `http://localhost:5175/oauth2/callback` |
| `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `MAIL_FROM` | Gửi email giao dịch | Nhà cung cấp SMTP |
| `VNPAY_TMN_CODE`, `VNPAY_HASH_SECRET` | Mã website và khóa ký giao dịch | VNPay Sandbox |
| `VNPAY_RETURN_URL` | Địa chỉ nhận kết quả thanh toán qua trình duyệt | `http://localhost:8080/api/orders/vnpay-return` |
| `VITE_API_BASE_URL` | Địa chỉ backend trong `frontend/.env` | `http://localhost:8080` |

Khi chạy theo hướng dẫn trên, đăng ký `http://localhost:8080/login/oauth2/code/google` làm redirect URI trong Google Cloud. Sau khi xử lý mã đăng nhập, Spring chuyển trình duyệt về `APP_OAUTH2_REDIRECT_URI`.

<p align="right">(<a href="#readme-top">Về đầu trang</a>)</p>

<!-- USAGE -->
<a id="usage"></a>

## Hướng dẫn sử dụng

Sau khi cả hai ứng dụng khởi động, mở [danh sách sản phẩm](http://localhost:5175/products), chọn một mẫu xe và phiên bản, rồi thêm vào [giỏ hàng](http://localhost:5175/cart-items). Để thử đặt hàng khi chưa cấu hình VNPay, chọn thanh toán khi nhận hàng (COD).

| Dịch vụ | Địa chỉ local |
| --- | --- |
| Cửa hàng | [localhost:5175](http://localhost:5175) |
| Quản trị | [localhost:5175/admin](http://localhost:5175/admin) |
| API sản phẩm | [localhost:8080/api/products](http://localhost:8080/api/products) |
| Swagger UI | [localhost:8080/v1/swagger-ui](http://localhost:8080/v1/swagger-ui) |
| Trạng thái backend | [localhost:8080/actuator/health](http://localhost:8080/actuator/health) |
<a id="commands"></a>

### Lệnh thường dùng

| Thư mục | Lệnh | Chức năng |
| --- | --- | --- |
| Gốc | `docker compose up -d --wait postgres redis` | Khởi động PostgreSQL và Redis |
| Gốc | `docker compose ps` | Xem trạng thái container |
| Gốc | `docker compose stop postgres redis` | Dừng hai dịch vụ dữ liệu |
| `backend/` | `sh ./mvnw spring-boot:run` | Chạy Spring Boot |
| `backend/` | `sh ./mvnw test` | Chạy kiểm thử backend |
| `backend/` | `sh ./mvnw clean verify` | Biên dịch, kiểm thử và đóng gói JAR |
| `frontend/` | `npm run dev` | Chạy Vite |
| `frontend/` | `npm run lint` | Kiểm tra mã nguồn bằng ESLint |
| `frontend/` | `npm run build` | Tạo bản build trong `dist/` |
| `frontend/` | `npm run test:e2e` | Chạy Playwright với backend kiểm thử đã chuẩn bị |
| `frontend/` | `npm run preview` | Xem thử bản build |

<a id="testing"></a>

### Kiểm thử

Trước khi tạo Pull Request, trỏ backend tới cơ sở dữ liệu kiểm thử riêng và chạy từ thư mục gốc.

```bash
(cd backend && sh ./mvnw clean verify)
(cd frontend && npm run lint)
(cd frontend && npm run build)
```

Bộ [kiểm thử backend](backend/src/test) bao gồm xử lý đơn hàng, VNPay, ánh xạ dữ liệu và xử lý ngoại lệ. [Bộ E2E Playwright](frontend/e2e/checkout.spec.js) đặt đơn COD từ trang sản phẩm qua hai luồng **Mua ngay** và **Giỏ hàng**. Mỗi test đối chiếu mã đơn hiển thị với lịch sử đơn trên API, kiểm tra sản phẩm, số lượng, phương thức thanh toán và tổng tiền dương.

[GitHub Actions](.github/workflows/pull-request.yml) chạy Maven verify, ESLint, Vite build và Playwright trên Pull Request. Workflow khởi tạo PostgreSQL và Redis riêng, dùng [cấu hình kiểm thử](frontend/e2e/test.env) và [dữ liệu mẫu](frontend/e2e/seed.sql). Các giá trị này chỉ dành cho môi trường kiểm thử tạm thời.

Khi thay đổi luồng mua hàng, kiểm tra cả mua ngay và thanh toán từ giỏ hàng. Với VNPay Sandbox, thử giao dịch thành công và giao dịch bị hủy, sau đó đối chiếu trạng thái đơn trong tài khoản khách hàng.

<p align="right">(<a href="#readme-top">Về đầu trang</a>)</p>

<!-- ROADMAP -->
<a id="roadmap"></a>

## Lộ trình

- [x] Danh mục, bộ sưu tập và biến thể sản phẩm
- [x] Giỏ hàng, mua ngay, COD và VNPay
- [x] Đăng nhập Google và quản lý tài khoản
- [x] Kiểm thử đầu cuối cho luồng mua ngay và đặt hàng từ giỏ với COD
- [x] Tự động chạy kiểm thử backend và kiểm tra frontend trên Pull Request

Xem [danh sách issue][issues-url] để theo dõi lỗi và đề xuất mới.

<p align="right">(<a href="#readme-top">Về đầu trang</a>)</p>

<!-- CONTRIBUTING -->
<a id="contributing"></a>

## Đóng góp

1. Tạo nhánh từ `main` theo dạng `feat/ten-tinh-nang` hoặc `fix/ten-loi`.
2. Viết commit theo Conventional Commits, ví dụ `fix(cart): recalculate total after quantity change`.
3. Chạy các bước [kiểm thử](#testing) liên quan.
4. Mở Pull Request vào `main`, mô tả thay đổi, kết quả kiểm thử và đính kèm ảnh nếu có thay đổi giao diện.

<a id="security"></a>

### Bảo mật

- Không commit file `.env`, mật khẩu hoặc khóa API. Chỉ đưa cấu hình công khai vào các biến `VITE_*`.
- Không đưa thông tin khách hàng, token hoặc chi tiết lỗ hổng lên issue công khai.
- Nếu phát hiện lỗ hổng, liên hệ riêng với người duy trì dự án. Repo chưa công bố địa chỉ email bảo mật riêng.

### Người đóng góp

[Xem các thành viên và lịch sử đóng góp trên GitHub][contributors-url].

<p align="right">(<a href="#readme-top">Về đầu trang</a>)</p>

<!-- LICENSE -->
<a id="license"></a>

## Giấy phép

Kho mã nguồn chưa có tệp `LICENSE`. Hãy liên hệ với chủ sở hữu để xác nhận quyền sử dụng và phân phối lại mã nguồn.

<p align="right">(<a href="#readme-top">Về đầu trang</a>)</p>

<!-- CONTACT -->
<a id="contact"></a>

## Liên hệ

- Chủ sở hữu dự án — [@yuhhz52](https://github.com/yuhhz52)
- Mã nguồn — [yuhhz52/scooter](https://github.com/yuhhz52/scooter)
- Góp ý và báo lỗi thông thường — [GitHub Issues][issues-url]

<p align="right">(<a href="#readme-top">Về đầu trang</a>)</p>

<!-- ACKNOWLEDGMENTS -->
<a id="acknowledgments"></a>

## Ghi nhận

- [Best-README-Template](https://github.com/othneildrew/Best-README-Template) của Othneil Drew cung cấp bố cục cho tài liệu này.
- [Shields.io](https://shields.io/) cung cấp các huy hiệu GitHub.
- [React Admin](https://marmelab.com/react-admin/) cung cấp các thành phần giao diện quản trị.

<p align="right">(<a href="#readme-top">Về đầu trang</a>)</p>

<!-- MARKDOWN LINKS -->
[contributors-url]: https://github.com/yuhhz52/scooter/graphs/contributors
[issues-url]: https://github.com/yuhhz52/scooter/issues
