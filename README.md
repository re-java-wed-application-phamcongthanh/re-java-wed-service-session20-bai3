# Hệ thống Quản lý Kho (Inventory System) - Module Bảo Mật & Thống Kê Báo Cáo

Dự án này là module bảo mật xác thực Stateless và thống kê lịch sử mua hàng cá nhân cho hệ thống quản lý kho (Inventory System), sử dụng Spring Boot, Spring Security, Spring Data JPA, và JWT.

---

## BÁO CÁO TÍCH HỢP BẢO MẬT & THỐNG KÊ

### 1. Phân biệt Access Token và Refresh Token

| Tiêu chí | Access Token | Refresh Token |
| :--- | :--- | :--- |
| **Mục đích** | Được gửi kèm theo mỗi request HTTP (trong header `Authorization: Bearer <token>`) để xác thực và truy cập vào các API nghiệp vụ của hệ thống kho. | Dùng duy nhất tại endpoint `/api/inventory/auth/refresh` để xin cấp lại một Access Token mới khi Access Token cũ đã hết hạn. |
| **Vòng đời (Lifecycle)** | Thời gian sống ngắn (ví dụ: 10 phút) nhằm giảm thiểu rủi ro bảo mật nếu token bị đánh cắp. | Thời gian sống trung bình (ví dụ: 3 ngày) giúp duy trì phiên làm việc liền mạch cho người dùng mà không cần nhập lại mật khẩu. |
| **Lưu trữ phía Client** | Nên lưu trong **Memory** (biến cục bộ của Javascript/React/Vue/Angular) để tránh bị tấn công XSS truy cập trực tiếp. | Nên lưu trong **HTTP-Only Cookie** với thuộc tính `Secure` và `SameSite=Strict`. Điều này ngăn chặn Javascript phía Client truy cập trực tiếp vào token. |

---

### 2. Rủi ro lộ Token & Phương án phòng ngự bằng thiết kế Database (`UserToken`)

#### Rủi ro khi bị lộ Token:
- **Nếu lộ Access Token**: Kẻ tấn công có thể giả mạo danh tính của người dùng để xem lịch sử mua hàng, đặt hàng trái phép. Tuy nhiên thời hạn tấn công bị giới hạn trong 10 phút.
- **Nếu lộ Refresh Token**: Kẻ tấn công có thể liên tục tạo Access Token mới để chiếm quyền kiểm soát tài khoản trong thời gian dài (lên tới 3 ngày).

#### Cơ chế phòng ngự với cờ `is_revoked` và `is_expired` trong `UserToken`:
Hệ thống sử dụng bảng `user_tokens` lưu trữ trạng thái token được phát hành.
1. **Kiểm soát chủ động (Logout/Đăng xuất)**: Khi người dùng thao tác đăng xuất, hệ thống lập tức sử dụng Java Stream API quét toàn bộ các phiên làm việc đang hoạt động của người dùng đó trong database, cập nhật cờ `is_revoked = true` và `is_expired = true`.
2. **Cơ chế chặn lọc kép (Double-check Filter)**: Tại `JwtTokenFilter`, ngoài việc kiểm tra tính toàn vẹn của chuỗi JWT (chữ ký HS256 và hạn dùng trên claim), hệ thống thực hiện truy vấn cơ sở dữ liệu bắt buộc:
   - Nếu Access Token tương ứng thuộc về một `UserToken` có cờ `is_revoked = true` hoặc `is_expired = true` trong database, hệ thống sẽ lập tức từ chối và trả về lỗi **401 Unauthorized**.
   - Do đó, ngay sau khi đăng xuất, Access Token cũ lập tức bị vô hiệu hóa hoàn toàn trên hệ thống. Kẻ tấn công không thể sử dụng access token cũ để truy cập.

---

### 3. Thống kê lịch sử mua hàng cá nhân bằng Java Stream API

Tại API `GET /api/inventory/orders/my-summary`, dữ liệu báo cáo thống kê sẽ được tổng hợp hoàn toàn trên Memory từ danh sách thô thông qua Java Stream API (Nghiêm cấm sử dụng mảng (array) và các vòng lặp truyền thống (`for`, `while`) ở tầng Service):

#### Logic thống kê chi tiết:
1. **Lọc đơn hàng thành công**: Sử dụng `.filter()` để chỉ giữ lại các đơn hàng có trạng thái `COMPLETED`.
2. **Tính tổng chi tiêu (Total Spent)**: Dùng `.flatMap()` để lấy ra tất cả `OrderItem` từ các đơn hàng thành công, sau đó sử dụng `.mapToDouble(item -> item.getQuantity() * item.getUnitPrice()).sum()`.
3. **Chiết xuất sản phẩm đã mua (Purchased Items)**: Dùng `.flatMap()` để lấy ra các `Product` từ các đơn hàng thành công, dùng `.map()` lấy tên sản phẩm, và sử dụng `.distinct()` để loại bỏ tên sản phẩm bị trùng lặp, sau đó `.collect(Collectors.toList())`.

#### Logic code trong tầng Service:
```java
// Tính tổng chi tiêu
double totalSpent = rawOrders.stream()
        .filter(order -> order.getStatus() == OrderStatus.COMPLETED)
        .flatMap(order -> order.getOrderItems().stream())
        .mapToDouble(item -> item.getQuantity() * item.getUnitPrice())
        .sum();

// Lọc sản phẩm không trùng lặp
List<String> purchasedItems = rawOrders.stream()
        .filter(order -> order.getStatus() == OrderStatus.COMPLETED)
        .flatMap(order -> order.getOrderItems().stream())
        .map(item -> item.getProduct().getName())
        .distinct()
        .collect(Collectors.toList());
```
Phương án này giúp tận dụng tối đa sức mạnh xử lý song song và tối ưu bộ nhớ của Java Stream API, giữ cho mã nguồn trong sáng và dễ bảo trì.
