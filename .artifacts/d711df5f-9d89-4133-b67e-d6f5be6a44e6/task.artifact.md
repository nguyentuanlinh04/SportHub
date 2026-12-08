# Bảng Công Việc (Task List) - Quét QR Delay 1s & Chuyển Trạng Thái Trận Đấu "Đang Đá" / "Hoàn Thành"

- [x] Thêm phương thức `updateBookingStatus` trong `FirebaseBookingHelper.java` để cập nhật trạng thái & số tiền còn thu lên Firebase.
- [x] Cập nhật `CheckInScannerActivity.java`:
  - Quét mã QR thành công $\rightarrow$ Cập nhật trạng thái vé thành **"Đang đá"** trên Firebase.
  - Tạm dừng 1 giây (Handler 1000ms) hiển thị thông báo phản hồi trước khi mở `OrderDetailsActivity`.
- [x] Cập nhật `OrderDetailsActivity.java`:
  - Nạp 100% dữ liệu thực từ Firebase theo mã vé (`getBookingById`).
  - Tự động highlight ô **"Đang đá"** khi vừa check-in qua QR.
  - Bấm **"Xác nhận đã thu"**: Cập nhật trạng thái thành **"Hoàn thành"** và số tiền còn thu = `0đ` trên Firebase, highlight ô **"Hoàn thành"** và **"Đã thu"**.
- [x] Biên dịch ứng dụng bằng `gradle_build("app:assembleDebug")` xác nhận thành công 100%.
- [x] Báo cáo kết quả tại `walkthrough.artifact.md`.
