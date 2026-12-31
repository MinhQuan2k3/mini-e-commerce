# Ước lượng Đầu việc Tuần 2 - Tuần 6 — Dự án Mini E-commerce

## Hướng dẫn sử dụng file này

Đây là tài liệu quản lý **Estimate và Actual Time** cho các đầu việc thuộc Tuần 2–6 của dự án Mini E-commerce. Tài liệu được sử dụng để theo dõi khối lượng công việc dự kiến, phân bổ theo tuần và đối chiếu với thời gian thực tế trong quá trình triển khai.

### 1. Nguyên tắc theo dõi

1. **Estimate:** Số giờ dự kiến để hoàn thành task, được xác định trước khi triển khai. Estimate phản ánh khối lượng công việc, không phải thời gian thực tế đã sử dụng.
2. **Actual Time:** Số giờ thực tế đã sử dụng để thực hiện task. Cập nhật sau khi hoàn thành hoặc khi có đủ dữ liệu theo dõi.
3. **Phân bổ theo tuần:** Cột `Tuần thực hiện` thể hiện lịch triển khai hiện hành. Việc điều chỉnh lịch cần được ghi nhận trong Change Log, không tự ý thay đổi tổng Estimate của baseline.
4. **Công việc phát sinh và review fix:** Tiếp tục theo dõi Actual Time riêng, kể cả khi Estimate bằng 0. Không cộng các khoản này vào Estimate baseline nếu chưa có quyết định điều chỉnh phạm vi hoặc ước lượng.
5. **Đối chiếu tiến độ:** Khi so sánh Estimate và Actual Time, cần xét phạm vi công việc tương ứng. Không mặc định lấy tổng Estimate baseline trừ tổng Actual Time để kết luận khối lượng còn lại.

### 2. Baseline và phân bổ hiện hành

- Baseline Estimate của dự án được giữ nguyên ở mức **208 giờ**, theo quyết định D-06.
- Phân bổ Estimate hiện hành cho Tuần 2–6 được theo dõi ở cấp task trong tài liệu này.
- Phương án phân bổ ban đầu của D-06 được giữ lại để bảo toàn lịch sử quyết định; lịch triển khai hiện hành được xác định theo cột `Tuần thực hiện` và các cập nhật đã ghi nhận.
- Mọi thay đổi ảnh hưởng đến baseline hoặc cách phân bổ cần có căn cứ và được ghi nhận trong Change Log.

### 3. Quy ước quy đổi thời gian

Trong tài liệu này, quy ước **1 ngày làm việc = 8 giờ** chỉ là đơn vị quy đổi phục vụ ước lượng và lập kế hoạch. Đây không phải yêu cầu phải làm đủ 8 giờ mỗi ngày, cũng không đồng nghĩa với năng lực thực hiện thực tế.

Estimate được theo dõi bằng giờ. Khi cần quy đổi sang ngày làm việc, sử dụng quy ước trên và ghi rõ đây là giá trị tham khảo.

### 4. Cập nhật tài liệu

- Giữ nguyên Estimate đã thống nhất, trừ khi có căn cứ và quyết định điều chỉnh.
- Cập nhật Actual Time theo dữ liệu thực tế; không thay Actual Time bằng Estimate.
- Khi thay đổi phân bổ tuần, nội dung theo dõi hoặc quyết định liên quan, cập nhật Change Log để bảo đảm khả năng truy vết.
- Các quyết định đã được reviewer chấp thuận cần được ghi nhận theo mã quyết định tương ứng. Nội dung đang chờ duyệt chỉ được xem là đề xuất, không phải quyết định chính thức.

---

## TUẦN 2: Backend — Nền tảng

**Mục tiêu:** Dựng khung dự án backend, kết nối được database, hoàn thành CRUD cơ bản cho sản phẩm/danh mục.

Đầu việc lớn:
- Setup project Spring Boot, kết nối MySQL, cấu hình JPA
- Cấu hình CORS để chuẩn bị cho Frontend gọi API ở Tuần 4
- Quản lý thông tin kết nối database an toàn (không hardcode, không commit thông tin nhạy cảm lên Git)
- Thiết lập cơ chế xử lý lỗi chung (Global Exception Handler)
- Tạo các Entity chính (User, Product, Category...), áp dụng OOP hợp lý
- CRUD Product + Category (tách rõ Controller - Service - Repository)
- Chuẩn bị dữ liệu mẫu (seed data): vài danh mục, vài sản phẩm, 1 tài khoản Admin mặc định
- Chức năng đăng ký / đăng nhập cơ bản (chưa cần JWT vội)

---

## TUẦN 3: Backend — Nghiệp vụ chính

**Mục tiêu:** Hoàn thiện toàn bộ nghiệp vụ lõi của hệ thống (giỏ hàng, đặt hàng, phân quyền).

Đầu việc lớn:
- Phân quyền Admin/Customer (Spring Security + JWT)
- Chức năng giỏ hàng (thêm/sửa/xóa sản phẩm trong giỏ)
- Chức năng đặt hàng: tạo đơn, tính tổng tiền, trừ tồn kho khi đặt hàng thành công
- API xem danh sách đơn hàng của bản thân + hủy đơn khi đang ở trạng thái "Chờ xử lý" (hoàn lại tồn kho khi hủy)
- Tìm kiếm + lọc + sắp xếp sản phẩm (theo tên, giá, danh mục)
- Xử lý các trường hợp đặc biệt: đặt hàng khi hết hàng, giỏ hàng rỗng, sản phẩm không còn hoạt động
- Viết Unit Test cho các hàm xử lý nghiệp vụ quan trọng (tính tổng giỏ hàng, kiểm tra tồn kho và validation đặt hàng)
- Cập nhật bộ test API (Postman/Swagger) cho các endpoint mới, để dùng test độc lập trước khi ghép Frontend

---

## TUẦN 4: Frontend (ReactJS)

**Mục tiêu:** Xây dựng giao diện khách hàng hoàn chỉnh, kết nối được với Backend.

Đầu việc lớn:
- Setup React project, cấu hình routing, cấu hình biến môi trường (`.env`) cho API base URL
- Trang danh sách sản phẩm (hiển thị, tìm kiếm, lọc, sắp xếp)
- Trang chi tiết sản phẩm
- Giỏ hàng + Checkout (đặt hàng)
- Trang "Đơn hàng của tôi" (xem danh sách đơn, trạng thái, hủy đơn)
- Đăng nhập / đăng ký, quản lý trạng thái đăng nhập
- Xử lý trạng thái loading/error khi gọi API (tránh giao diện "đứng hình" khi lỗi)
- Áp dụng responsive cơ bản cho các trang chính

---

## TUẦN 5: Trang Admin + Testing

**Mục tiêu:** Hoàn thiện trang quản trị, tự kiểm thử toàn bộ hệ thống.

Đầu việc lớn:
- Trang Admin: quản lý sản phẩm/danh mục (CRUD)
- Trang Admin: quản lý đơn hàng (xem danh sách, cập nhật trạng thái)
- Viết Test Case cho toàn bộ chức năng (bao gồm cả các trường hợp đặc biệt đã nêu ở Tuần 3)
- Tự test, tìm bug, debug và fix
- Đối chiếu toàn bộ tính năng đã làm với checklist nghiệm thu (Definition of Done)

---

## TUẦN 6: Hoàn thiện + Demo + Báo cáo

**Mục tiêu:** Sản phẩm hoàn chỉnh, sẵn sàng demo.

Đầu việc lớn:
- Fix bug còn sót lại, polish giao diện
- Viết README hướng dẫn cách chạy project (backend + frontend + database)
- Chuẩn bị tài liệu/slide demo
- Demo sản phẩm trước team/leader
- So sánh ước lượng thời gian ban đầu (bảng dưới đây) với thời gian thực tế đã làm từng tuần, rút kinh nghiệm

---

## BẢNG THEO DÕI ESTIMATE VÀ ACTUAL TIME

| Tuần baseline | Đầu việc lớn              | Task chi tiết (tự chia nhỏ)                                                                         | Ước lượng (giờ) |                                      Actual Time (giờ) | Tuần thực hiện | Ghi chú (phụ thuộc/rủi ro nếu có)                                                                                                                                                                                                                                    |
|-------|---------------------------|-----------------------------------------------------------------------------------------------------|----------------:|-------------------------------------------------------:|---------------:|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| 2             | Setup Backend             | Khởi tạo Spring Boot project, cấu hình dependencies và cấu trúc package                             |               2 |                                                        1 |              2 | Nền tảng cho toàn bộ Backend                                                                                                                                                                                                                                         |
| 2             | Database & JPA            | Cấu hình kết nối MySQL, JPA/Hibernate và kiểm tra kết nối                                           |               3 |                                                        2 |              2 | Phụ thuộc database đã chuẩn bị                                                                                                                                                                                                                                       |
| 2             | Configuration             | Cấu hình environment variables và bảo vệ thông tin kết nối, không commit secret                     |               2 |                                                        1 |              2 | Cần thống nhất cách cấu hình local                                                                                                                                                                                                                                   |
| 2             | Entity                    | Tạo Entity User, Product, Category, Cart, CartItem, Order, OrderItem và mapping quan hệ             |               4 |                                                        3 |              2 | Phụ thuộc ERD và Class Diagram                                                                                                                                                                                                                                       |
| 2             | Repository                | Tạo Repository cho các Entity chính                                                                 |               2 |                                                        2 |              2 | Phụ thuộc Entity                                                                                                                                                                                                                                                     |
| 2             | Global Exception Handling | Xây dựng Global Exception Handler và chuẩn hóa success/error response                               |               3 |                                                        3 |              2 | Phải thống nhất format với API Specification trước khi implement CRUD                                                                                                                                                                                                |
| 2             | Category CRUD             | Implement API tạo, xem, cập nhật và vô hiệu hóa Category theo business rule                         |               4 |                                                        4 |              2 | Category không được xóa nếu đang được Product tham chiếu; dùng INACTIVE để ẩn                                                                                                                                                                                        |
| 2             | Product CRUD              | Implement Admin Product API: list/detail, tạo, cập nhật, soft delete và validation                  |               7 |                                                        6 |              2 | Bao gồm ACTIVE/INACTIVE, search/filter cơ bản và validation                                                                                                                                                                                                          |
| 2             | Seed Data                 | Tạo dữ liệu mẫu: Category, Product và tài khoản Admin mặc định                                      |               2 |                                                        2 |              2 | Phụ thuộc Entity và Repository                                                                                                                                                                                                                                       |
| 2             | Authentication cơ bản     | Implement Register/Login, password hashing và kiểm tra thông tin đăng nhập                          |               8 |                                                        3 |              2 | Bao gồm validation password tối thiểu 8 ký tự; là nền tảng cho JWT                                                                                                                                                                                                   |
| 2             | Application Logging       | Thiết lập logging cho Backend, ghi nhận các sự kiện quan trọng và lỗi phục vụ debug                 |               3 |                                                        4 |              2 | Đáp ứng NFR-09; sử dụng log level phù hợp, không ghi password, JWT hoặc thông tin nhạy cảm vào log                                                                                                                                                                   |
| 2             | CORS                      | Cấu hình CORS cho phép Frontend gọi API                                                             |               1 |                                                      0.5 |              3 | Cần thiết cho Tuần 4; cấu hình và kiểm tra preflight request                                                                                                                                                                                                         |
| 2             | API Test Setup            | Chuẩn bị Postman/Swagger collection cơ bản và test các API nền tảng                                 |               1 |                                                      0.5 |              3 | Tiếp tục cập nhật collection cho các endpoint mới trong Week 3                                                                                                                                                                                                       |
| 2             | Sửa theo review           | Tổng hợp thời gian sửa review các PR thuộc Tuần 2                                                   |               0 |                           **2 giờ (ước tính hồi tưởng)** |              2 | Ước tính hồi cứu; không phải số liệu đo trực tiếp                                                                                                                                                                                                                    |
|               | **Tổng baseline Tuần 2**  |                                                                                                     |      **42 giờ** |   **34 giờ (đã ghi nhận, gồm 2 giờ ước tính hồi tưởng)** |                |                                                                                                                                                                                                                                                                      |
| 3             | Spring Security           | Cấu hình Spring Security và authentication flow                                                     |               3 |                                                        3 |              3 | Phụ thuộc Authentication cơ bản Tuần 2                                                                                                                                                                                                                               |
| 3             | JWT                       | Implement tạo, validate và parse JWT                                                                |               4 |                                                        4 |              3 | Phụ thuộc Spring Security                                                                                                                                                                                                                                            |
| 3             | Authorization             | Phân quyền ADMIN/CUSTOMER và bảo vệ các endpoint                                                    |               3 |                                                        4 |              3 | Phụ thuộc JWT                                                                                                                                                                                                                                                        |
| 3             | Cart                      | Tạo API lấy/tạo Cart và thêm Product vào Cart                                                       |               4 |                                                        3 |              3 | Phụ thuộc User/Product                                                                                                                                                                                                                                               |
| 3             | Cart                      | Cập nhật số lượng và xóa CartItem                                                                   |               3 |                                                        2 |              3 | Phụ thuộc Cart                                                                                                                                                                                                                                                       |
| 3             | Cart Validation           | Kiểm tra Product ACTIVE, quantity > 0 và quantity không vượt stock                                  |               2 |                                                        2 |              3 | Phụ thuộc Product/Cart                                                                                                                                                                                                                                               |
| 3             | Checkout                  | Tạo Order + OrderItem từ Cart và lưu snapshot thông tin sản phẩm                                    |               4 |                                                        2 |              3 | Phụ thuộc Cart                                                                                                                                                                                                                                                       |
| 3             | Checkout                  | Tính tổng tiền và validate shipping information                                                     |               2 |                                                        2 |              3 | Shipping gồm Recipient Name, Phone, Address, Province/City, District, Ward                                                                                                                                                                                           |
| 3             | Inventory Transaction     | Trừ stock bằng conditional update, kiểm tra affected rows và rollback toàn bộ Checkout nếu thất bại |               5 |                                                        6 |              3 | Quan trọng; cần xử lý concurrency và transaction                                                                                                                                                                                                                     |
| 3             | Customer Order            | Implement API xem danh sách và chi tiết Order của Customer                                          |               3 |                                                        2 |              3 | Có ownership check; Customer chỉ xem Order của chính mình                                                                                                                                                                                                            |
| 3             | Cancel Order              | Hủy Order PENDING và restore stock đúng một lần trong cùng transaction                              |               4 |                                                        3 |              4 | Không được restore stock lần thứ hai nếu Order đã CANCELLED                                                                                                                                                                                                          |
| 3             | Product Search            | Implement search theo Name/SKU/Description, filter, sort và pagination                              |               3 |                                                        3 |              3 | Keyword không phân biệt hoa thường; page mặc định 10, tối đa 50                                                                                                                                                                                                      |
| 3             | Admin Order               | Implement API Admin Order list/search/filter theo Order ID, Customer Email, Recipient Name, Phone   |               3 |                                            Chưa ghi nhận |              5 | Phụ thuộc Order/User và shipping snapshot                                                                                                                                                                                                                            |
| 3             | Admin Order               | Implement Admin Order Detail và cập nhật Order Status theo transition hợp lệ                        |               3 |                                            Chưa ghi nhận |              5 | PENDING → CONFIRMED → SHIPPING → DELIVERED; PENDING → CANCELLED                                                                                                                                                                                                      |
| 3             | Admin Order               | Xử lý Admin Cancel: restore stock transactional và cập nhật payment rule khi DELIVERED              |               3 |                                            Chưa ghi nhận |              5 | DELIVERED tự động chuyển paymentStatus=PAID và ghi paidAt                                                                                                                                                                                                            |
| 3             | Edge Cases                | Xử lý Cart rỗng, hết hàng, Product INACTIVE, invalid input và các lỗi nghiệp vụ                     |               2 |                                                        1 |              4 | Phụ thuộc các nghiệp vụ tương ứng                                                                                                                                                                                                                                    |
| 3             | Unit Test                 | Viết Unit Test cho validation, tính toán, stock, Cancel Order và Order Status Transition            |               3 |                                                        2 |              4 | Tập trung vào business logic quan trọng                                                                                                                                                                                                                              |
| 3             | API Test                  | Cập nhật Postman/Swagger collection và kiểm thử các API Backend mới                                 |               2 |                                                        2 |              3 | Dùng để test Backend độc lập                                                                                                                                                                                                                                         |
| 3             | Sửa theo review           | Sửa review các PR #14, #15, #16, #17, #18, #19, #20, #21 và #22                                     |               0 |                                               **11 giờ** |              3 | PR #14: 2h; PR #15: 1h; PR #16: 1h; PR #17 (JW-01–JW-06): 1h; PR #18: 0.5h; PR #19 (CA-01–CA-04): 0.5h; PR #20: 1h; PR #21: 3h (bao gồm xử lý sự cố Postman 14–16/12); PR #22: 1h. Thời gian sửa review được ghi nhận riêng, không nằm trong Actual Time triển khai. |
|               | **Tổng baseline Tuần 3**  |                                                                                                     |      **56 giờ** |                                 **46 giờ (đã ghi nhận)** |                |                                                                                                                                                                                                                                                                      |
| 4             | Frontend Setup            | Khởi tạo React project, routing và cấu hình environment/API base URL                                |               3 |                                            Chưa ghi nhận |              4 | Phụ thuộc Backend API                                                                                                                                                                                                                                                |
| 4             | API Layer                 | Xây dựng API client/service layer để gọi Backend                                                    |               3 |                                            Chưa ghi nhận |              4 | Phụ thuộc API Specification                                                                                                                                                                                                                                          |
| 4             | Authentication UI         | Xây dựng Login/Register và kết nối API                                                              |               4 |                                            Chưa ghi nhận |              4 | Phụ thuộc Auth API                                                                                                                                                                                                                                                   |
| 4             | Authentication State      | Quản lý trạng thái đăng nhập, JWT và protected routes                                               |               4 |                                            Chưa ghi nhận |              4 | Phụ thuộc Login/JWT; chỉ gửi Bearer Token còn hiệu lực; khi nhận 401 do token hết hạn/không hợp lệ thì xóa token và chuyển về Guest/logged-out                                                                                                                       |
| 4             | Product List              | Xây dựng trang danh sách sản phẩm                                                                   |               4 |                                            Chưa ghi nhận |              4 | Phụ thuộc Product API                                                                                                                                                                                                                                                |
| 4             | Product Search/Filter     | Kết nối search, filter, sort và pagination                                                          |               3 |                                            Chưa ghi nhận |              4 | Phụ thuộc Product List API                                                                                                                                                                                                                                           |
| 4             | Product Detail            | Xây dựng trang chi tiết sản phẩm + Add to Cart + trạng thái unavailable/out-of-stock                |               3 |                                            Chưa ghi nhận |              4 | Phụ thuộc Product API và Cart API                                                                                                                                                                                                                                    |
| 4             | Cart UI                   | Xây dựng giỏ hàng + chỉnh sửa quantity + xóa sản phẩm + availability state                          |               4 |                                            Chưa ghi nhận |              4 | Disable Checkout khi Cart không hợp lệ                                                                                                                                                                                                                               |
| 4             | Checkout UI               | Xây dựng Checkout + shipping information + Order Summary                                            |               4 |                                            Chưa ghi nhận |              4 | Không có payment method selection                                                                                                                                                                                                                                    |
| 4             | My Orders                 | Xây dựng Order History + Order Detail + trạng thái + Cancel khi PENDING                             |               4 |                                            Chưa ghi nhận |              4 | Phụ thuộc Order API                                                                                                                                                                                                                                                  |
| 4             | Loading/Error State       | Xử lý loading, error, empty state và thông báo kết quả API                                          |               2 |                                            Chưa ghi nhận |              4 | Áp dụng cho các màn hình chính                                                                                                                                                                                                                                       |
| 4             | Responsive                | Responsive cơ bản cho các trang Customer chính                                                      |               3 |                                            Chưa ghi nhận |              4 | Không yêu cầu UI quá phức tạp                                                                                                                                                                                                                                        |
| 4             | Sửa theo review           | MO-06 – Fix ForbiddenException (review PR #21 – Customer Order)                                     |               0 |                                                        1 |              4 | Estimate = 0; ghi Actual Time sau khi thực hiện; không điều chuyển estimate từ tuần khác                                                                                                                                                                             |
| 4             | Sửa theo review           | Sửa review MO-04 – tối ưu truy vấn Category khi lấy danh sách Product công khai (PR #25)            |               0 |                                                      0.5 |              4 | Thời gian sửa review được ghi nhận riêng, không nằm trong Actual Time triển khai.                                                                                                                                                                                    |
| 4             | Sửa theo review           | Sửa review PR #23                                                                                   |               0 |                                                      0.5 |              4 | Thời gian sửa review được ghi nhận riêng, không nằm trong Actual Time triển khai.                                                                                         |
| 4             | Sửa theo review           | Chỉnh sửa tài liệu PR #24 sau vòng review trước                                                     |               0 |                                                        2 |              4 | Thời gian sửa review được ghi nhận riêng, không nằm trong Actual Time triển khai.                                                                                  |
|               | **Tổng baseline Tuần 4**  |                                                                                                     |      **41 giờ** |                                             **10 giờ** |                |                                                                                                                                                                                                                                                                      |
| 5             | Admin Layout              | Xây dựng Admin layout, navigation và protected route                                                |               3 |                                            Chưa ghi nhận |              5 | Phụ thuộc JWT/RBAC                                                                                                                                                                                                                                                   |
| 5             | Admin Product             | Trang quản lý Product: danh sách, tìm kiếm/lọc và thao tác CRUD                                     |               5 |                                            Chưa ghi nhận |              5 | Phụ thuộc Admin Product API                                                                                                                                                                                                                                          |
| 5             | Admin Product Form        | Form tạo/cập nhật Product + validation                                                              |               3 |                                            Chưa ghi nhận |              5 | Phụ thuộc Product API                                                                                                                                                                                                                                                |
| 5             | Admin Category            | Trang quản lý Category + CRUD + trạng thái ACTIVE/INACTIVE                                          |               4 |                                            Chưa ghi nhận |              5 | Phụ thuộc Category API                                                                                                                                                                                                                                               |
| 5             | Admin Order               | Trang danh sách Order + search/filter                                                               |               3 |                                            Chưa ghi nhận |              5 | Phụ thuộc các task Backend Admin Order                                                                                                                                                                                                                               |
| 5             | Admin Order Detail        | Xem chi tiết Order và cập nhật trạng thái theo transition hợp lệ                                    |               4 |                                            Chưa ghi nhận |              5 | Phụ thuộc Order Status Rules                                                                                                                                                                                                                                         |
| 5             | Test Case                 | Viết Test Case cho Customer, Admin và các edge cases                                                |               5 |                                            Chưa ghi nhận |              5 | Phụ thuộc chức năng chính đã hoàn thành                                                                                                                                                                                                                              |
| 5             | Execute Testing           | Thực thi Test Case, ghi nhận kết quả và tạo danh sách bug                                           |               3 |                                            Chưa ghi nhận |              5 | Phụ thuộc Test Case                                                                                                                                                                                                                                                  |
| 5             | Debug & Fix               | Phân tích, sửa bug và regression test các chức năng bị ảnh hưởng                                    |               4 |                                            Chưa ghi nhận |              5 | Estimate có thể tăng nếu phát sinh bug phức tạp                                                                                                                                                                                                                      |
| 5             | DoD Review                | Đối chiếu toàn bộ chức năng với Definition of Done/checklist nghiệm thu                             |               3 |                                            Chưa ghi nhận |              5 | Thực hiện cuối tuần                                                                                                                                                                                                                                                  |
|               | **Tổng baseline Tuần 5**  |                                                                                                     |      **37 giờ** |                                                          |                |                                                                                                                                                                                                                                                                      |
| 6             | Regression Testing        | Test lại toàn bộ Customer/Admin flow sau các thay đổi Tuần 5                                        |               4 |                                            Chưa ghi nhận |              6 | Phụ thuộc kết quả Tuần 5                                                                                                                                                                                                                                             |
| 6             | Final Bug Fix             | Fix các bug còn sót lại và regression test                                                          |               5 |                                            Chưa ghi nhận |              6 | Có rủi ro tăng thời gian nếu còn bug nghiêm trọng                                                                                                                                                                                                                    |
| 6             | UI Polish                 | Chỉnh layout, spacing, consistency và các lỗi UI nhỏ                                                |               3 |                                            Chưa ghi nhận |              6 | Không mở rộng thêm feature                                                                                                                                                                                                                                           |
| 6             | Project Configuration     | Kiểm tra lại configuration và khả năng chạy Backend/Frontend/Database                               |               2 |                                            Chưa ghi nhận |              6 | Phụ thuộc environment setup                                                                                                                                                                                                                                          |
| 6             | README                    | Viết README hướng dẫn setup và chạy toàn bộ project                                                 |               3 |                                            Chưa ghi nhận |              6 | Phụ thuộc cấu hình cuối cùng                                                                                                                                                                                                                                         |
| 6             | Demo Preparation          | Chuẩn bị kịch bản và dữ liệu cho demo                                                               |               3 |                                            Chưa ghi nhận |              6 | Bao phủ các Customer/Admin flow chính                                                                                                                                                                                                                                |
| 6             | Slides/Documentation      | Chuẩn bị slide và tài liệu phục vụ demo                                                             |               3 |                                            Chưa ghi nhận |              6 | Nội dung lấy từ project hiện tại                                                                                                                                                                                                                                     |
| 6             | Demo & Feedback           | Demo sản phẩm, ghi nhận feedback và thực hiện chỉnh sửa nhỏ nếu cần                                 |               3 |                                            Chưa ghi nhận |              6 | Tăng từ estimate cũ 1h để có thời gian xử lý feedback                                                                                                                                                                                                                |
| 6             | Retrospective             | So sánh Estimate với Actual Time và ghi nhận bài học kinh nghiệm                                    |               1 |                                            Chưa ghi nhận |              6 | Thực hiện cuối dự án                                                                                                                                                                                                                                                 |
| 6             | Buffer                    | Dự phòng cho bug phát sinh, integration issue, rework và các task vượt estimate                     |               5 |                                            Chưa ghi nhận |              6 | Không dùng để mở rộng scope; chỉ sử dụng khi có phát sinh                                                                                                                                                                                                            |
|               | **Tổng baseline Tuần 6**  |                                                                                                     |      **32 giờ** |                                                          |                |                                                                                                                                                                                                                                                                      |
|               | **Tổng cộng**             |                                                                                                     |     **208 giờ** | **90 giờ (đã ghi nhận, gồm 2 giờ ước tính hồi tưởng)** |                | **Baseline Estimate sau khi cập nhật theo review và scope đã chốt**                                                                                                                                                                                                  |

> Actual Time của 11 task thuộc baseline Week 2 là 31 giờ. CORS và API Test Setup thuộc baseline Week 2 nhưng có tuần thực hiện là Week 3; mỗi task có Actual Time là 0.5 giờ. Dòng "Sửa theo review" của Tuần 2 ghi nhận 2 giờ ước tính hồi tưởng, không phải số liệu đo trực tiếp. Tổng Actual Time Tuần 2 là 34 giờ. Spring Security có Actual Time là 3 giờ; JWT là 4 giờ; Authorization là 4 giờ. Actual Time triển khai các task Tuần 3 gồm: Spring Security, JWT và Authorization là 11 giờ; Cart và Cart Validation là 7 giờ; Checkout là 4 giờ; Inventory Transaction là 6 giờ; Customer Order là 2 giờ; Product Search là 3 giờ và API Test là 2 giờ. Tổng Actual Time triển khai Tuần 3 là 35 giờ. Thời gian sửa review PR #14, #15, #16, #17, #18, #19, #20, #21 và #22 lần lượt là 2 giờ, 1 giờ, 1 giờ, 1 giờ, 0.5 giờ, 0.5 giờ, 1 giờ, 3 giờ và 1 giờ; tổng cộng 11 giờ riêng biệt. Trong đó, 3 giờ của PR #21 đã bao gồm thời gian xử lý sự cố Postman 14–16/12/2026. Tổng Actual Time Tuần 3 là 46 giờ. Trong Tuần 4, Backend Completion (gồm Cancel Order, Edge Cases và Unit Test) có tổng Actual Time triển khai là 6 giờ, lần lượt là 3 giờ, 1 giờ và 2 giờ. Đây là các task thuộc baseline Tuần 3 nhưng được thực hiện trong Tuần 4. Ngoài ra, Tuần 4 ghi nhận 1 giờ sửa review MO-06 (PR #21), 0.5 giờ sửa review MO-04 (PR #25), 0.5 giờ sửa review PR #23 và 2 giờ chỉnh sửa tài liệu PR #24; các khoản đều được tách riêng khỏi Actual Time triển khai. Tổng Actual Time Tuần 4 là 10 giờ. Tổng Actual Time hiện tại của dự án là 90 giờ, trong đó có 2 giờ ước tính hồi tưởng từ Tuần 2. Các task còn lại ghi "Chưa ghi nhận" cho đến khi có số liệu thực tế.

## Lưu ý: Kế hoạch phân bổ thời gian (D-06 — điều chỉnh theo task-level)

### 1. Quyết định gốc D-06 và tình trạng áp dụng

Ngày 2026-10-26, D-06 lựa chọn phương án gia hạn tiến độ, giữ nguyên baseline estimate **208 giờ** và phạm vi chức năng đã chốt.

Phương án phân bổ ban đầu theo D-06:

| Giai đoạn | Estimate phân bổ | Trạng thái |
|---|---:|---|
| Tuần 2 | 40h | Phân bổ ban đầu |
| Tuần 3 | 40h | Phân bổ ban đầu |
| Tuần 4 | 40h | Phân bổ ban đầu |
| Tuần 5 | 40h | Phân bổ ban đầu |
| Tuần 6 | 40h | Phân bổ ban đầu |
| Sau Tuần 6 | 8h | Phần gia hạn dự kiến |
| **Tổng cộng** | **208h** | **Baseline được giữ nguyên** |

**Tình trạng áp dụng:** Bảng trên chỉ phản ánh phương án phân bổ tại thời điểm ban hành D-06, không còn là lịch thực hiện hiện hành. Sau các lần cập nhật cột `Tuần thực hiện`, lịch task-level đã thay đổi và hiện phân bổ đủ 208h vào Tuần 2–6.

Từ ngày 2026-12-23, việc theo dõi và lập kế hoạch áp dụng bảng phân bổ task-level hiện hành tại §2. Bảng gốc được giữ lại nhằm bảo toàn lịch sử quyết định; không sử dụng các mức phân bổ cũ để điều chỉnh estimate hoặc ép khối lượng công việc hiện tại về giới hạn 40h/tuần.

### 2. Phân bổ task-level hiện hành

Căn cứ cột `Tuần thực hiện` trong Bảng tổng hợp ước lượng, tổng estimate được phân bổ như sau:

| Tuần thực hiện | Estimate được phân bổ | Ghi chú |
|---|---:|---|
| Tuần 2 | 40h | Bao gồm các task baseline Tuần 2; CORS và API Test Setup được thực hiện ở Tuần 3. |
| Tuần 3 | 40h | Bao gồm các task được thực hiện trong Tuần 3 theo cột `Tuần thực hiện`. |
| Tuần 4 | 50h | Gồm 41h Frontend và 9h Backend carryover (Cancel Order, Edge Cases, Unit Test). |
| Tuần 5 | 46h | Bao gồm 9h của ba task Backend Admin Order thuộc baseline Tuần 3, được phân công thực hiện trong Tuần 5, và các task khác. |
| Tuần 6 | 32h | Bao gồm Buffer 5h; không điều chuyển estimate sang các công việc sửa review. |
| **Tổng cộng** | **208h** | Toàn bộ baseline đã được gán tuần thực hiện; không còn một khoản 8h riêng chưa phân bổ sau Tuần 6. |

Các con số trên là **khối lượng công việc ước lượng theo tuần thực hiện**, không khẳng định rằng toàn bộ khối lượng của một tuần dự án có thể hoàn thành trong một tuần dương lịch. Đặc biệt, Tuần 4 = 50h và Tuần 5 = 46h vượt mức 40h/tuần của phương án D-06 ban đầu; không được giảm estimate hoặc chuyển task chỉ để ép các tuần này về 40h.

Khi sắp xếp thứ tự triển khai, tiếp tục bảo đảm dependency: Backend API cần thiết phải sẵn sàng trước khi Frontend tích hợp; Admin Order UI phụ thuộc ba task Backend Admin Order thuộc baseline Tuần 3, được phân công thực hiện trong Tuần 5; kiểm thử và regression phải thực hiện sau khi chức năng tương ứng sẵn sàng. Nếu dependency hoặc tiến độ thực tế làm thay đổi tuần thực hiện, cập nhật cột `Tuần thực hiện` và ghi Change Log, không sửa baseline estimate nếu chưa có quyết định thay đổi estimate/phạm vi.

### 3. Khối lượng còn lại và năng lực lập kế hoạch hiện tại

Tại lần cập nhật ngày 30-12-2026:

- **Baseline Estimate toàn dự án:** 208h, giữ nguyên.
- **Actual Time đã ghi nhận:** 90h, trong đó có 2h ước tính hồi tưởng từ Tuần 2.
- **Estimate còn lại cần lập lịch:** 119h, gồm Tuần 4 = 41h, Tuần 5 = 46h và Tuần 6 = 32h. Tuần 5 bao gồm 9h công việc Backend Admin Order chuyển tiếp từ baseline Tuần 3. Backend Completion 9h thuộc baseline Tuần 3, được chuyển tiếp sang thực hiện trong Tuần 4, đã hoàn thành với Actual Time 6h và không còn nằm trong khối lượng công việc cần lập lịch.
- **Giới hạn thời gian làm việc:** Tối đa 12h/tuần, tính tổng thời gian triển khai, kiểm thử, review và sửa theo review. Đây là giới hạn tối đa, không phải mục tiêu phải sử dụng đủ 12h mỗi tuần.

Với **119h Estimate còn lại cần lập lịch** tại lần cập nhật ngày 30/12/2026:

- Tuần 4 còn 41h công việc chưa hoàn thành. Backend Completion 9h thuộc baseline Tuần 3, được chuyển tiếp sang thực hiện trong Tuần 4, đã hoàn thành và không tính vào khối lượng này.
- Tuần 5 có 46h Estimate, bao gồm 9h công việc Backend Admin Order chuyển tiếp từ baseline Tuần 3.
- Tuần 6 có 32h Estimate.
- Sau khi hoàn thành 41h công việc còn lại của Tuần 4, khối lượng Estimate cần lập lịch cho Tuần 5–6 là 78h.
- Với năng lực lập kế hoạch tối đa 12h/tuần, 119h tương đương khoảng 9,9 tuần lập kế hoạch; riêng 78h của Tuần 5–6 tương đương khoảng 6,5 tuần.

Đây là phép quy đổi phục vụ lập kế hoạch, không phải ngày hoàn thành dự án được cam kết. Thời gian thực tế còn phụ thuộc vào tiến độ, dependency, review và rework.

Không tiếp tục sử dụng khoản “gia hạn 8h sau Tuần 6” trong phương án cũ như một task hoặc buffer độc lập, vì bảng task-level hiện tại không xác định 8h đó là task cụ thể nào và đã phân bổ đủ 208h vào Tuần 2–6. Nếu sau này phát sinh công việc vượt baseline, phải ghi nhận riêng và đánh giá như thay đổi estimate/phạm vi, không gộp vào 8h gia hạn cũ.

### 4. Nguyên tắc theo dõi Estimate và Actual Time

- **Baseline Estimate:** 208 giờ; không thay đổi do việc cập nhật tuần thực hiện hoặc ghi nhận thời gian sửa review. Các công việc sửa review có Estimate = 0 và được theo dõi Actual Time riêng.
- **Task-level execution allocation:** Tuần 2 = 40h, Tuần 3 = 40h, Tuần 4 = 50h, Tuần 5 = 46h, Tuần 6 = 32h.
- **Năng lực lập kế hoạch hiện tại:** 12h/tuần; dùng để xác định thời gian lịch thực tế, không dùng để sửa giảm estimate của task.
- **Actual Time:** ghi theo thời gian thực tế đã sử dụng, không tự động thay thế baseline estimate.
- **Task chưa có dữ liệu:** ghi “Chưa ghi nhận”; nếu bổ sung bằng hồi tưởng thì phải đánh dấu là ước tính hồi tưởng, không xem là số liệu đo trực tiếp.
- **Chênh lệch Estimate–Actual:** phân tích trong Retrospective, bao gồm nguyên nhân vượt estimate, dependency, integration issue, bug và rework.
- **Thay đổi phạm vi:** không nằm trong D-06. Nếu phát sinh yêu cầu thay đổi phạm vi hoặc estimate, cần ghi nhận và đánh giá riêng thay vì tự ý điều chỉnh baseline.

---

## Change Log

| Ngày       | Mã feedback | Vị trí | Thay đổi |
|------------|---|---|---|
| 2026-10-14 | N-09 | Toàn bộ file | Đổi tên file từ `danh-muc-dau-viec-tuan-1-6.md` thành `uoc-luong-dau-viec-tuan-2-6.md` để phản ánh đúng nội dung ước lượng đầu việc. |
| 2026-10-14 | R-07 | Bảng tổng hợp ước lượng, Tuần 3 | Khôi phục baseline ước lượng Tuần 3 về 56 giờ thay vì giảm đồng loạt thời lượng task để ép vừa lịch. |
| 2026-10-20 | EST-04 | Quy ước ước lượng thời gian | Thống nhất quy ước 1 ngày làm việc tương đương 8 giờ để tính toán và đối chiếu thời lượng công việc. |
| 2026-10-20 | EST-05 | Danh sách đầu việc, Tuần 2–6 | Bổ sung task Application Logging nhằm đáp ứng yêu cầu NFR-09. |
| 2026-10-20 | EST-06 | Mô tả đầu việc Tuần 3 | Loại bỏ các nội dung liên quan đến giảm giá/coupon khỏi mô tả công việc để phù hợp với phạm vi MVP đã chốt. |
| 2026-10-20 | N-10 | Bảng tổng hợp ước lượng | Cập nhật tổng thời lượng ước lượng theo các đầu việc đã thống nhất. |
| 2026-10-20 | N-11 | Kế hoạch Tuần 3 | Ghi nhận việc tổng thời lượng công việc Tuần 3 vượt mức 40 giờ/tuần và xác định kế hoạch xử lý phần vượt tải thay vì giảm thời lượng ước lượng một cách thiếu căn cứ. |
| 2026-10-26 | D-06, T-02 | Kế hoạch phân bổ thời gian | Cập nhật kế hoạch theo quyết định gia hạn tiến độ; giữ baseline 208h, phân bổ tối đa 40h/tuần trong Tuần 2–6 và bố trí 8h gia hạn sau Tuần 6. |
| 2026-11-11 | G-07 | Bảng tổng hợp ước lượng, Tuần 2–3 và kế hoạch phân bổ thời gian | Chuyển CORS và API Test Setup từ Tuần 2 sang Tuần 3; cập nhật Estimate Week 2 từ 42h xuống 40h và Week 3 từ 56h lên 58h, giữ nguyên baseline 208h. Bổ sung cột Actual Time để theo dõi thời gian thực tế theo từng task. |
| 2026-11-13 | H-01 | Bảng tổng hợp ước lượng, Tuần 2–3 | Khôi phục baseline estimate Tuần 2 = 42h và Tuần 3 = 56h; bổ sung cột Tuần thực hiện để phân biệt tuần baseline với tuần thực hiện; ghi nhận Actual Time cho 11 task Tuần 2 theo hồi cứu, giữ CORS và API Test Setup ở tuần thực hiện 3 và để Actual Time là Chưa ghi nhận. |
| 2026-11-17 | — | Bảng tổng hợp ước lượng | Cập nhật trực tiếp trên web tuần thực hiện của các task theo review; thay đổi này không được thực hiện thông qua PR. |
| 2026-11-25 | L-01, I-02, U-01, U-02 | Bảng tổng hợp ước lượng, ghi chú Actual Time và Change Log | Cập nhật tổng Actual Time Tuần 2 = 34 giờ, Tuần 3 = 5 giờ, để trống Tuần 4 và tổng cộng = 39 giờ; bổ sung dòng Sửa theo review cho Tuần 2 (2 giờ ước tính hồi tưởng) và Tuần 3 (2 giờ sửa review PR #14); làm rõ cách phân loại Actual Time và tách lịch sử cập nhật ngày 17/11 với cập nhật ngày 25/11. |
| 2026-12-02 | Z-01 | Bảng tổng hợp ước lượng và ghi chú Actual Time | Ghi nhận Actual Time JWT (4h), Authorization (4h), review PR #14 (2h), PR #15 (1h), PR #16 (1h), PR #17 (1h); cập nhật Actual Time Tuần 3 thành 16h và tổng cộng thành 50h. |
| 2026-12-17 | — | Bảng tổng hợp ước lượng, ghi chú Actual Time và Change Log | Bổ sung Actual Time cho các task triển khai và sửa theo review trong Tuần 3; cập nhật thời gian sửa review của các PR #14–#21; điều chỉnh tổng Actual Time Tuần 3 thành 44.5 giờ và tổng Actual Time toàn dự án thành 78.5 giờ. |
| 2026-12-21 | TK-04 | Bảng tổng hợp Actual Time; ghi chú Actual Time; Change Log | Bổ sung thời gian sửa review PR #18 và #22; cập nhật tổng sửa review Tuần 3 thành 11h, Actual Time Tuần 3 thành 46h và tổng Actual Time toàn dự án thành 80h; ghi rõ sự cố Postman đã nằm trong 3h của PR #21. |
| 2026-12-23 | D-06 | Kế hoạch phân bổ thời gian | Giữ D-06 gốc như lịch sử; thay bảng 200h trong Tuần 2–6 + 8h gia hạn bằng phân bổ task-level hiện hành 40h + 40h + 50h + 46h + 32h = 208h; ghi nhận 128h Estimate được phân bổ cho Tuần 4–6 và năng lực lập kế hoạch 12h/tuần. |
| 2026-12-23 | KH-11 | Bảng tổng hợp ước lượng, Tuần 4 và Tuần 6 | Bổ sung MO-06 vào dòng Sửa theo review Tuần 4 với Estimate = 0, nguồn review PR #21; khôi phục Buffer Tuần 6 về 5h và giữ nguyên baseline 208h. |
| 2026-12-29 | — | Bảng tổng hợp Actual Time, §3 và Change Log | Ghi nhận hoàn thành Backend Completion thuộc baseline Tuần 3, được chuyển tiếp sang thực hiện trong Tuần 4; cập nhật Actual Time toàn dự án từ 80h lên 87.5h và Estimate còn lại cần lập lịch từ 128h xuống 119h (Tuần 4 còn 41h, Tuần 5 = 46h, Tuần 6 = 32h); giữ nguyên baseline 208h và năng lực lập kế hoạch tối đa 12h/tuần. |
| 2026-12-30 | KH-18 | Bảng tổng hợp Actual Time, ghi chú Actual Time và Change Log | Ghi nhận 6h triển khai Backend Completion trong Tuần 4, thuộc Baseline Estimate của Tuần 3; ghi nhận riêng 1.5h sửa theo review PR #21 và #25; cập nhật Actual Time Tuần 4 thành 7.5h và tổng Actual Time toàn dự án thành 87.5h. Giữ nguyên Baseline Estimate 208h. |
| 2026-12-31 | KH-16 | Bảng tổng hợp Actual Time, ghi chú Actual Time và Change Log | Ghi nhận riêng 0.5h sửa theo review PR #23 và 2h sửa theo review PR #24; cập nhật Actual Time Tuần 4 từ 7.5h lên 10h và tổng Actual Time toàn dự án từ 87.5h lên 90h; giữ nguyên Baseline Estimate 208h. |
| 2026-12-31 | KH-14 | Toàn file | Tái cấu trúc tài liệu: thay phần hướng dẫn Tuần 1 bằng nguyên tắc theo dõi Estimate/Actual Time; đổi tiêu đề bảng, cột "Tuần" thành "Tuần baseline"; mục D-06 giữ phương án 40h/tuần ban đầu làm lịch sử và bổ sung bảng phân bổ theo task (40/40/50/46/32 = 208h). File đã chuyển từ bài tập ước lượng sang tài liệu theo dõi; reviewer chấp nhận ngày 31/12/2026. |
