# Phân tích SS12, SS13 và bài SS14_3

## Kiến thức đã học
- SS12: làm quen Spring MVC, Controller nhận request, Model truyền dữ liệu sang Thymeleaf, DTO kết hợp Validation để kiểm tra form, Service xử lý nghiệp vụ, Repository lưu dữ liệu tạm trong bộ nhớ.
- SS13: chuyển sang Hibernate ORM, ánh xạ Entity với bảng CSDL, cấu hình `SessionFactory`, dùng Repository thao tác qua `Session`, quản lý Transaction bằng `@Transactional`, xử lý quan hệ Entity và lỗi Lazy Loading bằng `JOIN FETCH`.

## Cấu trúc dự án hiện tại
- Mỗi session là một project Spring Boot/Gradle riêng.
- Luồng chính thường là: `Controller -> Service/Repository -> Model(Entity) -> View(Thymeleaf)`.
- SS14_3 được triển khai theo hướng giống SS13: dùng Hibernate thuần với `SessionFactory`, tách `model`, `repository`, `service`, `controller`, `templates`.

## Phân tích bài toán SS14_3
- Input: khách hàng gửi yêu cầu mua sản phẩm iPhone 15 với số lượng cần mua, mặc định demo là 1 chiếc.
- Output thành công: tạo đơn hàng và trừ tồn kho ngay trong cùng Transaction.
- Output thất bại: nếu hết hàng trả thông báo “Hết hàng”; nếu tranh chấp khóa hoặc lỗi đồng thời trả “Hệ thống đang bận, vui lòng thử lại sau”.

## Giải pháp chống bán lố
- Dùng Pessimistic Write Lock (`LockMode.PESSIMISTIC_WRITE`) khi đọc dòng sản phẩm trong Transaction.
- Khi một Transaction đang xử lý mua hàng, Transaction khác phải chờ hoặc timeout, không thể cùng đọc tồn kho cũ để trừ tiếp.
- Cấu hình timeout khóa ngắn để tránh treo lâu khi nhiều người mua cùng lúc.

## Quy trình xử lý
1. Bắt đầu Transaction tại Service.
2. Lấy sản phẩm iPhone 15 kèm khóa ghi.
3. Kiểm tra tồn kho có đủ số lượng không.
4. Nếu không đủ thì rollback nghiệp vụ và trả “Hết hàng”.
5. Nếu đủ thì trừ tồn kho, tạo Order, lưu Order.
6. Commit Transaction; nếu gặp lỗi khóa thì bắt exception và trả thông báo thân thiện.
