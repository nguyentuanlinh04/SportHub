# Kế Hoạch Xử Lý Luồng Quét QR Check-In, Delay 1s & Chuyển Trạng Thái Trận Đấu Trên Firebase

## 1. Mục Tiêu & Tổng Quan

1. **Trễ 1 Giây Sau Khi Quét QR (`CheckInScannerActivity.java`)**:
   - Khi Nhân viên quét mã QR thành công, hiển thị thông báo "Quét mã QR thành công: [mã_đơn]\nĐang nạp vé...", tạm dừng 1 giây (1000ms Handler) trước khi chuyển sang màn hình `OrderDetailsActivity`.

2. **Chuyển Trạng Thái Trận Thành "Đang Đá" Ngay Khi Check-In**:
   - Ngay khi quét mã QR check-in thành công, tự động cập nhật trạng thái đơn hàng trên Firebase Realtime Database (`statusText = "Đang đá"`, `statusCode = 0`).
   - Màn hình `OrderDetailsActivity` mở ra sẽ highlight ngay lập tức ô **"Đang đá"** và badge xanh lá.

3. **Chuyển Trạng Thái Trận Thành "Hoàn Thành" Khi Xác Nhận Đã Thu Tiền**:
   - Khi Nhân viên bấm nút **"Xác nhận đã thu"** trên `OrderDetailsActivity`:
     - Cập nhật số tiền còn thu về `0đ`.
     - Cập nhật trạng thái đơn trên Firebase Realtime Database & Firestore thành **`statusText = "Hoàn thành"`** và **`statusCode = 1`**.
     - Highlight ô **"Hoàn thành"** và ô **"Đã thu"** trên giao diện.

4. **Truy Xuất 100% Thông Tin Thực Từ Firebase**:
   - Nạp toàn bộ dữ liệu thật từ node `bookings/[mã_vé]` trên Firebase:
     - Mã đặt sân (`id`)
     - Thông tin sân con & cụm sân (`subPitchName`, `pitchName`)
     - Ngày đá & Khung giờ (`dateText`, `timeText`)
     - Tên khách hàng & SĐT (`customerName`, `customerPhone`)
     - Giá tiền sân (`totalPrice`)
     - Dịch vụ đi kèm (`addonsText`, `addonsTotal`)
     - Số tiền cọc đã nhận (`depositText`)
     - Số tiền còn phải thu (`remainingFee`)

---

## 2. Đề Xuất Thay Đổi Chi Tiết

### [CheckInScannerActivity.java](file:///C:/DuAn1/SportHub/app/src/main/java/fpoly/duan1/sporthub_new/CheckInScannerActivity.java)
#### [MODIFY] [CheckInScannerActivity.java](file:///C:/DuAn1/SportHub/app/src/main/java/fpoly/duan1/sporthub_new/CheckInScannerActivity.java)
- Trong `barcodeCallback`:
  - Đọc `scannedCode`.
  - Gọi `FirebaseBookingHelper.updateBookingStatus(scannedCode, "Đang đá", 0, null)` để cập nhật trạng thái check-in trên Firebase.
  - Tạo Handler delay 1000ms trước khi mở `OrderDetailsActivity` với `intent.putExtra("EXTRA_ORDER_CODE", scannedCode)`.

---

### [FirebaseBookingHelper.java](file:///C:/DuAn1/SportHub/app/src/main/java/fpoly/duan1/sporthub_new/helper/FirebaseBookingHelper.java)
#### [MODIFY] [FirebaseBookingHelper.java](file:///C:/DuAn1/SportHub/app/src/main/java/fpoly/duan1/sporthub_new/helper/FirebaseBookingHelper.java)
- Thêm hàm `updateBookingStatus(String bookingId, String statusText, int statusCode, OnActionListener listener)` để cập nhật trạng thái đơn trực tiếp lên Firebase Realtime Database & Firestore.

---

### [OrderDetailsActivity.java](file:///C:/DuAn1/SportHub/app/src/main/java/fpoly/duan1/sporthub_new/OrderDetailsActivity.java)
#### [MODIFY] [OrderDetailsActivity.java](file:///C:/DuAn1/SportHub/app/src/main/java/fpoly/duan1/sporthub_new/OrderDetailsActivity.java)
- Khi nạp đơn từ `FirebaseBookingHelper.getBookingById`: Nạp chính xác 100% tất cả các trường dữ liệu thực tế từ Firebase (`addonsText`, `addonsTotal`, `depositText`, `remainingFee`).
- Khi Nhân viên bấm **"Xác nhận đã thu"**:
  - Cập nhật số tiền còn thu về `0đ`.
  - Gọi `FirebaseBookingHelper.updateBookingStatus(finalOrderCode, "Hoàn thành", 1, ...)` để lưu trạng thái hoàn thành lên Firebase.
  - Cập nhật giao diện highlight ô **"Hoàn thành"** và **"Đã thu"**.

---

## 3. Kế Hoạch Kiểm Thử (Verification Plan)

### Biên Dịch Mã Nguồn (Automated Build)
- Chạy `gradle_build("app:assembleDebug")` xác nhận dự án biên dịch thành công 100%.

### Kiểm Thử Luồng Thực Tế (Manual Verification)
1. **Quét Mã Check-In**:
   - Dùng camera quét mã QR vé $\rightarrow$ Dừng 1 giây hiển thị thông báo "Quét thành công: [mã_đơn]".
   - Chuyển sang màn hình `OrderDetailsActivity`.
   - Kiểm tra mã đơn, thông tin sân, giờ, tiền cọc, dịch vụ đi kèm hiển thị đúng 100% dữ liệu từ Firebase.
   - Kiểm tra ô trạng thái trận tự động highlight **"Đang đá"**.
2. **Xác Nhận Thu Tiền**:
   - Bấm nút **"Xác nhận đã thu"** $\rightarrow$ Trạng thái chuyển thành **"Hoàn thành"**, số tiền còn thu đổi thành `0đ`, cập nhật tức thời trên Firebase.
