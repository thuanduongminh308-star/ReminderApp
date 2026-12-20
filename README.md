# Reminder App

Ứng dụng quản lý công việc và nhắc lịch cá nhân cho bài tập cuối kỳ học phần **Lập trình hướng đối tượng (Java)**.

## Tác giả
- Dương Minh Thuần

## Công nghệ sử dụng
- **Ngôn ngữ:** Java
- **Giao diện (GUI):** JavaFX
- **Cơ sở dữ liệu:** SQLite (kết nối qua JDBC)

## Chức năng chính
- **Thêm / Sửa / Xóa (CRUD):** Quản lý công việc gồm tiêu đề, mô tả, ngày/giờ đến hạn, thời gian nhắc trước (`0`, `5`, `10`, `15`, `30`, `60` phút), mức độ ưu tiên (`Low`, `Medium`, `High`) và trạng thái (`pending` / `completed`).
- **Đánh dấu hoàn thành nhanh:** Nút `Mark Done` đảo trực tiếp trạng thái công việc đang chọn.
- **Tìm kiếm & làm mới:** Lọc công việc theo tiêu đề hoặc mô tả; nút `Refresh` tải lại toàn bộ danh sách từ cơ sở dữ liệu.
- **Nhắc việc tự động:** Kiểm tra định kỳ mỗi 5 giây bằng `Timeline`, hiện hộp thoại thông báo khi đến giờ nhắc (hỗ trợ nút `Dismiss` và nhắc lại sau 5 phút nếu chưa tắt).
- **Thống kê bằng biểu đồ:** Nút `Statistics` hiển thị tổng quan số lượng công việc cùng biểu đồ tròn (`PieChart`) theo trạng thái (`Completed`, `Pending`, `Overdue`) và biểu đồ cột (`BarChart`) theo mức độ ưu tiên.

## Cấu trúc mã nguồn (`src/`)
- `Main.java`: Khởi chạy ứng dụng JavaFX, khởi tạo database và `ReminderService`.
- `mainview.java`: Giao diện chính, xử lý CRUD, tìm kiếm và cửa sổ thống kê.
- `Task.java`: Lớp mô hình (Model) biểu diễn một công việc.
- `TaskDao.java`: Lớp truy xuất dữ liệu (DAO) thao tác SQLite bằng `PreparedStatement`.
- `DatabaseHelper.java`: Quản lý kết nối SQLite và tự động tạo bảng `tasks` trong `reminder.db`.
- `ReminderService.java`: Dịch vụ chạy `Timeline` kiểm tra và hiển thị thông báo nhắc việc.

## Cách chạy ứng dụng
1. Mở thư mục `ReminderApp` bằng **Visual Studio Code** (hoặc IDE Java đã cấu hình sẵn **JavaFX SDK** và **SQLite JDBC**).
2. Mở file `src/Main.java` và bấm **Run**.
3. File cơ sở dữ liệu `reminder.db` sẽ tự động được tạo ở lần chạy đầu tiên nếu chưa có.
```[cite: 2, 3, 4, 6, 8, 9, 10, 11]
