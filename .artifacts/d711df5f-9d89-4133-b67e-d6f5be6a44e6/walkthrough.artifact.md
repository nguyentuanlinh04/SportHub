# Walkthrough - Tự Động Chuyển Trạng Thái Trận "Đang Đá" / "Hoàn Thành" & Quét QR Trễ 1s

Đã hoàn thành thiết lập luồng quét mã QR Check-in với khoảng dừng 1 giây phản hồi, nạp động 100% dữ liệu vé thực từ Firebase và cập nhật trạng thái trận đấu tự động giữa **"Đang đá"** và **"Hoàn thành"**.

---

## Các Thay Đổi Chi Tiết

### 1. Quét QR Check-In & Delay 1 Giây (`CheckInScannerActivity.java`)
- **[CheckInScannerActivity.java](file:///C:/DuAn1/SportHub/app/src/main/java/fpoly/duan1/sporthub_new/CheckInScannerActivity.java)**:
  - Khi quét mã QR thành công, ứng dụng tự động cập nhật trạng thái vé trên Firebase thành **`statusText = "Đang đá"`**.
  - Hiển thị thông báo phản hồi "Quét mã QR thành công: [mã_vé]\nĐang nạp chi tiết vé..." và tạm dừng 1 giây (1000ms Handler) trước khi chuyển sang màn hình `OrderDetailsActivity`.

### 2. Cập Nhật Hàm Trạng Thái Đơn Trên Firebase (`FirebaseBookingHelper.java`)
- **[FirebaseBookingHelper.java](file:///C:/DuAn1/SportHub/app/src/main/java/fpoly/duan1/sporthub_new/helper/FirebaseBookingHelper.java)**:
  - Thêm phương thức `updateBookingStatus(bookingId, statusText, statusCode, remainingFee, listener)` cho phép cập nhật đồng thời trạng thái đơn và số tiền còn thu lên Firebase Realtime Database & Firestore.

### 3. Nạp Dữ Liệu Chi Tiết & Chuyển Trạng Thái Trận (`OrderDetailsActivity.java`)
- **[OrderDetailsActivity.java](file:///C:/DuAn1/SportHub/app/src/main/java/fpoly/duan1/sporthub_new/OrderDetailsActivity.java)**:
  - Nạp 100% dữ liệu thực tế từ node `bookings/[mã_vé]` trên Firebase: Mã đơn, Tên khách hàng, Sân con, Khung giờ, Ngày đá, Tiền sân, Dịch vụ đi kèm, Số tiền cọc đã nhận, Số tiền còn phải thu.
  - Ngay sau khi quét QR check-in: Giao diện tự động highlight xanh lá ô **"Đang đá"** và badge trạng thái **"Đang đá"**.
  - Khi Nhân viên bấm nút **"Xác nhận đã thu"**:
    - Cập nhật số tiền còn thu về `0đ`.
    - Cập nhật lên Firebase trạng thái thành **`"Hoàn thành"`** (`statusCode = 1`).
    - Giao diện tự động chuyển highlight sang ô **"Hoàn thành"** và ô **"Đã thu"**.

---

## Kết Quả Kiểm Thử (Verification Results)

### Biên dịch ứng dụng (Automated Build)
- Lệnh: `gradle_build("app:assembleDebug")`
- Kết quả: **Build finished successfully** (Biên dịch thành công 100%).
