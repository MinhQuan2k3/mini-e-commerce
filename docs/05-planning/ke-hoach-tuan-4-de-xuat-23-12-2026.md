# KẾ HOẠCH TUẦN 4 – FRONTEND VÀ HOÀN THIỆN BACKEND NGHIỆP VỤ CHÍNH

**Thời gian dự kiến:** 24/12/2026 – 31/12/2026
**Tổng khối lượng ước lượng:** 50 giờ
**Phạm vi:** Frontend Customer và hoàn thiện các công việc Backend được chuyển tiếp từ Tuần 3.

---

## 1. Tổng quan

### 1.1. Mục tiêu

Tuần 4 tập trung triển khai giao diện Frontend cho hệ thống Mini E-commerce, tích hợp với các API Backend đã hoàn thành, đồng thời xử lý các công việc Backend còn lại được chuyển tiếp từ Tuần 3.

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

### 2.4. Product

- Hiển thị danh sách sản phẩm.
- Hỗ trợ tìm kiếm, lọc, sắp xếp và phân trang theo API.
- Hiển thị chi tiết sản phẩm.
- Cho phép thêm sản phẩm vào Cart.
- Thể hiện trạng thái sản phẩm không khả dụng hoặc hết hàng.

### 2.5. Cart và Checkout

- Hiển thị Cart của Customer hiện tại.
- Hỗ trợ cập nhật số lượng và xóa CartItem.
- Hiển thị trạng thái khả dụng của từng sản phẩm.
- Không cho phép Checkout khi Cart không hợp lệ.
- Xây dựng Checkout UI với thông tin giao hàng và Order Summary.
- Không bổ sung lựa chọn phương thức thanh toán hoặc tích hợp Payment Gateway.

### 2.6. My Orders

- Hiển thị lịch sử đơn hàng.
- Xem chi tiết đơn hàng.
- Hiển thị trạng thái đơn hàng.
- Cho phép Customer hủy đơn khi đơn hàng còn PENDING.
- Các thao tác phải tuân thủ quy tắc nghiệp vụ từ Backend API.

### 2.7. Loading, Error và Responsive

- Có trạng thái Loading khi chờ API.
- Có thông báo Error khi request thất bại.
- Có Empty State khi không có dữ liệu.
- Hiển thị thông báo phù hợp với kết quả thao tác.
- Bảo đảm các trang Customer sử dụng được trên màn hình desktop và mobile ở mức responsive cơ bản.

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

### 3.8. Quan hệ phụ thuộc và thứ tự triển khai

Các dependency chính:

- Frontend Foundation là nền tảng cho các giai đoạn Frontend tiếp theo.
- Authentication phụ thuộc vào Frontend Foundation và Auth API.
- Khi KH-03 chưa được reviewer chốt, chỉ triển khai các công việc Authentication không phụ thuộc vào những lựa chọn kỹ thuật đang chờ quyết định.
- Phần triển khai cơ chế lưu và tích hợp JWT phải chờ quyết định về Authentication/JWT; phần Frontend Foundation và giao diện phụ thuộc UI framework phải chờ quyết định về UI framework. Không tự chọn giải pháp thay thế khi chưa được reviewer chấp thuận.
- Product phụ thuộc vào API Layer và Product API; thao tác Add to Cart sử dụng Cart API.
- Cart và Checkout phụ thuộc vào Product và Cart API.
- My Orders phụ thuộc vào Authentication, Order API và Backend Cancel Order.
- UI Quality và Responsive áp dụng xuyên suốt quá trình xây dựng giao diện; Giai đoạn 7 tập trung rà soát và hoàn thiện tổng thể.
- Backend Completion có thể triển khai song song với Frontend Foundation. Phần Cancel Order cần hoàn thành trước khi kiểm thử tích hợp luồng hủy đơn trong My Orders.

Thứ tự trên là định hướng phối hợp công việc, không phải lịch phân bổ giờ theo ngày. Lịch thực hiện và milestone cần được cập nhật theo tiến độ thực tế và khả năng đáp ứng dependency.

### 3.9. Lịch thực hiện và Cột mốc Tuần 4

**Khung thời gian mục tiêu:** 24/12/2026 – 31/12/2026.

**Mục tiêu:** Hoàn thành phạm vi Backend Completion và Customer Frontend trong năm 2026, với tổng Estimate 50h.

**Nguyên tắc lập lịch:**

- Thời gian dự kiến dành cho dự án trong ngày 24/12–30/12: khoảng 6h/ngày, tương đương 42h.
- Ngày 31/12 dự kiến thực hiện 8h để hoàn thành phạm vi còn lại.
- Tổng thời lượng theo lịch triển khai dự kiến là 50h, tương ứng với tổng Estimate Tuần 4.
- Ngày 31/12 có thời lượng cao hơn mức 6h/ngày thông thường; đây là phương án tăng cường riêng cho mục tiêu hoàn thành Tuần 4 trong năm 2026.
- Lịch dưới đây là kế hoạch mục tiêu, không phải cam kết bắt buộc phải hoàn thành đúng từng ngày.
- Actual Time phải được ghi nhận theo thời gian thực tế, không điều chỉnh để khớp lịch dự kiến.

#### 3.9.1. Lịch triển khai dự kiến

| Ngày | Công việc trọng tâm | Estimate dự kiến phân bổ |
|---|---|---:|
| 24/12 | Backend Completion: Cancel Order; bắt đầu Frontend Foundation | 6h |
| 25/12 | Hoàn thành Backend Completion; tiếp tục Frontend Foundation | 6h |
| 26/12 | Hoàn thiện Frontend Foundation; bắt đầu Authentication | 6h |
| 27/12 | Hoàn thiện Authentication; bắt đầu Product | 6h |
| 28/12 | Product | 6h |
| 29/12 | Hoàn thiện Product; bắt đầu Cart và Checkout | 6h |
| 30/12 | Hoàn thiện Cart và Checkout; bắt đầu My Orders | 6h |
| 31/12 | Hoàn thiện My Orders; UI Quality, Responsive và kiểm thử tích hợp | 8h |
| **Tổng** | | **50h** |

Lưu ý: Phân bổ theo ngày là dự kiến để tổ chức công việc. Nếu dependency hoặc kết quả kiểm thử yêu cầu thay đổi thứ tự, có thể điều chỉnh lịch nhưng phải bảo toàn phạm vi và Estimate đã thống nhất.

#### 3.9.2. Milestone theo kết quả

| Milestone | Thời hạn mục tiêu | Điều kiện hoàn thành |
|---|---|---|
| M4-01 – Backend Completion | 25/12/2026 | MO-06 được xử lý; Cancel Order, Edge Cases và Unit Test hoàn thành; Maven Test Suite đạt |
| M4-02 – Frontend Foundation | 26/12/2026 | Frontend khởi chạy; routing, environment và API Layer hoạt động |
| M4-03 – Authentication | 27/12/2026 | Login, Register, Authentication State và Protected Routes hoạt động |
| M4-04 – Product | 29/12/2026 | Product List, Search/Filter và Product Detail tích hợp Backend |
| M4-05 – Cart và Checkout | 30/12/2026 | Cart UI và Checkout UI hoạt động theo API hiện có |
| M4-06 – My Orders | 31/12/2026 | Lịch sử, chi tiết và hủy đơn PENDING hoạt động |
| M4-07 – Hoàn thiện Tuần 4 | 31/12/2026 | UI Quality, Responsive, kiểm thử tích hợp và các PR thuộc phạm vi được xử lý |

Milestone chỉ được đánh dấu hoàn thành khi đáp ứng điều kiện nghiệm thu tương ứng. Việc tạo PR hoặc gửi yêu cầu review chưa được xem là hoàn thành milestone.

#### 3.9.3. Nguyên tắc điều chỉnh lịch

- Nếu một công việc chưa hoàn thành đúng ngày dự kiến, cập nhật ngày hoàn thành dự kiến mới và ghi nhận nguyên nhân.
- Không bỏ qua Unit Test, kiểm thử tích hợp hoặc review chỉ để đạt ngày mục tiêu.
- Nếu phát hiện lỗi hoặc dependency ảnh hưởng đến giai đoạn tiếp theo, ưu tiên xử lý dependency trước khi tiếp tục tích hợp.
- Nếu không thể hoàn thành toàn bộ phạm vi trong năm 2026, ghi nhận phần đã hoàn thành, phần còn lại và lịch tiếp tục thực hiện; không đánh dấu hoàn thành khi chưa đạt tiêu chí nghiệm thu.
- Mọi thay đổi làm tăng hoặc giảm baseline 50h phải được reviewer xác nhận trước khi cập nhật Estimate.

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

### 4.2. Backend chuyển tiếp

- [ ] Cancel Order API hoàn thiện.
- [ ] Edge Cases được xử lý.
- [ ] Unit Test tổng hợp được bổ sung.
- [ ] Các test hiện có không bị regression.
- [ ] Maven Test Suite chạy thành công.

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

| PR dự kiến | Branch dự kiến | Phạm vi | Dependency / điều kiện merge |
|---|---|---|---|
| Backend Completion | `feature/backend-cancel-order` | MO-06, Cancel Order, Edge Cases và Unit Test tổng hợp | Dựa trên Backend hiện tại; phải đạt Maven Test Suite |
| Frontend Foundation | `feature/frontend-foundation` | Frontend Setup, Routing, Environment và API Layer | Là nền tảng cho các PR Frontend tiếp theo |
| Frontend Authentication | `feature/frontend-authentication` | Login, Register, Authentication State và Protected Routes | Phụ thuộc Frontend Foundation và Auth API |
| Frontend Product | `feature/frontend-product` | Product List, Search/Filter, Product Detail | Phụ thuộc API Layer và Product API |
| Frontend Cart và Checkout | `feature/frontend-cart-checkout` | Cart UI và Checkout UI | Phụ thuộc Product và Cart API |
| Frontend My Orders | `feature/frontend-my-orders` | My Orders, Order Detail và Cancel Order UI | Phụ thuộc Authentication, Order API và Backend Cancel Order |
| Frontend UI Quality | `feature/frontend-ui-quality` | Loading/Error/Empty State, Responsive và hoàn thiện UI | Phụ thuộc các màn hình Customer chính |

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
| Backend Completion | 9h | Chưa ghi nhận | Chưa xác định |
| Frontend Foundation | 6h | Chưa ghi nhận | Chưa xác định |
| Authentication | 8h | Chưa ghi nhận | Chưa xác định |
| Product | 10h | Chưa ghi nhận | Chưa xác định |
| Cart và Checkout | 8h | Chưa ghi nhận | Chưa xác định |
| My Orders | 4h | Chưa ghi nhận | Chưa xác định |
| UI Quality và Responsive | 5h | Chưa ghi nhận | Chưa xác định |
| **Tổng** | **50h** | **Chưa ghi nhận** | **Chưa xác định** |

Actual Time của từng nhóm được tổng hợp từ Actual Time của các task tương ứng trong bảng ước lượng tổng thể. Không ghi nhận số liệu ước tính thay cho thời gian thực tế đã sử dụng.

#### 6.2.2. Review Fix Actual Time

| Review Item | Nguồn | Estimate | Actual Time | Ghi chú |
|---|---|---:|---:|---|
| MO-06 – Fix ForbiddenException | PR #21 – Customer Order | 0h | Chưa ghi nhận | Theo dõi riêng; không điều chuyển Estimate từ tuần khác |
| **Tổng** | | **0h** | **Chưa ghi nhận** | |

Nếu phát sinh thêm review fix thuộc phạm vi Tuần 4, bổ sung từng review item vào bảng này và cập nhật bảng tổng hợp tương ứng.

#### 6.2.3. Tổng hợp Actual Time Tuần 4

| Chỉ tiêu | Estimate | Actual Time |
|---|---:|---:|
| Implementation | 50h | Chưa ghi nhận |
| Review Fix | 0h | Chưa ghi nhận |
| **Tổng** | **50h** | **Chưa ghi nhận** |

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

### 7.2. Nguyên tắc áp dụng và đề xuất cần reviewer chốt

#### 7.2.1. Nguyên tắc áp dụng

- **Phạm vi Tuần 4:** Bao gồm toàn bộ công việc có `Tuần thực hiện = 4` trong file ước lượng, gồm 41h Frontend và 9h Backend chuyển tiếp, tổng cộng 50h.
- **Khối lượng công việc:** Tổng Estimate 50h vượt mức tối đa 40h/tuần trong nguyên tắc D-06. Giữ nguyên Estimate và phạm vi công việc hiện tại; theo dõi Actual Time và ghi nhận ảnh hưởng khi tổng kết tuần. Không tự ý xóa hoặc chuyển task để làm giảm tổng giờ.
- **Phạm vi Frontend:** Tuần 4 tập trung vào Customer UI. Admin UI tiếp tục theo kế hoạch Tuần 5.
- **Phạm vi thanh toán:** Checkout chỉ bao gồm thông tin giao hàng và Order Summary. Không bổ sung Payment Gateway hoặc lựa chọn phương thức thanh toán.
- **Phụ thuộc API:** Frontend tích hợp dựa trên API Specification và Backend API hiện có. Nếu phát hiện API chưa đáp ứng yêu cầu, cần ghi nhận thành vấn đề hoặc thay đổi phạm vi riêng, không tự ý thay đổi hợp đồng API.
- **Theo dõi review fix:** Các mục chuyển từ review Tuần 3 phải được truy vết theo mã review, nguồn, phạm vi và Actual Time. Không tự ý cộng thêm Estimate hoặc điều chuyển Estimate giữa các tuần khi chưa được reviewer chốt.

#### 7.2.2. Đề xuất cần reviewer chốt

Các nội dung dưới đây là đề xuất, chưa được xem là quyết định chính thức:

- **ĐX-1 – Lịch thực hiện Tuần 4:** Đề xuất áp dụng lịch triển khai từ 24/12/2026 đến 31/12/2026, bao gồm phân bổ thời gian và các milestone tại §3.9. Đây là lịch do người thực hiện chủ động cập nhật để hướng tới mục tiêu hoàn thành trong năm 2026. Trạng thái: chờ reviewer xem xét và chấp thuận.
- **ĐX-2 – Thiết kế kỹ thuật Frontend:** Đề xuất reviewer chốt các lựa chọn kỹ thuật còn phụ thuộc, bao gồm cơ chế Authentication/JWT và UI framework theo TD-02. Trạng thái: chờ reviewer xem xét và chấp thuận.

Sau khi reviewer chấp thuận, các quyết định chính thức sẽ được ghi nhận bằng mã D tương ứng. Không tự đặt trước mã quyết định cho các đề xuất chưa được chấp thuận.

### 7.3. Change Log

| Ngày        | Nội dung thay đổi | Lý do |
|-------------|---|---|
| 2026-12-23  | KH-02: Tách nguyên tắc áp dụng và đề xuất cần reviewer chốt; loại bỏ việc dùng mã D cho các đề xuất chưa được duyệt | Tránh ghi nhận đề xuất thành quyết định chính thức khi chưa có xác nhận của reviewer |
| 2026-12-23  | KH-05: Bổ sung bảng truy vết MO-04, MO-05, MO-06, MO-07, TK-05 và CA-05; phân biệt Estimate của nhóm công việc với Actual Time của từng mục review | Làm rõ phạm vi công việc chuyển tiếp từ review Tuần 3 và tránh tính trùng Estimate |
| 2026-12-23  | KH-11: Loại bỏ D-20; MO-06 được xác định là review fix liên quan PR #21 – Customer Order, Estimate 0h và Actual Time ghi riêng tại dòng Sửa theo review Tuần 4 | Không điều chuyển Estimate từ Buffer Tuần 6 và giữ nguyên Buffer 5h |
| 2026-12-23  | KH-06: Bổ sung khung thời gian triển khai Tuần 4 từ 24/12 đến 31/12/2026, lịch thực hiện dự kiến, milestone theo kết quả và cấu trúc branch/PR | Làm rõ kế hoạch theo dõi tiến độ, dependency và điều kiện hoàn thành; giữ nguyên tổng Estimate 50h và yêu cầu ghi nhận Actual Time theo thực tế |
| 2026-12-23  | KH-08: Bổ sung Manual Smoke Test Checklist tại §4.3.1, bao phủ các luồng Customer chính và nguyên tắc ghi nhận kết quả kiểm tra | Cụ thể hóa tiêu chí kiểm tra tích hợp, không tăng Estimate Tuần 4 và không thay thế Test Case chi tiết của Tuần 5
---

**Kết quả kỳ vọng cuối Tuần 4:** Hoàn thành các chức năng Customer Frontend theo estimate, hoàn thiện ba nhóm công việc Backend chuyển tiếp, tích hợp được các luồng nghiệp vụ chính giữa Frontend và Backend, đồng thời có kết quả kiểm thử và ghi nhận Actual Time đầy đủ.
