# KẾ HOẠCH TUẦN 4 – FRONTEND VÀ HOÀN THIỆN BACKEND NGHIỆP VỤ CHÍNH

| Thông tin | Giá trị                                                                                                                  |
|---|--------------------------------------------------------------------------------------------------------------------------|
| Người lập | Nguyễn Minh Quân                                                                                                         |
| Ngày cập nhật | 31/12/2026                                                                                                               |
| Căn cứ | Kế hoạch triển khai Tuần 4; baseline Estimate Tuần 2–6; kết quả review PR #24 và các quyết định D-15 đến D-18. |

**Thời gian thực hiện dự kiến:** Từ 04/01/2027; ngày bắt đầu thực tế phụ thuộc vào việc PR #24 được merge. KH-03 đã được chốt theo D-15 đến D-18 ngày 30/12/2026. Ngày hoàn thành toàn dự án dự kiến: 02/04/2027.
**Khối lượng phân bổ thực hiện Tuần 4:** 50 giờ, gồm 9 giờ Backend Completion chuyển tiếp từ baseline Tuần 3 và 41 giờ Frontend Customer.
**Phạm vi:** Backend Completion (đã hoàn thành) và Frontend Customer (còn 41 giờ Estimate).

---

## 1. Tổng quan

### 1.1. Mục tiêu

Phạm vi kế hoạch Tuần 4 ban đầu bao gồm triển khai giao diện Frontend Customer, tích hợp với các API Backend và xử lý các công việc Backend chuyển tiếp từ Tuần 3. Tại thời điểm cập nhật 31/12/2026, Backend Completion đã hoàn thành; Frontend Customer chưa bắt đầu và vẫn phụ thuộc vào các điều kiện tại §3.8 và §3.9.

Các mục tiêu chính:

1. Thiết lập môi trường và cấu trúc Frontend.
2. Xây dựng lớp giao tiếp giữa Frontend và Backend API.
3. Hoàn thiện giao diện Authentication và cơ chế quản lý trạng thái đăng nhập.
4. Xây dựng các giao diện Customer: Product List, Product Detail, Cart, Checkout và My Orders.
5. Hoàn thiện các trạng thái Loading, Error, Empty và Responsive cơ bản.
6. Hoàn thiện Backend Cancel Order, Edge Cases và Unit Test tổng hợp.
7. Kiểm tra tích hợp giữa Frontend và Backend, bảo đảm các luồng nghiệp vụ chính hoạt động đúng.

### 1.2. Phạm vi và khối lượng công việc

| STT | Công việc | Estimate |
|---|---|---:|
| 1 | Frontend Setup | 3h |
| 2 | API Layer | 3h |
| 3 | Authentication UI | 4h |
| 4 | Authentication State | 4h |
| 5 | Product List | 4h |
| 6 | Product Search/Filter | 3h |
| 7 | Product Detail | 3h |
| 8 | Cart UI | 4h |
| 9 | Checkout UI | 4h |
| 10 | My Orders | 4h |
| 11 | Loading/Error State | 2h |
| 12 | Responsive | 3h |
| | **Tổng Frontend** | **41h** |
| 13 | Backend Cancel Order | 4h |
| 14 | Backend Edge Cases | 2h |
| 15 | Backend Unit Test tổng hợp | 3h |
| | **Tổng Backend chuyển tiếp** | **9h** |
| | **TỔNG CỘNG** | **50h** |

Actual Time của các công việc trong tuần sẽ được cập nhật trong quá trình thực hiện và khi tổng kết.

### 1.3. Phạm vi chức năng

**Frontend Customer:**

- Đăng ký và đăng nhập.
- Quản lý trạng thái xác thực và JWT.
- Xem danh sách sản phẩm.
- Tìm kiếm, lọc, sắp xếp và phân trang sản phẩm.
- Xem chi tiết sản phẩm và thêm sản phẩm vào Cart.
- Xem và cập nhật Cart.
- Checkout và nhập thông tin giao hàng.
- Xem lịch sử đơn hàng, chi tiết đơn hàng và hủy đơn khi trạng thái còn PENDING.

**Backend chuyển tiếp:**

- Hủy đơn hàng theo quy tắc nghiệp vụ.
- Xử lý các trường hợp biên của nghiệp vụ chính.
- Bổ sung Unit Test tổng hợp.

Không mở rộng sang các chức năng Admin UI trong phạm vi tuần này.

---

## 2. Yêu cầu kỹ thuật và nghiệp vụ

### 2.1. Frontend Setup

- Khởi tạo và cấu hình dự án Frontend.
- Thiết lập routing.
- Cấu hình môi trường và Backend API base URL.
- Bảo đảm Frontend có thể chạy độc lập và giao tiếp với Backend.

### 2.2. API Layer

- Xây dựng lớp API client/service để tập trung xử lý HTTP requests.
- Tổ chức các API service theo nhóm chức năng.
- Thống nhất cách xử lý response và error từ Backend.
- Không phân tán logic gọi API trực tiếp trong các component giao diện.

### 2.3. Authentication

- Xây dựng giao diện Login và Register.
- Tích hợp với Auth API.
- Quản lý JWT và trạng thái đăng nhập.
- Thiết lập protected routes cho các trang yêu cầu xác thực.
- Chỉ gửi Bearer Token hợp lệ trong các request cần xác thực.
- Khi nhận lỗi 401 do token hết hạn hoặc không hợp lệ, xóa token và chuyển trạng thái người dùng về Guest/logged-out.

**Wireframe tham chiếu:**
- [C-01 – Đăng nhập Customer](../02-design/wireframes/customer/C-01_Đăng%20nhập%20Customer.png)
- [C-02 – Đăng ký Customer](../02-design/wireframes/customer/C-02_Đăng%20ký%20Customer.png)

### 2.4. Product

- Hiển thị danh sách sản phẩm.
- Hỗ trợ tìm kiếm, lọc, sắp xếp và phân trang theo API.
- Hiển thị chi tiết sản phẩm.
- Cho phép thêm sản phẩm vào Cart.
- Thể hiện trạng thái sản phẩm không khả dụng hoặc hết hàng.

**Wireframe tham chiếu:**
- [C-03 – Danh sách sản phẩm](../02-design/wireframes/customer/C-03_Danh%20sách%20sản%20phẩm.png)
- [C-04a – Chi tiết sản phẩm khi còn hàng](../02-design/wireframes/customer/C-04a_Chi%20tiết%20sản%20phẩm%20khi%20còn%20hàng.png)
- [C-04b – Chi tiết sản phẩm khi hết hàng](../02-design/wireframes/customer/C-04b_Chi%20tiết%20sản%20phẩm%20khi%20hết%20hàng.png)

### 2.5. Cart và Checkout

- Hiển thị Cart của Customer hiện tại.
- Hỗ trợ cập nhật số lượng và xóa CartItem.
- Hiển thị trạng thái khả dụng của từng sản phẩm.
- Không cho phép Checkout khi Cart không hợp lệ.
- Xây dựng Checkout UI với thông tin giao hàng và Order Summary.
- Không bổ sung lựa chọn phương thức thanh toán hoặc tích hợp Payment Gateway.

**Wireframe tham chiếu:**
- [C-05 – Giỏ hàng](../02-design/wireframes/customer/C-05_Giỏ%20hàng.png)
- [C-06 – Checkout](../02-design/wireframes/customer/C-06_Checkout.png)
- [C-07 – Đặt hàng thành công](../02-design/wireframes/customer/C-07_Đặt%20hàng%20thành%20công.png)

### 2.6. My Orders

- Hiển thị lịch sử đơn hàng.
- Xem chi tiết đơn hàng.
- Hiển thị trạng thái đơn hàng.
- Cho phép Customer hủy đơn khi đơn hàng còn PENDING.
- Các thao tác phải tuân thủ quy tắc nghiệp vụ từ Backend API.

**Wireframe tham chiếu:**
- [C-08 – Đơn hàng của tôi](../02-design/wireframes/customer/C-08_Đơn%20hàng%20của%20tôi.png)
- [C-09 – Chi tiết đơn hàng](../02-design/wireframes/customer/C-09_Chi%20tiết%20đơn%20hàng.png)

### 2.7. Loading, Error và Responsive

- Có trạng thái Loading khi chờ API.
- Có thông báo Error khi request thất bại.
- Có Empty State khi không có dữ liệu.
- Hiển thị thông báo phù hợp với kết quả thao tác.
- Bảo đảm các trang Customer sử dụng được trên màn hình desktop và mobile ở mức responsive cơ bản.

**Wireframe tham chiếu cho giao diện mobile:**
- [M-01 – Danh sách sản phẩm](../02-design/wireframes/mobile/M-01_Danh%20sách%20sản%20pham.png)
- [M-02 – Giỏ hàng](../02-design/wireframes/mobile/M-02_Giỏ%20hàng.png)

### 2.8. Backend chuyển tiếp

#### 2.8.1. Cancel Order

Hoàn thiện API `PATCH /orders/{id}/cancel` theo API Specification §11.3 và các quy tắc:

- Chỉ tài khoản có role `CUSTOMER` được thực hiện.
- Customer chỉ được hủy đơn hàng thuộc quyền sở hữu của mình.
- Trả `404 Not Found` nếu Order không tồn tại.
- Trả `403 Forbidden` nếu Customer không sở hữu Order.
- Chỉ cho phép hủy Order có trạng thái `PENDING`; trả `409 Conflict` nếu Order đã chuyển sang trạng thái khác.
- Sử dụng conditional update để chuyển trạng thái Order từ `PENDING` sang `CANCELLED`, với điều kiện cập nhật có kiểm tra trạng thái hiện tại (`WHERE id = ? AND order_status = 'PENDING'`).
- Kiểm tra số dòng được cập nhật. Nếu không cập nhật được do trạng thái đã thay đổi, không được restore stock.
- Restore stock trong cùng transaction với việc cập nhật trạng thái Order. Nếu một bước thất bại, toàn bộ transaction phải rollback.
- Bảo đảm hai request hủy đồng thời không thể restore stock hai lần.
- Response tuân thủ API Specification §11.3.

#### 2.8.2. Edge Cases

Rà soát và xử lý các trường hợp biên còn thiếu trong phạm vi nghiệp vụ Backend, bao gồm:

- Customer hủy Order không thuộc quyền sở hữu.
- Order không tồn tại hoặc không còn ở trạng thái `PENDING`.
- Hai request Cancel Order đồng thời; không restore stock hai lần.
- Restore stock thất bại; transaction phải rollback.
- Cart được tạo đồng thời cho cùng Customer (CA-05); bảo đảm không tạo nhiều Cart trái với constraint nghiệp vụ.
- Tìm kiếm Product có ký tự đặc biệt `%` và `_` (MO-07); xử lý escaping đúng để keyword được hiểu theo yêu cầu tìm kiếm.
- Rà soát các trường hợp Product không còn ACTIVE, hết hàng hoặc quantity không hợp lệ trong các nghiệp vụ liên quan.

Các mục review bổ sung như MO-04, MO-05 và TK-05 được theo dõi riêng trong bảng mục chuyển từ review Tuần 3, không mặc nhiên gộp toàn bộ vào Estimate 2h Edge Cases.

#### 2.8.3. Unit Test tổng hợp

Bổ sung hoặc hoàn thiện Unit Test cho các nghiệp vụ còn thiếu:

- Cancel Order thành công và stock được restore đúng.
- Cancel Order lần thứ hai trả `409 Conflict`, stock không thay đổi.
- Customer không sở hữu Order nhận `403 Forbidden`.
- Order không tồn tại trả `404 Not Found`.
- Order không ở trạng thái `PENDING` không được hủy.
- Hai thao tác hủy đồng thời không gây restore stock hai lần.
- Transaction rollback khi thao tác cập nhật Order hoặc restore stock thất bại.
- Các trường hợp Edge Cases được bổ sung theo phạm vi đã xác định.

Phạm vi Unit Test cần ưu tiên business logic và các trường hợp có nguy cơ gây sai lệch dữ liệu; các kiểm tra API/transaction integration được thực hiện bằng test phù hợp với tầng xử lý tương ứng.

#### 2.8.4. Mục chuyển tiếp từ review Tuần 3

Bảng dưới đây theo dõi các mục review được chuyển tiếp sang Tuần 4. Estimate của ba nhóm Backend Completion vẫn giữ nguyên 9h: Cancel Order 4h, Edge Cases 2h và Unit Test tổng hợp 3h. Không tự động cộng thêm Estimate cho các mục review nếu chưa có xác nhận về phạm vi và cách phân bổ.

| Mã review | Nguồn / nội dung | Phạm vi xử lý dự kiến | Nhóm công việc | Estimate và cách theo dõi |
|---|---|---|---|---|
| MO-04 | Review Tuần 3 – vấn đề N+1 khi lấy Category trong danh sách Product | Rà soát truy vấn lấy Category khi trả danh sách Product; tránh N+1 và kiểm tra kết quả truy vấn sau điều chỉnh | Backend Product | Chưa phân bổ Estimate riêng. Ghi Actual Time ở dòng Sửa theo review nếu thực hiện; cần reviewer xác nhận việc có nằm trong 2h Edge Cases hoặc 3h Unit Test hay không |
| MO-05 | Review Tuần 3 – trùng lặp logic tìm kiếm Admin/Public | Đánh giá khả năng dùng chung logic tìm kiếm; bảo toàn filter, phân quyền và response hiện tại | Backend Product | Ưu tiên sau các mục bắt buộc; chưa có Estimate bổ sung được chốt. Ghi Actual Time riêng nếu thực hiện; nếu chưa thực hiện, ghi Deferred |
| MO-06 | Review PR #21 – Customer Order: xử lý ForbiddenException | Sửa xử lý trường hợp Customer không có quyền truy cập Order; thực hiện trước Cancel Order | Backend Customer Order | Estimate 0h; ghi Actual Time tại dòng Sửa theo review Tuần 4 trong file ước lượng. Không cộng vào 9h Backend Completion và không điều chuyển Estimate từ Buffer Tuần 6 |
| MO-07 | Review Tuần 3 – tìm kiếm Product chưa escape ký tự `%` và `_` | Escape ký tự wildcard để keyword được hiểu theo yêu cầu tìm kiếm literal; bổ sung kiểm thử phù hợp | Backend Product Search | Được đưa vào phạm vi Edge Cases 2h theo kế hoạch hiện tại; ghi Actual Time riêng để truy vết |
| TK-05 | Review PR #22 – API Specification: thiếu quy định thứ tự trừ tồn kho | Bổ sung quy tắc xử lý trừ tồn kho theo `productId` tăng dần nhằm hạn chế deadlock; cập nhật tài liệu API | API Specification / Checkout | Thực hiện trong PR tài liệu; chưa có Estimate bổ sung được chốt. Không tự cộng vào 2h Edge Cases nếu chưa được reviewer xác nhận |
| CA-05 | Review Tuần 3 – race condition khi tạo Cart đồng thời cho cùng Customer | Bảo đảm một Customer không có nhiều Cart do các request tạo đồng thời; kiểm tra unique constraint và xử lý cạnh tranh khi tạo Cart | Backend Cart | Được đưa vào phạm vi Edge Cases 2h theo kế hoạch hiện tại; ghi Actual Time riêng để truy vết |

**Nguyên tắc theo dõi:**

- Estimate 2h Edge Cases và 3h Unit Test tổng hợp là Estimate của hai nhóm công việc, không phải Estimate mặc định cho từng mã review.
- MO-07 và CA-05 nằm trong phạm vi Edge Cases 2h theo kế hoạch hiện tại.
- MO-04, MO-05 và TK-05 cần được xác nhận cách phân bổ hoặc trạng thái thực hiện; không tự ý gộp vào Estimate 2h Edge Cases hoặc 3h Unit Test.
- MO-06 có Estimate 0h và được theo dõi Actual Time riêng.
- Nếu reviewer xác nhận một mục cần thời gian ngoài phạm vi hiện tại, phải ghi nhận đề xuất điều chỉnh riêng trước khi thay đổi baseline.

---

## 3. Kế hoạch triển khai

Tuần 4 được chia thành 7 giai đoạn theo nhóm công việc và dependency. Thứ tự trình bày dưới đây thể hiện cấu trúc quản lý công việc; không bắt buộc mọi giai đoạn phải thực hiện hoàn toàn tuần tự. Các công việc có thể triển khai song song khi dependency kỹ thuật cho phép.

### 3.1. Giai đoạn 1 – Backend Completion

**Estimate: 9h**

Giai đoạn này được phép triển khai độc lập với các quyết định kỹ thuật Frontend. Backend Completion có thể thực hiện song song với Frontend Foundation khi không có dependency trực tiếp.

| Công việc | Estimate | Phạm vi |
|---|---:|---|
| MO-06 – Fix ForbiddenException | 0h | Review fix PR #21; theo dõi Actual Time riêng, thực hiện trước Cancel Order |
| Cancel Order | 4h | Hoàn thiện API `PATCH /orders/{id}/cancel`, ownership check, trạng thái PENDING, conditional update và restore stock transactional |
| Edge Cases | 2h | Xử lý CA-05, MO-07 và các trường hợp biên nghiệp vụ còn thiếu đã xác định |
| Unit Test tổng hợp | 3h | Bổ sung test cho Cancel Order, stock restoration, ownership, transaction rollback và các business logic còn thiếu |

**Thứ tự triển khai:**

1. MO-06: Fix ForbiddenException trước Cancel Order để bảo đảm xử lý đúng trường hợp Customer không có quyền truy cập.
2. Cancel Order: hoàn thiện nghiệp vụ hủy đơn và restore stock.
3. Edge Cases: xử lý các trường hợp biên thuộc phạm vi đã xác định.
4. Unit Test tổng hợp: bổ sung và chạy kiểm thử cho các nghiệp vụ tương ứng.

**Kết quả cần đạt:**

- Cancel Order tuân thủ đầy đủ API Specification §11.3.
- Conditional update và transaction bảo đảm không restore stock hai lần.
- Edge Cases đã xác định được xử lý hoặc có ghi nhận rõ ràng nếu cần tách thành công việc riêng.
- Unit Test cho các trường hợp thành công, thất bại và concurrency quan trọng được bổ sung.
- Maven Test Suite chạy thành công; không gây regression cho nghiệp vụ Backend đã hoàn thành.

**Lưu ý về Estimate:** MO-06 có Estimate = 0h và không nằm trong 9h Backend Completion. Actual Time của MO-06 được ghi riêng tại dòng `Sửa theo review` Tuần 4 trong file ước lượng. Không điều chuyển Estimate từ Buffer Tuần 6.

### 3.2. Giai đoạn 2 – Frontend Foundation

**Estimate: 6h**

Bao gồm:

- Frontend Setup: 3h.
- API Layer: 3h.

Kết quả cần đạt:

- Dự án Frontend khởi chạy thành công.
- Có cấu hình môi trường và API base URL.
- Có routing cơ bản.
- Có lớp API client/service thống nhất.
- Có cơ chế xử lý response và error dùng chung.

### 3.3. Giai đoạn 3 – Authentication

**Estimate: 8h**

Bao gồm:

- Authentication UI: 4h.
- Authentication State: 4h.

Kết quả cần đạt:

- Login và Register hoạt động với Backend Auth API.
- Trạng thái đăng nhập được quản lý nhất quán.
- JWT được sử dụng trong các request cần xác thực.
- Protected routes hoạt động đúng.
- Khi nhận lỗi 401 do token hết hạn hoặc không hợp lệ, token được xóa và trạng thái người dùng chuyển về Guest/logged-out.

**Wireframe tham chiếu:** C-01, C-02.

### 3.4. Giai đoạn 4 – Product

**Estimate: 10h**

Bao gồm:

- Product List: 4h.
- Product Search/Filter: 3h.
- Product Detail: 3h.

Kết quả cần đạt:

- Hiển thị danh sách sản phẩm từ Backend.
- Tìm kiếm, lọc, sắp xếp và phân trang hoạt động theo API.
- Xem được thông tin chi tiết sản phẩm.
- Có thể thêm sản phẩm vào Cart.
- Hiển thị đúng trạng thái sản phẩm không khả dụng hoặc hết hàng.

**Wireframe tham chiếu:** C-03, C-04a, C-04b, M-01.

### 3.5. Giai đoạn 5 – Cart và Checkout

**Estimate: 8h**

Bao gồm:

- Cart UI: 4h.
- Checkout UI: 4h.

Kết quả cần đạt:

- Hiển thị Cart của Customer hiện tại.
- Cập nhật số lượng và xóa CartItem.
- Hiển thị trạng thái khả dụng của từng CartItem.
- Ngăn Checkout khi Cart không hợp lệ.
- Hiển thị thông tin giao hàng và Order Summary.
- Không bổ sung lựa chọn phương thức thanh toán hoặc Payment Gateway.

**Wireframe tham chiếu:** C-05, C-06, C-07, M-02.

### 3.6. Giai đoạn 6 – My Orders

**Estimate: 4h**

Bao gồm:

- My Orders: 4h.

Kết quả cần đạt:

- Hiển thị lịch sử đơn hàng.
- Xem được chi tiết đơn hàng.
- Hiển thị đúng trạng thái đơn hàng.
- Hỗ trợ hủy đơn PENDING theo Backend API.
- Xử lý phù hợp các lỗi nghiệp vụ trả về từ Backend.

**Wireframe tham chiếu:** C-08, C-09.

### 3.7. Giai đoạn 7 – UI Quality và Responsive

**Estimate: 5h**

Bao gồm:

- Loading/Error State: 2h.
- Responsive: 3h.

Kết quả cần đạt:

- Các màn hình chính có Loading, Error và Empty State.
- Có thông báo phù hợp sau các thao tác API.
- Các trang Customer đáp ứng yêu cầu responsive cơ bản trên desktop và mobile.
- Các trạng thái giao diện được kiểm tra lại trên những luồng Customer chính.

**Wireframe tham chiếu:** M-01, M-02.

### 3.8. Lựa chọn kỹ thuật Frontend (KH-03)

Các lựa chọn kỹ thuật cốt lõi dưới đây đã được chốt theo KH-03 ngày 30/12/2026 và là cơ sở triển khai Frontend Customer MVP. Cấu hình môi trường và cấu trúc thư mục là phương án tổ chức triển khai; có thể được điều chỉnh qua review mà không làm thay đổi các lựa chọn kỹ thuật cốt lõi. Điều kiện bắt đầu Frontend được xác định tại §3.9 và §3.10.

#### 3.8.1. Framework và công cụ xây dựng

**Lựa chọn đã thống nhất: React + Vite + JavaScript (ES Modules).**

Lý do:
- React hỗ trợ xây dựng giao diện theo component, thuận tiện tái sử dụng các thành phần như Header, ProductCard, CartItem và Form.
- Vite có thời gian khởi động và cập nhật môi trường phát triển nhanh, cấu hình đơn giản.
- JavaScript phù hợp với phạm vi dự án hiện tại, tránh phát sinh thêm chi phí thiết lập TypeScript khi thời gian triển khai có giới hạn.

#### 3.8.2. Routing

**Lựa chọn đã thống nhất: React Router.**

Lý do:
- Hỗ trợ tổ chức các tuyến đường riêng cho Customer và Admin.
- Hỗ trợ Protected Route để kiểm soát quyền truy cập theo trạng thái đăng nhập và vai trò.
- Cho phép điều hướng giữa các trang mà không phải tải lại toàn bộ ứng dụng.

#### 3.8.3. HTTP Client

**Lựa chọn đã thống nhất: Axios.**

Lý do:
- Hỗ trợ cấu hình tập trung `baseURL` và timeout.
- Có Request Interceptor để bổ sung JWT Bearer Token vào các request cần xác thực.
- Có Response Interceptor để xử lý lỗi API và chuẩn hóa cách phản hồi cho giao diện.
- Giúp tránh lặp lại logic gọi API và xử lý lỗi ở từng component.

#### 3.8.4. Quản lý State

**Lựa chọn đã thống nhất: React Context API kết hợp Hooks.**

Phạm vi sử dụng:
- Auth Context: quản lý trạng thái đăng nhập, thông tin người dùng và vai trò.
- Local Component State: quản lý dữ liệu biểu mẫu, trạng thái Loading, Error, Empty và các tương tác giao diện cục bộ.
- Custom Hooks: đóng gói logic có thể tái sử dụng.

Lý do:
- Phạm vi ứng dụng hiện tại chưa cần thư viện quản lý State phức tạp như Redux.
- Context API và Hooks là các tính năng có sẵn của React, giảm dependency và chi phí thiết lập.

#### 3.8.5. CSS Framework

**Lựa chọn đã thống nhất: Tailwind CSS thay vì Bootstrap.**

Lý do:
- Tailwind CSS cung cấp các utility class, thuận tiện tùy chỉnh giao diện theo thiết kế riêng.
- Phù hợp với việc xây dựng giao diện Customer và Admin có bố cục khác nhau.
- Hỗ trợ responsive thông qua các breakpoint và utility class.
- Bootstrap cung cấp sẵn nhiều component và kiểu giao diện mặc định, nhưng mức độ tùy chỉnh sâu có thể cần ghi đè CSS hoặc điều chỉnh nhiều hơn.

#### 3.8.6. Lưu trữ và tích hợp JWT

**Phương án tương thích với Backend hiện tại: lưu JWT trong `sessionStorage`.**

Cách triển khai dự kiến:
- Sau khi đăng nhập thành công, lưu access token vào `sessionStorage`.
- Axios Request Interceptor đọc token và bổ sung header `Authorization: Bearer <token>` cho các API cần xác thực.
- Auth Context quản lý trạng thái đăng nhập và thông tin người dùng.
- Khi tải lại trang, ứng dụng kiểm tra token trong `sessionStorage` để khôi phục trạng thái xác thực.
- Khi đăng xuất, xóa token và đưa trạng thái xác thực về chưa đăng nhập.
- Khi nhận lỗi xác thực phù hợp từ Backend, ứng dụng xử lý trạng thái đăng nhập hết hạn và yêu cầu người dùng đăng nhập lại.

Lý do cân nhắc:
- Tương thích với cơ chế xác thực hiện tại của Backend sử dụng JWT Bearer Token trong HTTP Authorization Header.
- Không yêu cầu thay đổi cơ chế xác thực hiện tại của Backend.
- Token có phạm vi lưu trữ theo phiên tab, không tồn tại lâu dài như khi sử dụng `localStorage`.

Đánh đổi bảo mật:
- `sessionStorage` vẫn có thể được JavaScript truy cập. Nếu ứng dụng tồn tại lỗ hổng XSS, token có nguy cơ bị đánh cắp.
- Vì vậy, đây là phương án thuận tiện cho việc tích hợp với Backend hiện tại, không phải phương án có mức bảo vệ token tốt nhất.
- Cần hạn chế nguy cơ XSS thông qua việc kiểm soát dữ liệu đầu vào, tránh sử dụng HTML không an toàn và áp dụng các biện pháp bảo mật phù hợp.
- Không lưu mật khẩu hoặc thông tin nhạy cảm khác trong `sessionStorage`.

**Phương án thay thế dài hạn: HttpOnly Cookie.**

HttpOnly Cookie có ưu điểm là JavaScript phía Frontend không thể trực tiếp đọc giá trị Cookie chứa JWT. Tuy nhiên, phương án này cần Backend hỗ trợ:
- Backend thiết lập Cookie với thuộc tính `HttpOnly`, `Secure` khi triển khai HTTPS và `SameSite` phù hợp.
- Cấu hình Spring Security để đọc và xác thực JWT từ Cookie.
- Cấu hình CORS cho phép gửi credentials giữa Frontend và Backend.
- Xây dựng chiến lược phòng chống CSRF phù hợp.

Vì vậy, HttpOnly Cookie không phải thay đổi chỉ thực hiện ở Frontend. Đây là phương án cần được đánh giá riêng nếu reviewer yêu cầu tăng cường bảo mật theo hướng này.

#### 3.8.7. Cấu hình môi trường và kết nối Backend

**Phương án triển khai: sử dụng biến môi trường của Vite thông qua file `.env`.**

Ví dụ:
- `VITE_API_BASE_URL=http://localhost:8080/api`

Nguyên tắc:
- Axios sử dụng `VITE_API_BASE_URL` để cấu hình địa chỉ Backend.
- Cung cấp `.env.example` để mô tả các biến môi trường cần thiết.
- Không đưa JWT, mật khẩu, secret hoặc thông tin xác thực vào file `.env` phía Frontend.
- Cấu hình CORS được thực hiện ở Backend; Frontend sử dụng đúng API base URL và header xác thực theo hợp đồng API hiện tại.

#### 3.8.8. Cấu trúc thư mục đề xuất

```text
frontend/
├── public/
├── src/
│   ├── assets/
│   ├── components/
│   ├── layouts/
│   ├── pages/
│   │   ├── customer/
│   │   └── admin/
│   ├── routes/
│   ├── contexts/
│   ├── hooks/
│   ├── services/
│   │   ├── api.js
│   │   ├── auth.service.js
│   │   ├── product.service.js
│   │   ├── cart.service.js
│   │   └── order.service.js
│   ├── utils/
│   ├── App.jsx
│   └── main.jsx
├── .env.example
├── .gitignore
└── package.json
```

Lý do:
- Phân tách giao diện, routing, quản lý trạng thái và giao tiếp API.
- Tách trang Customer và Admin để dễ kiểm soát phạm vi và quyền truy cập.
- Tập trung cấu hình Axios và các API service để thuận tiện bảo trì.

**Các lựa chọn kỹ thuật đã thống nhất trong kế hoạch:**
- React + Vite + JavaScript (ES Modules).
- React Router.
- Axios.
- React Context API kết hợp Hooks.
- Tailwind CSS thay vì Bootstrap.
- JWT lưu trong `sessionStorage` cho MVP; không triển khai HttpOnly Cookie trong phạm vi hiện tại.

**Trạng thái xác nhận KH-03:**

KH-03 đã được reviewer chốt ngày 30/12/2026 theo các quyết định D-15 đến D-18. Các lựa chọn kỹ thuật tại mục này là căn cứ triển khai Frontend Customer MVP, không còn là đề xuất chờ xác nhận.

Frontend Foundation và các công việc phụ thuộc chỉ được bắt đầu sau khi PR #24 được merge. Nếu PR chưa được merge, cần điều chỉnh lịch triển khai; không bắt đầu trước để giữ ngày dự kiến.

Cấu trúc thư mục tại mục 3.8.8 là phương án tổ chức triển khai đề xuất, có thể điều chỉnh trong quá trình review.

### 3.9. Quan hệ phụ thuộc và thứ tự triển khai

Các dependency chính:

- Frontend Foundation là nền tảng cho các giai đoạn Frontend tiếp theo.
- Authentication phụ thuộc vào Frontend Foundation và Auth API.
- Toàn bộ công việc Frontend Customer, bao gồm Frontend Foundation, Authentication, API Layer, Product, Cart, Checkout, My Orders và UI Quality/Responsive, chỉ bắt đầu sau khi PR #24 được merge. Ngày 04/01/2027 là ngày bắt đầu dự kiến, không phải cam kết nếu PR chưa được merge.
- KH-03 đã được chốt; triển khai theo thứ tự dependency sau khi PR #24 được merge. Không tự ý thay đổi các lựa chọn kỹ thuật đã thống nhất tại §3.8.
- Product phụ thuộc vào API Layer và Product API; thao tác Add to Cart sử dụng Cart API.
- Cart và Checkout phụ thuộc vào Product và Cart API.
- My Orders phụ thuộc vào Authentication, Order API và Backend Cancel Order.
- UI Quality và Responsive áp dụng xuyên suốt quá trình xây dựng giao diện; Giai đoạn 7 tập trung rà soát và hoàn thiện tổng thể.
- Backend Completion đã hoàn thành, bao gồm nghiệp vụ Cancel Order và các kiểm thử liên quan. Vì vậy, không còn công việc Backend Completion cần triển khai song song với Frontend Foundation. Khi Frontend được phép bắt đầu, My Orders có thể tích hợp và kiểm thử luồng hủy đơn thông qua Backend API hiện có.

Thứ tự trên là định hướng phối hợp công việc, không phải lịch phân bổ giờ theo ngày. Lịch thực hiện và milestone cần được cập nhật theo tiến độ thực tế và khả năng đáp ứng dependency.

### 3.10. Lịch thực hiện và Cột mốc Tuần 4

**Ngày cập nhật kế hoạch:** 31/12/2026.

**Tình trạng tại thời điểm cập nhật:**

- Backend Completion (9h Estimate) đã hoàn thành.
- Frontend Customer (41h Estimate) chưa bắt đầu; chỉ được triển khai sau khi PR #24 được merge. KH-03 đã được chốt theo D-15 đến D-18 ngày 30/12/2026.
- Các công việc Tuần 5 và Tuần 6 chưa thực hiện.

**Mục tiêu:** Tiếp tục hoàn thành phạm vi Frontend Customer của Tuần 4, sau đó triển khai các công việc Tuần 5 và Tuần 6 theo baseline Estimate đã thống nhất.

#### 3.10.1. Năng lực thực hiện và nguyên tắc lập lịch

**Năng lực thực hiện tối đa: 12 giờ/tuần.**

Căn cứ lập kế hoạch:

- Tuần 3 ghi nhận 46 giờ Actual Time, bao gồm 35 giờ triển khai và 11 giờ sửa theo review.
- Trong giai đoạn tiếp theo, chủ động cam kết bố trí tối đa 12 giờ/tuần cho toàn bộ công việc của dự án.
- Mức 12 giờ/tuần là giới hạn năng lực lập kế hoạch, không phải chỉ tiêu Actual Time bắt buộc phải đạt.
- Actual Time được ghi nhận theo thời gian thực tế, không điều chỉnh để khớp với Estimate hoặc lịch dự kiến.
- Tổng thời gian triển khai, kiểm thử, review và sửa theo review đều phải nằm trong giới hạn 12 giờ/tuần.
- Không mặc định phân bổ công việc vào cuối tuần hoặc ngày nghỉ lễ. Ngày 01/01/2027 được xem là ngày nghỉ lễ khi xây dựng lịch.
- Không tăng thời lượng làm việc vượt giới hạn để bù cho công việc bị chậm tiến độ.

**Điều kiện bắt đầu Frontend:**

Frontend Foundation và các công việc phụ thuộc chỉ được bắt đầu sau khi PR #24 được merge. Ngày 04/01/2027 là ngày bắt đầu dự kiến, không phải cam kết nếu PR chưa được merge. Nếu chưa đủ điều kiện, phải điều chỉnh lịch thay vì bắt đầu trước. Việc thay đổi lịch không làm thay đổi Actual Time hoặc Baseline Estimate đã ghi nhận.

**Dự trù thời gian review:**

- Mỗi PR dự kiến cần khoảng 0,5–1 ngày làm việc dự trù trên lịch cho quá trình review và xử lý phản hồi.
- Khoảng thời gian này là dự trù theo lịch, không mặc định tương đương với số giờ Actual Time phát sinh.
- Chỉ thời gian thực tế dành cho review và xử lý phản hồi mới được ghi nhận vào Actual Time của công việc tương ứng.
- Thời gian chờ reviewer phản hồi có thể làm kéo dài lịch theo ngày lịch, nhưng không được tính là thời gian làm việc thực tế.
- Nếu phát sinh nhiều vòng review hoặc lỗi cần sửa thêm, lịch hoàn thành dự kiến phải được cập nhật tương ứng.
- Thời gian review và sửa review không được sử dụng làm lý do để vượt quá giới hạn 12 giờ/tuần.

#### 3.10.2. Khối lượng công việc còn lại

| Phạm vi | Estimate còn lại | Điều kiện triển khai |
|---|---:|---|
| Frontend Customer – Tuần 4 | 41h | Sau khi PR #24 được merge |
| Tuần 5 | 46h | Sau khi hoàn thành các dependency tương ứng |
| Tuần 6 | 32h | Sau khi hoàn thành các dependency tương ứng |
| **Tổng cộng** | **119h** | |

Backend Completion được thực hiện trong Tuần 4 có Estimate 9h và đã hoàn thành. Ba task thuộc phạm vi này vẫn được giữ trong baseline Estimate Tuần 3; Actual Time thực hiện là 6h và không còn nằm trong khối lượng công việc cần lập lịch. Khối lượng này vẫn được giữ nguyên trong baseline Estimate 208h nhưng không tính vào khối lượng công việc còn lại.

#### 3.10.3. Phân bổ theo năng lực tuần

| Giai đoạn | Khối lượng Estimate | Năng lực tối đa dự kiến |
|---|---:|---:|
| Frontend Customer – Tuần 4 | 41h | Theo giới hạn 12h/tuần |
| Tuần 5 | 46h | Theo giới hạn 12h/tuần |
| Tuần 6 | 32h | Theo giới hạn 12h/tuần |
| **Tổng cộng** | **119h** | **Khoảng 10 tuần năng lực thực hiện** |

119h / 12h mỗi tuần tương đương khoảng 10 tuần năng lực thực hiện, không đồng nghĩa với 10 tuần lịch liên tục. Thời gian chờ reviewer, ngày nghỉ, dependency và các yếu tố phát sinh có thể kéo dài thời gian theo lịch. Ngày 04/01/2027 là ngày bắt đầu dự kiến; lịch thực tế chỉ được triển khai khi PR #24 được merge.

#### 3.10.4. Milestone theo kết quả

| Milestone | Điều kiện hoàn thành |
|---|---|
| M4-01 – Backend Completion | Đã hoàn thành; MO-06, Cancel Order, Edge Cases và Unit Test được xử lý; Maven Test Suite đạt |
| M4-02 – Frontend Foundation | PR #24 được merge; Frontend khởi chạy; routing, environment và API Layer hoạt động |
| M4-03 – Authentication | Login, Register, Authentication State và Protected Routes hoạt động |
| M4-04 – Product | Product List, Search/Filter và Product Detail tích hợp Backend |
| M4-05 – Cart và Checkout | Cart UI và Checkout UI hoạt động theo API hiện có |
| M4-06 – My Orders | Lịch sử, chi tiết và hủy đơn PENDING hoạt động |
| M4-07 – Hoàn thiện Frontend Customer | UI Quality, Responsive, kiểm thử tích hợp và các PR thuộc phạm vi được xử lý |

M4-01 được giữ ở trạng thái hoàn thành. Các milestone Frontend chỉ được triển khai sau khi đáp ứng điều kiện dependency và được đánh dấu hoàn thành khi đạt tiêu chí nghiệm thu tương ứng.

#### 3.10.5. Ảnh hưởng tới ngày kết thúc dự án

Tại thời điểm cập nhật, tổng Estimate còn lại của Frontend Customer Tuần 4, Tuần 5 và Tuần 6 là 119 giờ.

Với năng lực tối đa 12 giờ/tuần, khối lượng này tương đương khoảng 10 tuần năng lực thực hiện, chưa tính các khoảng thời gian chờ reviewer, chờ xác nhận dependency hoặc các yếu tố phát sinh ngoài kế hoạch.

Do đó:

- Theo D-15, ngày hoàn thành toàn bộ dự án hiện được dự báo là 02/04/2027. Đây là mốc dự kiến theo năng lực và dependency, không phải cam kết; cần tiếp tục theo dõi và cập nhật khi có tiến độ thực tế.
- Không duy trì mốc 31/12/2026 bằng cách tăng thời lượng làm việc vượt giới hạn đã thống nhất.
- Sau khi PR #24 được merge, cần xây dựng lịch Frontend chi tiết và rà soát khả năng đáp ứng mốc 02/04/2027. Nếu có thay đổi đáng kể về dependency hoặc tiến độ, cập nhật ngày hoàn thành dự kiến và ghi rõ nguyên nhân.
- D-15 là ngày hoàn thành dự kiến theo năng lực và dependency thực tế, không phải cam kết phải đạt bằng cách tăng thời lượng làm việc.
- Khi phát sinh thay đổi tiến độ, cập nhật dự báo D-15 và ghi nhận nguyên nhân; không tự ý giảm baseline Estimate 208 giờ để phù hợp với ngày mục tiêu.

#### 3.10.6. Nguyên tắc điều chỉnh lịch

- Nếu một công việc chưa hoàn thành đúng kế hoạch, cập nhật ngày hoàn thành dự kiến mới và ghi nhận nguyên nhân.
- Không bỏ qua Unit Test, kiểm thử tích hợp hoặc review chỉ để đạt ngày mục tiêu.
- Nếu phát hiện lỗi hoặc dependency ảnh hưởng đến giai đoạn tiếp theo, ưu tiên xử lý dependency trước khi tiếp tục tích hợp.
- Nếu phát sinh thêm thời gian sửa review, ghi nhận vào Actual Time và điều chỉnh lịch trong giới hạn 12 giờ/tuần.
- Mọi thay đổi làm tăng hoặc giảm baseline Estimate 208h phải được reviewer xác nhận trước khi cập nhật.
- Không đánh dấu hoàn thành milestone khi chưa đáp ứng tiêu chí nghiệm thu tương ứng.

---

## 4. Tiêu chí nghiệm thu

### 4.1. Frontend

- [ ] Frontend khởi chạy thành công.
- [ ] Routing hoạt động đúng.
- [ ] API Layer giao tiếp được với Backend.
- [ ] Login và Register hoạt động.
- [ ] JWT và Authentication State hoạt động đúng.
- [ ] Protected routes hoạt động đúng.
- [ ] Product List hiển thị dữ liệu từ API.
- [ ] Search/Filter/Sort/Pagination hoạt động.
- [ ] Product Detail hiển thị đúng dữ liệu.
- [ ] Add to Cart hoạt động.
- [ ] Cart UI hỗ trợ cập nhật và xóa CartItem.
- [ ] Checkout bị vô hiệu hóa khi Cart không hợp lệ.
- [ ] Checkout UI hiển thị thông tin giao hàng và Order Summary.
- [ ] My Orders hiển thị lịch sử và chi tiết đơn hàng.
- [ ] Hủy đơn PENDING hoạt động theo Backend API.
- [ ] Loading/Error/Empty State được xử lý.
- [ ] Responsive cơ bản được kiểm tra.
- [ ] Giao diện Customer được đối chiếu với các wireframe C-01 đến C-09 và M-01, M-02 trong quá trình triển khai và kiểm thử.

### 4.2. Backend chuyển tiếp

- [x] Cancel Order API hoàn thiện.
- [x] Edge Cases được xử lý.
- [x] Unit Test tổng hợp được bổ sung.
- [x] Các test hiện có không bị regression.
- [x] Maven Test Suite chạy thành công (187 tests, 0 failures, 0 errors).
### 4.3. Tích hợp

- [ ] Frontend sử dụng đúng API base URL.
- [ ] Request xác thực gửi đúng Bearer Token.
- [ ] Response và error từ Backend được xử lý nhất quán.
- [ ] Các luồng Customer chính được kiểm tra xuyên suốt.
- [ ] Không phát sinh lỗi nghiêm trọng chưa được ghi nhận.

#### 4.3.1. Manual Smoke Test Checklist

Trong quá trình tích hợp Frontend và kiểm tra nghiệm thu, thực hiện Manual Smoke Test đối với các luồng Customer chính:

- [ ] **Đăng ký và đăng nhập:** Customer có thể đăng ký tài khoản và đăng nhập thành công.
- [ ] **Authentication và Protected Routes:** Người chưa đăng nhập không thể truy cập các trang yêu cầu xác thực; Customer đã đăng nhập có thể truy cập các chức năng tương ứng.
- [ ] **Product List:** Danh sách sản phẩm được hiển thị; Search, Filter, Sort và Pagination hoạt động theo thiết kế.
- [ ] **Product Detail:** Hiển thị thông tin chi tiết sản phẩm và trạng thái còn hàng/hết hàng.
- [ ] **Add to Cart:** Customer có thể thêm sản phẩm hợp lệ vào Cart.
- [ ] **Cart:** Customer có thể xem Cart, cập nhật số lượng và xóa sản phẩm; sản phẩm không còn khả dụng được xử lý phù hợp.
- [ ] **Checkout:** Customer có thể thực hiện Checkout với Cart hợp lệ; không thể tiếp tục Checkout khi Cart có sản phẩm không hợp lệ.
- [ ] **My Orders:** Customer có thể xem danh sách đơn hàng và chi tiết đơn hàng của mình.
- [ ] **Cancel Order:** Customer có thể hủy đơn hàng ở trạng thái PENDING theo quy tắc nghiệp vụ.
- [ ] **UI States và Responsive:** Các trạng thái Loading, Error, Empty được xử lý; giao diện cơ bản sử dụng được trên Desktop và Mobile.

**Nguyên tắc ghi nhận kết quả:**

- Chỉ đánh dấu hoàn thành khi đã thực hiện kiểm tra và có kết quả tương ứng.
- Ghi nhận các trường hợp không đạt, lỗi phát hiện được và kết quả xử lý trong quá trình tích hợp/review.
- Checklist này phục vụ Smoke Test các luồng chính trong phạm vi Tuần 4; không thay thế bộ Test Case chi tiết và hoạt động Execute Testing đã được lên kế hoạch trong Tuần 5.

---

## 5. Git và Pull Request

### 5.1. Nguyên tắc

- Sử dụng branch riêng cho từng nhóm thay đổi phù hợp.
- Tuân thủ quy ước đặt tên branch: `feature/`, `fix/`, `docs/`, `refactor/`.
- Commit message mô tả rõ nội dung thay đổi.
- Không gộp các thay đổi độc lập chỉ để giảm số lượng commit.
- Không đưa file cấu hình chứa secret hoặc thông tin nhạy cảm vào Git.
- Kiểm tra `git status`, `git diff` và `git diff --check` trước khi commit.

### 5.2. Quy trình Pull Request

1. Tạo branch từ nhánh nền đã cập nhật.
2. Triển khai theo phạm vi công việc.
3. Chạy các kiểm tra tương ứng.
4. Kiểm tra diff và xử lý warning/error.
5. Tạo Pull Request với mô tả phạm vi, cách kiểm thử và kết quả.
6. Xử lý review feedback.
7. Chỉ merge khi các tiêu chí nghiệm thu được đáp ứng.

Tên branch, số PR và thứ tự merge sẽ được xác định theo trạng thái repository thực tế, không giả định trước.

### 5.3. Kế hoạch Branch và Pull Request Tuần 4

Các branch và PR dưới đây là cấu trúc dự kiến để tổ chức công việc. Việc tạo branch, mở PR và merge được thực hiện theo tiến độ thực tế, dependency và kết quả review.

| PR dự kiến | Branch dự kiến | Phạm vi | Estimate | Dependency / điều kiện merge | Ngày dự kiến merge |
|---|---|---|---:|---|---|
| Backend Completion (đã hoàn thành) | `feature/backend-completion` | MO-06, Cancel Order, Edge Cases và Unit Test tổng hợp | 9h | PR #23 đã merge tại commit `52dfa80`; MO-04 được hoàn thành bổ sung trong PR #25 tại commit `00f9a98`; Maven Test Suite: 187 tests, 0 failures, 0 errors | Đã hoàn thành |
| Frontend Foundation | `feature/frontend-foundation` | Frontend Setup, Routing, Environment và API Layer | 6h | Là nền tảng cho các PR Frontend tiếp theo | 08/01/2027 |
| Frontend Authentication | `feature/frontend-authentication` | Login, Register, Authentication State và Protected Routes | 8h | Phụ thuộc Frontend Foundation và Auth API | 14/01/2027 |
| Frontend Product | `feature/frontend-product` | Product List, Search/Filter, Product Detail | 10h | Phụ thuộc API Layer và Product API | 21/01/2027 |
| Frontend Cart | `feature/frontend-cart` | Cart UI | 4h | Phụ thuộc Frontend Product và Cart API | 25/01/2027 |
| Frontend Checkout | `feature/frontend-checkout` | Checkout UI | 4h | Phụ thuộc Cart và Checkout API hiện có | 27/01/2027 |
| Frontend My Orders | `feature/frontend-my-orders` | My Orders, Order Detail và Cancel Order UI | 4h | Phụ thuộc Authentication, Order API và Backend Cancel Order | 28/01/2027 |
| Frontend UI Quality | `feature/frontend-ui-quality` | Loading/Error/Empty State, Responsive và hoàn thiện UI | 5h | Phụ thuộc các màn hình Customer chính | 29/01/2027 |

**Nguyên tắc quản lý PR:**

1. Mỗi PR có phạm vi rõ ràng, mô tả thay đổi và tiêu chí kiểm thử.
2. Không gộp toàn bộ công việc Tuần 4 vào một PR lớn.
3. PR phụ thuộc phải được tích hợp trên cơ sở branch hoặc PR nền tảng đã sẵn sàng.
4. Trước khi merge, phải kiểm tra diff, xử lý review comments và chạy các kiểm thử phù hợp.
5. Không merge PR khi còn lỗi nghiêm trọng hoặc chưa đáp ứng tiêu chí nghiệm thu.
6. Nếu cần thay đổi cấu trúc branch hoặc gộp/tách PR, phải ghi nhận lý do và bảo đảm không làm mất khả năng truy vết công việc.

**Theo dõi milestone Git:**

- Branch được tạo từ `main` đã cập nhật.
- PR được mở khi phạm vi thay đổi đạt trạng thái có thể review.
- PR được merge sau khi hoàn thành review và kiểm thử.
- Ghi nhận commit merge, ngày merge và trạng thái nghiệm thu trong quá trình tổng kết Tuần 4.

Tên branch và số PR chính thức sẽ được xác định khi bắt đầu triển khai, không coi tên dự kiến trong bảng là branch hoặc PR đã tồn tại.

---

## 6. Theo dõi Estimate và Actual Time

### 6.1. Estimate

| Nhóm công việc | Estimate |
|---|---:|
| Backend Completion | 9h |
| Frontend Foundation | 6h |
| Authentication | 8h |
| Product | 10h |
| Cart và Checkout | 8h |
| My Orders | 4h |
| UI Quality và Responsive | 5h |
| **Tổng** | **50h** |

### 6.2. Actual Time

Actual Time được ghi nhận theo thời gian thực tế đã sử dụng và đối chiếu với bảng task-level trong `uoc-luong-dau-viec-tuan-2-6.md`.

Việc theo dõi phân biệt hai loại công việc:

- **Implementation:** thời gian thực hiện các task triển khai thuộc phạm vi Tuần 4. Actual Time được ghi nhận theo từng task trong bảng ước lượng tổng thể; bảng dưới đây tổng hợp theo nhóm công việc.
- **Review Fix:** thời gian xử lý các vấn đề phát sinh từ review PR. Actual Time được ghi nhận riêng theo từng review item, không cộng vào Actual Time triển khai và không tự động làm tăng Estimate.

#### 6.2.1. Implementation Actual Time

| Nhóm công việc | Estimate | Actual Time | Chênh lệch |
|---|---:|---:|---:|
| Backend Completion | 9h | 6h | -3h |
| Frontend Foundation | 6h | Chưa ghi nhận | Chưa xác định |
| Authentication | 8h | Chưa ghi nhận | Chưa xác định |
| Product | 10h | Chưa ghi nhận | Chưa xác định |
| Cart và Checkout | 8h | Chưa ghi nhận | Chưa xác định |
| My Orders | 4h | Chưa ghi nhận | Chưa xác định |
| UI Quality và Responsive | 5h | Chưa ghi nhận | Chưa xác định |
| **Tổng** | **50h** | **6h** | **-44h** |

Actual Time của từng nhóm được tổng hợp từ Actual Time của các task tương ứng trong bảng ước lượng tổng thể. Backend Completion ghi nhận 6h thực hiện trong Tuần 4, thuộc các task Baseline Estimate của Tuần 3; không tính trùng hoặc điều chỉnh tổng Baseline Estimate 208h. Không ghi nhận số liệu ước tính thay cho thời gian thực tế đã sử dụng.

#### 6.2.2. Review Fix Actual Time

| Review Item | Nguồn | Estimate | Actual Time | Ghi chú |
|---|---|---:|---:|---|
| MO-06 – Fix ForbiddenException | PR #21 – Customer Order | 0h | 1h | Theo dõi riêng; không điều chuyển Estimate từ tuần khác |
| MO-04 – Review Fix | PR #25 | 0h | 0.5h | Ghi nhận riêng theo review item |
| Review Fix | PR #23 | 0h | 0.5h | Ghi nhận riêng theo review item |
| Chỉnh sửa tài liệu sau review trước | PR #24 | 0h | 2h | Ghi nhận riêng; không cộng vào Implementation |
| **Tổng** | | **0h** | **4h** | |

Nếu phát sinh thêm review fix thuộc phạm vi Tuần 4, bổ sung từng review item vào bảng này và cập nhật bảng tổng hợp tương ứng.

#### 6.2.3. Tổng hợp Actual Time Tuần 4

| Chỉ tiêu | Estimate | Actual Time |
|---|---:|---:|
| Implementation | 50h | 6h |
| Review Fix | 0h | 4h |
| **Tổng** | **50h** | **10h** |

Nguyên tắc ghi nhận:

- Implementation Actual Time và Review Fix Actual Time phải được theo dõi riêng để tránh tính trùng.
- Tổng Actual Time Tuần 4 bằng Implementation Actual Time cộng Review Fix Actual Time.
- Estimate ban đầu được giữ nguyên để phục vụ đối chiếu; không ghi đè Estimate bằng Actual Time.
- Task chưa có dữ liệu thực tế tiếp tục ghi "Chưa ghi nhận". Nếu bổ sung bằng hồi tưởng, phải đánh dấu rõ là ước tính hồi tưởng.
- Không đánh dấu task hoàn thành chỉ dựa trên việc đã triển khai code; cần có kết quả kiểm tra tương ứng.
- Review fix có Estimate = 0 vẫn phải ghi nhận Actual Time khi thực hiện; không tự động chuyển Estimate hoặc sử dụng Buffer của tuần khác.

---

## 7. Review, quyết định và Change Log

### 7.1. Review trong tuần

Các nội dung cần review:

- Cấu trúc và cách tổ chức Frontend.
- API Layer và cách xử lý lỗi.
- Authentication State và JWT.
- Tính nhất quán giữa dữ liệu Backend và giao diện.
- Các luồng Product, Cart, Checkout và My Orders.
- Khả năng responsive.
- Chất lượng test và khả năng regression.

### 7.2. Nguyên tắc áp dụng và trạng thái quyết định

#### 7.2.1. Nguyên tắc áp dụng

- **Phạm vi Baseline Estimate Tuần 4:** Giữ nguyên tổng Estimate 50h, gồm 41h Frontend Customer và 9h Backend Completion chuyển tiếp từ Baseline Estimate Tuần 3. Đây là phân bổ khối lượng công việc theo kế hoạch, không phải cam kết hoàn thành trong một tuần.
- **Năng lực thực hiện:** Áp dụng giới hạn năng lực cam kết 12h/tuần theo các quyết định D-15 đến D-18. Không tiếp tục sử dụng giới hạn 40h/tuần của D-06 làm căn cứ lập lịch hiện hành. Không tự ý xóa task hoặc giảm Baseline Estimate để điều chỉnh theo năng lực tuần.
- **Backend Completion:** PR #23 đã merge tại commit `52dfa80`; MO-04 được hoàn thành bổ sung trong PR #25 tại commit `00f9a98`. Actual Time ghi nhận trong Tuần 4 là 6h cho các task thuộc Baseline Estimate Tuần 3; không tính trùng hoặc điều chỉnh tổng Baseline Estimate 208h.
- **Phạm vi Frontend:** Chỉ triển khai Customer UI trong phạm vi hiện tại. Admin UI tiếp tục theo kế hoạch Tuần 5.
- **Điều kiện bắt đầu Frontend:** Chỉ bắt đầu sau khi PR #24 được merge. Ngày 04/01/2027 là thời điểm dự kiến, không phải cam kết bắt đầu nếu dependency chưa được đáp ứng.
- **Lựa chọn kỹ thuật Frontend:** Áp dụng các lựa chọn MVP đã được chốt tại §3.8 theo D-16, D-17 và D-18 ngày 30/12/2026.
- **Phạm vi thanh toán:** Checkout chỉ bao gồm thông tin giao hàng và Order Summary. Không bổ sung Payment Gateway hoặc lựa chọn phương thức thanh toán.
- **Phụ thuộc API:** Frontend tích hợp dựa trên API Specification và Backend API hiện có. Nếu phát hiện API chưa đáp ứng yêu cầu, cần ghi nhận thành vấn đề hoặc thay đổi phạm vi riêng, không tự ý thay đổi hợp đồng API.
- **Theo dõi review fix:** Các mục review fix phải được truy vết theo mã review, nguồn, phạm vi và Actual Time. Review Fix được theo dõi riêng với Implementation; không tự ý cộng Estimate hoặc điều chuyển Estimate giữa các tuần.

#### 7.2.2. Trạng thái quyết định và dependency

- **Năng lực 12h/tuần:** Đã thống nhất và áp dụng theo các quyết định D-15 đến D-18. Đây là căn cứ lập lịch hiện hành thay cho giả định năng lực 40h/tuần trước đây.
- **Lựa chọn kỹ thuật Frontend MVP:** Đã thống nhất các lựa chọn tại §3.8, gồm React + Vite + JavaScript, React Router, Axios, Context API + Hooks, Tailwind CSS và JWT lưu trong `sessionStorage` cho MVP. Cấu trúc thư mục và `.env` là chi tiết triển khai đề xuất, có thể điều chỉnh khi thực hiện.

**Các quyết định đã chốt ngày 30/12/2026:**

| Mã | Nội dung quyết định |
|---|---|
| D-15 | Giới hạn năng lực tối đa 12h/tuần; dự kiến bắt đầu Frontend ngày 04/01/2027; forecast hoàn thành dự án ngày 02/04/2027. Nếu Frontend Customer chậm hơn checkpoint cuối tháng 01/2027 trên một tuần, rà soát lại lịch; chỉ điều chỉnh ngày, không tự ý cắt phạm vi hoặc giảm Estimate. |
| D-16 | Sử dụng React + Vite + JavaScript, React Router, Axios, React Context API + Hooks; Axios interceptor đính kèm Bearer token và xử lý HTTP 401 bằng cách xóa token, đưa trạng thái về Guest theo JW-03. Cấu hình `VITE_API_BASE_URL` trong `frontend/.env` và cung cấp `.env.example`. |
| D-17 | Chọn Tailwind CSS, không sử dụng Bootstrap. Cập nhật Requirement Specification §13, TD-02 thành “Đã chốt — Tailwind CSS (D-17)”. |
| D-18 | Lưu JWT trong `sessionStorage` cho MVP; không triển khai HttpOnly Cookie và không yêu cầu thay đổi Backend. README Frontend phải ghi rõ đăng nhập theo từng tab, đóng tab hoặc mở tab mới cần đăng nhập lại; token có thể đọc bởi JavaScript, không sử dụng `dangerouslySetInnerHTML` và không lưu dữ liệu nhạy cảm khác. |

- **KH-03:** Đã được reviewer chốt ngày 30/12/2026 theo các quyết định D-15 đến D-18. Không còn là dependency đang chờ xác nhận.
- **PR #24:** Phải được merge trước khi bắt đầu Frontend. Không mặc định PR đã merge nếu chưa có xác nhận.
- **Lịch triển khai:** Dự kiến bắt đầu từ 04/01/2027 sau khi PR #24 được merge. Mốc hoàn thành dự kiến 02/04/2027 là forecast, không phải cam kết tiến độ; cần đánh giá lại theo thời điểm merge PR #24 và tiến độ triển khai thực tế.
- **Theo dõi và điều chỉnh:** Khi dependency thay đổi hoặc lịch thực tế khác forecast, cập nhật kế hoạch và ghi nhận quyết định tương ứng. Không tự đặt mã quyết định cho nội dung chưa được reviewer chấp thuận.
### 7.3. Change Log

| Ngày        | Nội dung thay đổi | Lý do |
|-------------|---|---|
| 2026-12-23  | KH-02: Tách nguyên tắc áp dụng và đề xuất cần reviewer chốt; loại bỏ việc dùng mã D cho các đề xuất chưa được duyệt | Tránh ghi nhận đề xuất thành quyết định chính thức khi chưa có xác nhận của reviewer |
| 2026-12-23  | KH-05: Bổ sung bảng truy vết MO-04, MO-05, MO-06, MO-07, TK-05 và CA-05; phân biệt Estimate của nhóm công việc với Actual Time của từng mục review | Làm rõ phạm vi công việc chuyển tiếp từ review Tuần 3 và tránh tính trùng Estimate |
| 2026-12-23  | KH-11: Loại bỏ D-20; MO-06 được xác định là review fix liên quan PR #21 – Customer Order, Estimate 0h và Actual Time ghi riêng tại dòng Sửa theo review Tuần 4 | Không điều chuyển Estimate từ Buffer Tuần 6 và giữ nguyên Buffer 5h |
| 2026-12-23  | KH-06: Bổ sung khung thời gian triển khai Tuần 4 từ 24/12 đến 31/12/2026, lịch thực hiện dự kiến, milestone theo kết quả và cấu trúc branch/PR | Làm rõ kế hoạch theo dõi tiến độ, dependency và điều kiện hoàn thành; giữ nguyên tổng Estimate 50h và yêu cầu ghi nhận Actual Time theo thực tế |
| 2026-12-23  | KH-08: Bổ sung Manual Smoke Test Checklist tại §4.3.1, bao phủ các luồng Customer chính và nguyên tắc ghi nhận kết quả kiểm tra | Cụ thể hóa tiêu chí kiểm tra tích hợp, không tăng Estimate Tuần 4 và không thay thế Test Case chi tiết của Tuần 5 |
| 2026-12-31  | KH-17: Đồng bộ kế hoạch Tuần 4 với Actual Time, trạng thái Backend Completion, năng lực 12h/tuần theo D-15 đến D-18 và điều kiện dependency Frontend; cập nhật forecast hoàn thành dự án | Phản ánh đúng tiến độ thực tế: Implementation 6h, Review Fix 4h, tổng Actual Time Tuần 4 là 10h; giữ nguyên Baseline Estimate 208h và chỉ bắt đầu Frontend sau khi PR #24 được merge. KH-03 đã được chốt theo D-15 đến D-18 ngày 30/12/2026 |
| 2026-12-31  | KH-19 → KH-21: Cập nhật quyết định Frontend theo D-15 đến D-18; bổ sung ngày dự kiến merge cho 7 PR Frontend và checkpoint D-15; sửa evidence Backend Completion theo merge commit PR #23 và PR #25 | KH-19: xác nhận KH-03 đã được chốt ngày 30/12/2026, loại bỏ điều kiện chờ xác nhận và chỉ giữ điều kiện PR #24 được merge trước khi bắt đầu Frontend. KH-20: bổ sung lịch merge dự kiến cho 7 PR Frontend, tổng 41h và mốc kiểm tra tiến độ theo D-15. KH-21: xác định PR #23 hoàn thành tại merge commit `52dfa80` ngày 28/12/2026; MO-04 hoàn thành trong PR #25 tại commit `00f9a98` ngày 30/12/2026. Giữ nguyên Baseline Estimate 208h. |
---

**Trạng thái và kết quả ghi nhận đến 31/12/2026:** Backend Completion đã được merge trong PR #23 tại commit `52dfa80`; MO-04 được hoàn thành bổ sung trong PR #25 tại commit `00f9a98`. Maven Test Suite ghi nhận 187 tests, 0 failures và 0 errors. Actual Time Tuần 4 gồm 6h Implementation cho Backend Completion và 4h Review Fix, tổng cộng 10h. Frontend Customer (41h Baseline Estimate) chưa bắt đầu và chỉ được triển khai sau khi PR #24 được merge. KH-03 đã được reviewer chốt ngày 30/12/2026 theo D-15 đến D-18. Thời điểm bắt đầu dự kiến là 04/01/2027; forecast hoàn thành dự án 02/04/2027 cần được đánh giá lại theo tiến độ thực tế. Baseline Estimate toàn dự án giữ nguyên 208h.
