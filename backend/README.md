# Backend – Mini E-commerce

## 1. Giới thiệu

Backend của dự án Mini E-commerce được xây dựng bằng Spring Boot, sử dụng MySQL làm hệ quản trị cơ sở dữ liệu chính và Spring Data JPA để làm việc với dữ liệu.

**Công nghệ sử dụng:**

| Công nghệ | Phiên bản / Vai trò |
|---|---|
| Java | 17 |
| Spring Boot | 4.1.1 |
| Maven | Maven Wrapper |
| MySQL | 8.0.16 trở lên |
| H2 Database | Database in-memory dành cho kiểm thử |
| Hibernate / JPA | ORM và quản lý persistence |

MySQL 8.0.16 trở lên được khuyến nghị để hỗ trợ thực thi các CHECK constraints trong database schema.

## 2. Yêu cầu môi trường

Trước khi chạy backend, cần cài đặt:

- JDK 17.
- MySQL Server.
- MySQL Workbench (khuyến nghị để quản lý database).
- IntelliJ IDEA hoặc IDE hỗ trợ Java.
- Git.

Kiểm tra phiên bản Java:

```powershell
java -version
```

Kiểm tra MySQL:

```sql
SELECT VERSION();
```

## 3. Clone repository

Clone repository:

```powershell
git clone https://github.com/MinhQuan2k3/mini-e-commerce.git
```

Di chuyển vào thư mục backend:

```powershell
cd mini-e-commerce/backend
```

## 4. Khởi tạo database

### 4.1. Tạo database và các bảng

Mở MySQL Workbench, kết nối đến MySQL Server.

Mở và thực thi file:

```text
database/schema.sql
```

File SQL nằm tại thư mục gốc repository, bên ngoài thư mục `backend`.

Sau khi thực thi thành công, database `mini_ecommerce` sẽ được tạo với 7 bảng:

- `users`
- `categories`
- `products`
- `carts`
- `cart_items`
- `orders`
- `order_items`

> **Lưu ý khi khởi tạo database:**
>
> - File `database/schema.sql` chỉ dùng để khởi tạo schema trên database mới, chưa có các bảng tương ứng. Đây không phải migration script và không được thiết kế để chạy lại trên database đã tồn tại đầy đủ các bảng.
>
> - Nếu cần khởi tạo lại từ đầu, phải xóa database `mini_ecommerce` hiện tại trước khi thực thi lại `database/schema.sql`. Có thể sử dụng lệnh SQL:
>
> ```sql
> DROP DATABASE mini_ecommerce;
> ```
>
> - **Cảnh báo:** Lệnh trên sẽ xóa toàn bộ database `mini_ecommerce`, bao gồm tất cả bảng và dữ liệu hiện có. Chỉ thực hiện khi đã sao lưu dữ liệu cần giữ và chắc chắn có thể khởi tạo lại database.

Kiểm tra database:

```sql
USE mini_ecommerce;

SHOW TABLES;
```

### 4.2. Tạo tài khoản ứng dụng

Backend cần một tài khoản MySQL có quyền truy cập database `mini_ecommerce`.

Có thể sử dụng tài khoản MySQL hiện có hoặc tạo tài khoản riêng cho ứng dụng. Không nên sử dụng tài khoản `root` làm tài khoản chạy ứng dụng trong môi trường triển khai.

Ví dụ tạo tài khoản riêng (thực hiện bằng tài khoản quản trị MySQL):

```sql
CREATE USER 'mini_ecommerce_app'@'localhost'
IDENTIFIED BY 'your_database_password';

GRANT ALL PRIVILEGES ON mini_ecommerce.*
TO 'mini_ecommerce_app'@'localhost';
```

Thay mật khẩu mẫu bằng mật khẩu riêng của bạn. Không đưa mật khẩu thật vào source code hoặc commit lên Git.

## 5. Cấu hình biến môi trường

### 5.1. Các biến môi trường

Backend sử dụng các biến sau:

| Biến | Mô tả |
|---|---|
| `DB_URL` | JDBC URL kết nối MySQL |
| `DB_USERNAME` | Tên tài khoản MySQL |
| `DB_PASSWORD` | Mật khẩu tài khoản MySQL |
| `ADMIN_EMAIL` | Email của tài khoản Admin mặc định |
| `ADMIN_PASSWORD` | Mật khẩu của tài khoản Admin mặc định |
| `SPRING_PROFILES_ACTIVE` | Profile Spring Boot cần kích hoạt, ví dụ `dev` |
| `CORS_ALLOWED_ORIGINS` | Danh sách origin được phép truy cập Backend qua CORS, phân cách bằng dấu phẩy |
| `JWT_SECRET` | Secret Base64 dùng để ký và xác thực JWT bằng thuật toán HS256 |

File `.env.example` tại thư mục gốc repository cung cấp giá trị mẫu cho các biến này.

Có thể sao chép `.env.example` thành `.env` để lưu thông tin cấu hình cá nhân. File `.env` đã được thêm vào `.gitignore`, không được commit lên Git.

**Lưu ý:** Spring Boot không tự động đọc file `.env`. Các biến môi trường cần được khai báo trong IntelliJ IDEA Run Configuration hoặc trong môi trường hệ điều hành trước khi chạy ứng dụng.

`ADMIN_EMAIL` và `ADMIN_PASSWORD` được sử dụng bởi `DataInitializer` để khởi tạo tài khoản Admin mặc định khi ứng dụng chạy.

Nếu một trong hai biến bị bỏ trống, tài khoản Admin sẽ không được tạo. Nếu email đã tồn tại, ứng dụng sẽ bỏ qua việc tạo tài khoản trùng lặp. Mật khẩu được mã hóa bằng BCrypt trước khi lưu vào database.

`CORS_ALLOWED_ORIGINS` là biến tùy chọn, dùng để cấu hình các origin được phép gửi cross-origin request đến Backend. Mỗi origin cần bao gồm scheme và port nếu có, ví dụ `http://localhost:5173`.

Có thể khai báo nhiều origin bằng cách phân cách bằng dấu phẩy. Không thêm dấu `/` ở cuối origin.

Nếu chưa xác định công cụ và port Frontend, có thể để biến này trống. Khi đó Backend không cho phép cross-origin request từ các origin bên ngoài. Cần cập nhật biến này khi bắt đầu tích hợp Frontend.

`JWT_SECRET` được sử dụng để ký và xác thực access token theo thuật toán HS256. Giá trị phải là chuỗi Base64 hợp lệ, sau khi giải mã phải có độ dài tối thiểu 32 byte.

Có thể tạo secret bằng một trong các lệnh sau:

**OpenSSL:**

```bash
openssl rand -base64 32
```

**PowerShell 7:**

```powershell
[Convert]::ToBase64String([System.Security.Cryptography.RandomNumberGenerator]::GetBytes(32))
```

Sao chép kết quả vào biến môi trường `JWT_SECRET`. Không sử dụng secret mẫu trong `.env.example` cho môi trường thực tế và tuyệt đối không commit secret thật lên Git.

### 5.2. Cấu hình trong IntelliJ IDEA

1. Mở project trong IntelliJ IDEA.
2. Chọn **Run → Edit Configurations**.
3. Chọn cấu hình chạy `BackendApplication`.
4. Tìm mục **Environment variables**.
5. Khai báo các biến:

```text
DB_URL=jdbc:mysql://localhost:3306/mini_ecommerce
DB_USERNAME=mini_ecommerce_app
DB_PASSWORD=your_database_password
ADMIN_EMAIL=admin@example.com
ADMIN_PASSWORD=your_admin_password
SPRING_PROFILES_ACTIVE=dev
CORS_ALLOWED_ORIGINS=http://localhost:<frontend-port>
JWT_SECRET=your_base64_encoded_jwt_secret
```

Thay các giá trị mẫu bằng thông tin thực tế trên máy cá nhân. Thay `<frontend-port>` bằng port thực tế của Frontend khi bắt đầu tích hợp. Nếu chưa triển khai Frontend, có thể để trống `CORS_ALLOWED_ORIGINS`.

`JWT_SECRET` phải được tạo riêng bằng phương pháp an toàn như hướng dẫn tại §5.1. Không sử dụng giá trị minh họa ở trên làm secret thực tế.

**Kích hoạt profile dev:**

Biến môi trường `SPRING_PROFILES_ACTIVE=dev` cho phép kích hoạt cấu hình dành cho môi trường phát triển tại `src/main/resources/application-dev.yml`.

Profile `dev` bật SQL logging (`show-sql`, `format_sql`) và DEBUG logging cho package `com.miniecommerce`.

Nếu không khai báo `SPRING_PROFILES_ACTIVE`, ứng dụng sử dụng cấu hình mặc định trong `application.yml`. Không nên bật SQL logging trong môi trường triển khai.

6. Nhấn **Apply → OK** để lưu cấu hình.

## 6. Chạy ứng dụng

### 6.1. Chạy bằng IntelliJ IDEA

- Mở class `BackendApplication`.
- Chọn Run để khởi động ứng dụng.
- Đảm bảo MySQL Server đang hoạt động và các biến môi trường đã được khai báo.

Ứng dụng mặc định sử dụng:

| Cấu hình | Giá trị |
|---|---|
| Server port | `8080` |
| Context path | `/api` |
| Database | `mini_ecommerce` |

### 6.2. Chạy bằng Maven Wrapper trên Windows

Mở PowerShell tại thư mục `backend` và khai báo biến môi trường cho phiên làm việc hiện tại:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/mini_ecommerce"
$env:DB_USERNAME = "mini_ecommerce_app"
$env:DB_PASSWORD = "your_database_password"

$env:ADMIN_EMAIL = "admin@example.com"
$env:ADMIN_PASSWORD = "your_admin_password"
$env:SPRING_PROFILES_ACTIVE = "dev"

$env:CORS_ALLOWED_ORIGINS = "http://localhost:<frontend-port>"
```

Khởi động ứng dụng:

```powershell
.\mvnw.cmd spring-boot:run
```

Các biến được khai báo bằng `$env:` chỉ có hiệu lực trong phiên PowerShell hiện tại và các tiến trình được khởi chạy từ phiên đó.

## 7. Chạy kiểm thử

### 7.1. Kiểm thử tự động bằng Maven

Tại thư mục `backend`, chạy:

```powershell
.\mvnw.cmd clean test
```

Profile `test` sử dụng H2 in-memory, độc lập với MySQL.

Cấu hình test nằm tại:

```text
src/test/resources/application-test.properties
```

H2 được bật chế độ tương thích MySQL thông qua `MODE=MySQL`.

Khi chạy test, không cần khởi động MySQL Server nếu các test chỉ sử dụng profile H2.

Integration Test cho CORS nằm tại:

```text
src/test/java/com/miniecommerce/backend/config/CorsConfigIntegrationTest.java
```

### 7.2. Kiểm thử API bằng Postman

Postman Collection là bộ kiểm thử API chính của dự án.

Các file cấu hình Postman nằm tại thư mục `postman/` ở thư mục gốc repository:

- `postman/Mini-Ecommerce-API.postman_collection.json`: định nghĩa các API requests và test scripts.
- `postman/Mini-Ecommerce-Local.postman_environment.json`: cấu hình môi trường kiểm thử local.

**Các bước thực hiện:**

1. Khởi động Backend và bảo đảm API có thể truy cập tại `http://localhost:8080`. Nếu sử dụng Postman Web, cần kết nối Postman Desktop Agent để gửi requests đến localhost.
2. Mở Postman và import hai file JSON ở trên.
3. Chọn Environment `Mini E-commerce - Local`.
4. Kiểm tra biến `baseUrl` có giá trị `http://localhost:8080/api`.
5. Cấu hình thông tin tài khoản Admin trong Environment:
   - `adminEmail`: email phải trùng với giá trị `ADMIN_EMAIL` đã cấu hình cho Backend.
   - `adminPassword`: mật khẩu phải trùng với giá trị `ADMIN_PASSWORD` đã cấu hình cho Backend.
   - Không commit email và mật khẩu thực tế hoặc thông tin đăng nhập cá nhân lên Git.
6. Nếu chưa có Customer dùng để kiểm thử, chạy request `Register Customer` trong nhóm `Authentication` để tạo tài khoản. Request này cần được thực hiện trước `Login Customer`.
7. Chạy request `Login Customer` để lấy Customer access token hoặc `Login Admin` để lấy Admin access token. Collection sẽ lưu access token nhận được vào Environment để sử dụng cho các request tiếp theo.
8. Mở Collection `Mini E-commerce API`, chọn **New Run** trong Collection Runner và chạy toàn bộ requests theo thứ tự folder mặc định. Bảo đảm Environment `Mini E-commerce - Local` được chọn và các requests cần thiết được đưa vào lần chạy.

**Lưu ý về Collection Runner:** Nếu kéo thả để thay đổi thứ tự requests hoặc bỏ chọn một số requests, cấu hình lần chạy có thể không còn giữ thứ tự mặc định. Khi sử dụng **Rerun**, cần kiểm tra lại danh sách và thứ tự requests trước khi chạy, đặc biệt là các requests phụ thuộc dữ liệu được tạo từ những bước trước. Nếu muốn chạy lại toàn bộ Collection theo thứ tự mặc định, nên tạo một **New Run** và kiểm tra lại cấu hình.

Collection được tổ chức thành các nhóm theo thứ tự:

1. `Authentication`
2. `Admin Categories`
3. `Public Categories`
4. `Admin Products`
5. `Products`
6. `Cart`
7. `Orders`
8. `My Orders`
9. `Cleanup`

**Mô tả nhóm Cart:**

Nhóm `Cart` kiểm thử các nghiệp vụ giỏ hàng dành cho Customer, bao gồm:

- Lấy thông tin Cart hiện tại.
- Thêm Product vào Cart.
- Tăng quantity khi thêm Product đã tồn tại trong Cart.
- Kiểm tra trường hợp quantity vượt quá stock.
- Xác minh Cart không bị thay đổi khi thao tác thêm Product thất bại.
- Cập nhật quantity của CartItem.
- Xóa CartItem.
- Kiểm tra quyền truy cập Cart: Guest nhận `401 Unauthorized`, Admin nhận `403 Forbidden`.

Các requests trong nhóm `Cart` sử dụng `customerAccessToken`, được tạo từ request `Login Customer`. Khi chạy toàn bộ Collection, cần giữ thứ tự mặc định để các requests sử dụng dữ liệu được tạo từ những bước trước.

**Mô tả nhóm Orders:**

Nhóm `Orders` kiểm thử nghiệp vụ Checkout dành cho Customer, bao gồm 14 requests theo thứ tự:

1. `Prepare Cart For Checkout`: Thêm Product vào Cart với quantity bằng 2 để chuẩn bị dữ liệu cho trường hợp Checkout thành công.
2. `Checkout - Success`: Kiểm tra Checkout thành công, xác minh Order, OrderItem, trạng thái `PENDING`, Payment Status `UNPAID` và lưu `orderId` vào Environment.
3. `Checkout - Empty Cart`: Kiểm tra Checkout khi Cart rỗng và xác minh API trả về `409 Conflict`.
4. `Checkout - Invalid Phone`: Kiểm tra validation khi số điện thoại giao hàng không hợp lệ và xác minh API trả về `400 Bad Request`.
5. `Checkout - Guest Access`: Kiểm tra Guest không được phép Checkout và nhận `401 Unauthorized`.
6. `Checkout - Admin Access`: Kiểm tra Admin không được phép sử dụng API Checkout dành cho Customer và nhận `403 Forbidden`.
7. `Prepare Cart For Insufficient Stock`: Thêm lại Product vào Cart với quantity bằng 2 để chuẩn bị kiểm tra trường hợp không đủ tồn kho.
8. `Set Product Stock - 1`: Cập nhật tồn kho Product xuống 1, thấp hơn quantity trong Cart, nhằm tạo điều kiện kiểm thử thiếu tồn kho.
9. `Checkout - Insufficient Stock`: Kiểm tra Checkout thất bại khi tồn kho không đủ và xác minh API trả về `409 Conflict`.
10. `Set Product Inactive`: Chuyển Product sang trạng thái `INACTIVE` để chuẩn bị kiểm tra trường hợp Product không còn hoạt động.
11. `Checkout - Inactive Product`: Kiểm tra Checkout thất bại khi Cart chứa Product không hoạt động và xác minh API trả về `409 Conflict`.
12. `Restore Product`: Khôi phục Product về trạng thái `ACTIVE` và tồn kho 20 để tránh ảnh hưởng đến các bước kiểm thử tiếp theo.
13. `Check Cart Before Checkout Cleanup`: Kiểm tra CartItem vẫn được giữ lại sau các lần Checkout thất bại, xác minh quantity vẫn bằng 2.
14. `Cleanup Cart After Checkout Tests`: Xóa CartItem được tạo trong các bước kiểm thử Checkout để dọn dữ liệu.

Các requests trong nhóm `Orders` sử dụng `customerAccessToken` cho những thao tác yêu cầu quyền Customer. Các requests cập nhật Product sử dụng Admin Bearer Token từ biến `adminAccessToken`.

**Lưu ý:** Thứ tự các requests trong nhóm `Orders` có ý nghĩa nghiệp vụ và phụ thuộc dữ liệu giữa các bước. Không nên tự ý thay đổi thứ tự khi chạy toàn bộ nhóm.

**Mô tả nhóm My Orders:**

Nhóm `My Orders` kiểm thử chức năng quản lý đơn hàng của Customer, bao gồm:

- Lấy danh sách đơn hàng của Customer hiện tại.
- Lọc danh sách đơn hàng theo trạng thái.
- Xem chi tiết một đơn hàng theo ID.
- Kiểm tra dữ liệu đơn hàng và các OrderItem trong kết quả trả về.
- Hủy đơn hàng đang ở trạng thái `PENDING` và xác minh trạng thái chuyển thành `CANCELLED`.
- Kiểm tra Customer không thể hủy lại đơn hàng đã `CANCELLED` và API trả về `409 Conflict`.
- Kiểm tra API trả về `404 Not Found` khi hủy đơn hàng không tồn tại.
- Kiểm tra Admin không được phép hủy đơn hàng của Customer và nhận `403 Forbidden`.
- Kiểm tra quyền truy cập danh sách đơn hàng: Guest nhận `401 Unauthorized`, Admin nhận `403 Forbidden`.

Các requests trong nhóm `My Orders` sử dụng `customerAccessToken` cho các thao tác của Customer. Riêng request `Cancel Order - Admin Forbidden` và `Get My Orders - Admin Forbidden` sử dụng `adminAccessToken` để kiểm tra quyền truy cập của Admin.

Nhóm `My Orders` sử dụng dữ liệu đơn hàng được tạo từ request `Checkout - Success` trong nhóm `Orders`. Biến `orderId` được lưu vào Environment sau khi Checkout thành công và được sử dụng cho các request xem chi tiết, hủy đơn và kiểm tra quyền.

**Lưu ý:** Thứ tự requests trong nhóm `My Orders` có ý nghĩa nghiệp vụ. Các request lấy danh sách, lọc và xem chi tiết đơn hàng cần chạy trước `Cancel Order - Success`, vì request này chuyển trạng thái đơn hàng từ `PENDING` sang `CANCELLED`. Các request hủy đơn tiếp theo phụ thuộc vào trạng thái sau khi hủy thành công.

**Lưu ý về xác thực:**

- `POST /auth/register` và `POST /auth/login` là các endpoint công khai.
- Request `Login Customer` sử dụng thông tin Customer để lấy access token có role `CUSTOMER` và lưu vào biến `customerAccessToken`.
- Request `Login Admin` sử dụng `adminEmail` và `adminPassword` để lấy access token có role `ADMIN` và lưu vào biến `adminAccessToken`.
- Request `Get Current User` sử dụng Admin access token để kiểm tra thông tin người dùng hiện tại.
- Request `Customer Access Admin API` sử dụng Customer access token để kiểm tra rằng Customer không được phép truy cập Admin API và phải nhận `403 Forbidden`.
- Các nhóm `Admin Categories`, `Admin Products` và `Cleanup` sử dụng Bearer Token lấy từ biến `adminAccessToken`.

Khi chạy riêng một request yêu cầu xác thực, cần bảo đảm Environment đã có access token hợp lệ và request sử dụng đúng loại tài khoản.

Các requests có sử dụng environment variables để lưu và tái sử dụng những ID cần thiết, chẳng hạn `categoryId` và `productId`. Vì vậy, cần chạy toàn bộ Collection theo thứ tự mặc định để bảo đảm các requests phụ thuộc dữ liệu được thực hiện đúng.

**Lưu ý về dữ liệu kiểm thử:**

- Mỗi lần chạy Collection có thể tạo thêm Customer, Category và Product mới trong database.
- Request Delete Product thực hiện xóa mềm, chuyển trạng thái Product thành `INACTIVE`.
- Category vẫn được Product đã xóa mềm tham chiếu, vì vậy request Delete Category trong trường hợp này kỳ vọng trả về `409 Conflict`.
- Nên sử dụng môi trường database kiểm thử local và kiểm tra dữ liệu phát sinh sau các lần chạy.

### 7.3. Các file HTTP tham khảo

Repository hiện có ba file `.http` trong thư mục `backend/`:

- `auth-register.http`
- `category-api.http`
- `product-api.http`

Các file này được giữ lại để tham khảo hoặc thực hiện thủ công một số API requests trong IDE.

**Lưu ý:** Postman Collection là bộ kiểm thử API chính thức được sử dụng để duy trì và thực hiện kiểm thử API. Các file `.http` chỉ có vai trò tham khảo và không tiếp tục được cập nhật khi API thay đổi.

## 8. Cấu trúc package

Backend sử dụng cách tổ chức package theo module nghiệp vụ (package-by-feature). Mỗi module chứa các thành phần liên quan đến nghiệp vụ tương ứng, được phân chia thành các package con như `controller/`, `service/`, `repository/`, `entity/` và `dto/` khi cần thiết.

Các thành phần dùng chung được tổ chức trong `common/`, cấu hình và thành phần khởi tạo ứng dụng được tổ chức trong `config/`.

Cấu trúc package hiện tại:

```text
com.miniecommerce.backend/
├── BackendApplication.java
│
├── auth/
│   ├── controller/
│   │   └── AuthController.java
│   ├── dto/
│   │   ├── AuthUserResponse.java
│   │   ├── LoginRequest.java
│   │   ├── LoginResponse.java
│   │   ├── RegisterRequest.java
│   │   └── RegisterResponse.java
│   ├── service/
│   │   ├── AuthService.java
│   │   ├── CustomUserDetails.java
│   │   ├── CustomUserDetailsService.java
│   │   └── JwtService.java
│   └── validation/
│       ├── PasswordByteLength.java
│       └── PasswordByteLengthValidator.java
│
├── cart/
│   ├── controller/
│   │   └── CartController.java
│   ├── dto/
│   │   ├── AddToCartRequest.java
│   │   ├── CartItemMutationResponse.java
│   │   ├── CartItemResponse.java
│   │   ├── CartItemUnavailableReason.java
│   │   ├── CartProductResponse.java
│   │   ├── CartResponse.java
│   │   └── UpdateCartItemRequest.java
│   ├── entity/
│   │   ├── Cart.java
│   │   └── CartItem.java
│   ├── repository/
│   │   ├── CartItemRepository.java
│   │   └── CartRepository.java
│   └── service/
│       └── CartService.java
│
├── category/
│   ├── controller/
│   │   ├── AdminCategoryController.java
│   │   └── CategoryController.java
│   ├── dto/
│   │   ├── AdminCategoryResponse.java
│   │   ├── CategoryRequest.java
│   │   └── CategoryResponse.java
│   ├── entity/
│   │   ├── Category.java
│   │   └── CategoryStatus.java
│   ├── repository/
│   │   └── CategoryRepository.java
│   └── service/
│       └── CategoryService.java
│
├── common/
│   ├── exception/
│   │   ├── BadRequestException.java
│   │   ├── ConflictException.java
│   │   ├── GlobalExceptionHandler.java
│   │   ├── ResourceNotFoundException.java
│   │   └── UnauthorizedException.java
│   └── response/
│       ├── ApiResponse.java
│       ├── ErrorDetail.java
│       └── PageResponse.java
│
├── config/
│   ├── CorsConfig.java
│   ├── CustomAccessDeniedHandler.java
│   ├── CustomAuthenticationEntryPoint.java
│   ├── DataInitializer.java
│   ├── JwtConfig.java
│   ├── JwtProperties.java
│   ├── PasswordEncoderConfig.java
│   └── SecurityConfig.java
│
├── order/
│   ├── controller/
│   │   └── OrderController.java
│   ├── dto/
│   │   ├── CheckoutRequest.java
│   │   ├── CheckoutResponse.java
│   │   ├── OrderDetailResponse.java
│   │   ├── OrderHistoryResponse.java
│   │   └── OrderItemResponse.java
│   ├── entity/
│   │   ├── Order.java
│   │   ├── OrderItem.java
│   │   ├── OrderStatus.java
│   │   └── PaymentStatus.java
│   ├── repository/
│   │   ├── OrderItemRepository.java
│   │   └── OrderRepository.java
│   └── service/
│       └── OrderService.java
│
├── product/
│   ├── controller/
│   │   ├── AdminProductController.java
│   │   └── ProductController.java
│   ├── dto/
│   │   ├── AdminProductDetailResponse.java
│   │   ├── AdminProductRequest.java
│   │   ├── AdminProductResponse.java
│   │   ├── ProductDetailResponse.java
│   │   └── ProductListResponse.java
│   ├── entity/
│   │   ├── Product.java
│   │   └── ProductStatus.java
│   ├── repository/
│   │   └── ProductRepository.java
│   ├── service/
│   │   ├── AdminProductService.java
│   │   └── ProductService.java
│   └── specification/
│       └── ProductSpecification.java
│
└── user/
    ├── entity/
    │   ├── User.java
    │   └── UserRole.java
    └── repository/
        └── UserRepository.java
```

Trong đó:

- `controller`: tiếp nhận và xử lý HTTP request.
- `service`: triển khai business logic.
- `repository`: truy cập dữ liệu.
- `entity`: các JPA Entity và kiểu dữ liệu liên quan đến module.
- `dto`: các đối tượng trao đổi dữ liệu.
- `common`: thành phần dùng chung giữa nhiều module.
- `config`: cấu hình và các thành phần khởi tạo ứng dụng.

Cấu trúc trên phản ánh các package và class hiện có trong source code. Khi triển khai thêm chức năng, các package con và class tương ứng sẽ được bổ sung vào module nghiệp vụ phù hợp.

## 9. Cấu hình JPA

Ứng dụng sử dụng cấu hình:

```yaml
spring:
  jpa:
    hibernate:
      ddl-auto: validate
```

Hibernate chỉ kiểm tra sự tương thích giữa Entity và database schema, không tự động tạo, sửa hoặc xóa bảng.

Do đó, cần thực thi `database/schema.sql` trước khi chạy ứng dụng với MySQL.

## 10. Xử lý lỗi thường gặp

| Lỗi | Nguyên nhân có thể | Cách xử lý |
|---|---|---|
| `Communications link failure` | MySQL Server chưa chạy hoặc sai host/port | Kiểm tra MySQL Server và `DB_URL` |
| `Access denied for user` | Sai username/password hoặc thiếu quyền | Kiểm tra `DB_USERNAME`, `DB_PASSWORD` và quyền tài khoản |
| `Unknown database` | Database chưa được tạo | Thực thi `database/schema.sql` |
| `Table doesn't exist` | Schema chưa được khởi tạo đầy đủ | Kiểm tra lại 7 bảng trong MySQL Workbench |
| `Schema-validation: missing table` | Entity yêu cầu bảng không tồn tại | Đối chiếu Entity và schema |
| `Port 8080 was already in use` | Cổng 8080 đang được tiến trình khác sử dụng | Dừng tiến trình đang chiếm cổng hoặc thay đổi port |
| `BUILD FAILURE` khi chạy test | Lỗi biên dịch hoặc kiểm thử | Đọc thông báo lỗi đầu tiên và phần `Caused by` trong Maven output |

## 11. Bảo mật API

Backend sử dụng Spring Security với cấu hình stateless, tích hợp JWT thông qua OAuth2 Resource Server và Nimbus JOSE + JWT.

Cấu hình bảo mật sử dụng thuật toán HS256. Access token được ký bằng secret cấu hình qua biến môi trường `JWT_SECRET`. Token có thời hạn 3600 giây (1 giờ).

Thông tin role được lưu trong JWT claim `role`. Claim `sub` chứa ID của User tương ứng. Spring Security sử dụng thông tin này để xác thực và phân quyền request.

### 11.1. Authentication

Các endpoint thuộc nhóm Authentication:

| Method | Endpoint | Quyền truy cập |
|---|---|---|
| `POST` | `/api/auth/register` | Công khai |
| `POST` | `/api/auth/login` | Công khai |
| `GET` | `/api/auth/me` | Yêu cầu JWT hợp lệ (`CUSTOMER` hoặc `ADMIN`) |

Khi đăng nhập thành công, Backend trả về:

- `accessToken`: JWT access token.
- `tokenType`: `Bearer`.
- `expiresIn`: thời hạn token tính bằng giây.
- `user`: thông tin người dùng gồm `id`, `email` và `role`.

Không trả về password hoặc password hash trong response.

Đối với các API yêu cầu xác thực, Client gửi JWT trong HTTP header:

```http
Authorization: Bearer <access-token>
```

### 11.2. Authorization

Các endpoint công khai:

- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/categories`
- `GET /api/categories/**`
- `GET /api/products`
- `GET /api/products/**`

Các endpoint yêu cầu xác thực và phân quyền:

| Endpoint | Quyền truy cập |
|---|---|
| `GET /api/auth/me` | `CUSTOMER`, `ADMIN` |
| `/api/admin/**` | Chỉ `ADMIN` |
| `/api/cart/**` | Chỉ `CUSTOMER` |
| `/api/orders/**` | Chỉ `CUSTOMER` |

Backend sử dụng role của User trong JWT để kiểm tra quyền truy cập. Các thao tác liên quan đến Cart và Order còn phải kiểm tra quyền sở hữu dữ liệu ở tầng service.

### 11.3. Xử lý lỗi xác thực và phân quyền

Backend trả về response JSON theo cấu trúc `ApiResponse` khi xảy ra lỗi bảo mật.

- `401 Unauthorized`: request chưa cung cấp thông tin xác thực hợp lệ, chẳng hạn thiếu Bearer Token, JWT không hợp lệ hoặc token đã hết hạn.
- `403 Forbidden`: người dùng đã được xác thực nhưng không có quyền truy cập endpoint, chẳng hạn Customer truy cập Admin API hoặc Admin truy cập endpoint chỉ dành cho Customer.

Các lỗi xác thực và từ chối truy cập được xử lý thông qua `CustomAuthenticationEntryPoint` và `CustomAccessDeniedHandler`, bảo đảm response JSON thống nhất với cấu trúc `ApiResponse`.

**Lưu ý đối với Client/Frontend:**

- Các endpoint công khai vẫn có thể trả về `401 Unauthorized` nếu Client gửi kèm Bearer Token không hợp lệ hoặc đã hết hạn. Vì vậy, Client chỉ nên gửi Authorization header khi có access token còn hiệu lực.
- Khi nhận `401 Unauthorized` do access token không hợp lệ hoặc hết hạn, Client cần xóa access token đang lưu và chuyển Authentication State về trạng thái chưa đăng nhập (Guest/logged-out).
- Không tiếp tục sử dụng hoặc tự động gửi lại request với access token đã bị từ chối.

## 12. Lưu ý bảo mật

- Không commit mật khẩu MySQL hoặc thông tin bí mật lên Git.
- Không sử dụng tài khoản MySQL `root` để chạy ứng dụng trong môi trường triển khai.
- Không commit file `.env`.
- Chỉ commit `.env.example` với các giá trị mẫu.
- Không đưa thông tin đăng nhập thật vào log hoặc tài liệu công khai.
